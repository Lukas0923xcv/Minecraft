#!/usr/bin/env python3
"""Boot the built server headless in a temp dir and check it is healthy.

    python scripts/smoke_test.py dist/minecraft-server-*.zip [--load-test] [--mob-test] [--summary FILE]

Steps
  1. unzip into a fresh temp dir, accept the EULA there only, disable
     pause-when-empty, pick a free port
  2. start with the flags from jvm-flags.txt (smaller heap), wait for "Done"
  3. send /async stats and /spark tps over stdin and wait for their output
  4. optional load test: force-load 64 chunks, summon a few thousand mobs,
     measure MSPT with /spark tps + /tick query, then run a Chunky pre-generation
     and record chunks/s
  5. optional mob test: run /mobtest and check that it cleans up
  6. send stop, then fail if
       - the server crashed, timed out, or exited non-zero
       - any expected mod is missing from the loaded-mod list
       - the log has ERROR/FATAL lines or mod-incompatibility / mixin-failure /
         threading-violation warnings (except the allowlist below)
       - the expected thread-pool lines (Async pool, ScalableLux on C2ME) are absent
"""

from __future__ import annotations

import argparse
import os
import queue
import re
import shutil
import socket
import subprocess
import sys
import tempfile
import threading
import time
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import modrinth as mr  # noqa: E402

EXPECTED_MOD_IDS = ["fabric-api", "async", "c2me", "scalablelux", "lithium", "ferritecore", "vmp", "spark", "chunky", "perfdash", "mobcrowd", "dropindex"]

# Lines that mean "something is wrong" even at WARN level.
BAD_PATTERNS = [
    r"incompatib", r"\bconflict", r"Mod resolution", r"MixinApplyError", r"Mixin apply (for|failed)",
    r"InvalidMixinException", r"Could not execute entrypoint", r"Exception in server tick loop",
    r"Encountered an unexpected exception", r"from multiple threads", r"ConcurrentModificationException",
    r"Forcing .* to be disabled", r"deadlock",
]
# Expected, harmless lines.
ALLOW_PATTERNS = [
    # Async deliberately cancels these two C2ME race *detectors* (they would
    # flag Async's own intentional off-thread entity ticking).
    r"Cancelled mixin com\.ishland\.c2me\.fixes\.general\.threading_issues\.mixin\.asynccatchers\.MixinThreadedAnvilChunkStorage",
    r"Cancelled mixin com\.ishland\.c2me\.fixes\.worldgen\.threading_issues\.mixin\.threading_detections\.random_instances\.MixinWorld",
    # Sandboxes without access to Mojang's auth services (not an issue in CI or on a real host).
    r"Minecraft Services Discovery", r"minecraftservices\.com", r"Services are unavailable",
    # Vanilla logs this when a dungeon is generated on top of a chest, vault or trial spawner, which its
    # spawner can't replace. Harmless, and it depends on the random seed (reproduced on 26.3 without mods).
    r"Failed to fetch mob spawner entity at \(",
    # The load test deliberately overloads the server.
    r"Can't keep up!",
]
REQUIRED_LINES = {
    "Async thread pool started": r"Initialized Pool with \d+ threads",
    "ScalableLux runs on C2ME's executor": r"Lighting scaling is enabled in externally managed mode",
    "C2ME executor sized": r"Global Executor Parallelism: \d+ configured",
    "crowd mod started": r"mobcrowd ready \(enabled=true, verify=false\)",
    "drop mod started": r"dropindex ready \(enabled=true, verify=false\)",
    "dashboard mod started": r"perfdash ready",
    "dashboard Shift+F hook applied": r"perfdash key combo hook active",
}
LOG_LINE = re.compile(r"^\[[\d:]+\] \[(?P<thread>[^/\]]+)/(?P<level>[A-Z]+)\]")


class Server:
    def __init__(self, cmd: list[str], cwd: Path, log: Path):
        self.cwd = cwd
        self.lines: list[str] = []
        self.q: queue.Queue[str] = queue.Queue()
        self.logf = log.open("w", encoding="utf-8")
        self.proc = subprocess.Popen(cmd, cwd=cwd, stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                                     stderr=subprocess.STDOUT, text=True, bufsize=1)
        threading.Thread(target=self._pump, daemon=True).start()

    def _pump(self):
        for line in self.proc.stdout:
            self.logf.write(line)
            self.logf.flush()
            self.lines.append(line.rstrip("\n"))
            self.q.put(line)
        self.q.put(None)

    def send(self, command: str):
        print(f">>> {command}", flush=True)
        self.proc.stdin.write(command + "\n")
        self.proc.stdin.flush()

    def wait_for(self, pattern: str, timeout: float, start: int = 0) -> re.Match | None:
        """Wait until a line at index >= start matches. Returns None on timeout or exit."""
        rx = re.compile(pattern)
        deadline = time.time() + timeout
        idx = start
        while time.time() < deadline:
            while idx < len(self.lines):
                m = rx.search(self.lines[idx])
                idx += 1
                if m:
                    return m
            if self.proc.poll() is not None and idx >= len(self.lines):
                return None
            time.sleep(0.2)
        return None

    def command(self, cmd: str, expect: str, timeout: float = 30) -> re.Match | None:
        mark = len(self.lines)
        self.send(cmd)
        return self.wait_for(expect, timeout, mark)


def free_port() -> int:
    with socket.socket() as s:
        s.bind(("127.0.0.1", 0))
        return s.getsockname()[1]


def jvm_flags(heap: str) -> list[str]:
    """Flags from jvm-flags.txt (lines starting with '-'), with the heap replaced."""
    flags = []
    for line in (mr.ROOT / "jvm-flags.txt").read_text().splitlines():
        line = line.strip()
        if not line.startswith("-") or line.startswith(("-Xms", "-Xmx", "-jar")):
            continue
        flags += line.split()
    return [f"-Xms{heap}", f"-Xmx{heap}"] + flags


def set_property(path: Path, key: str, value: str):
    text = path.read_text()
    text, n = re.subn(rf"^{re.escape(key)}=.*$", f"{key}={value}", text, flags=re.MULTILINE)
    if n == 0:
        text += f"\n{key}={value}\n"
    path.write_text(text)


def prefetch_vanilla(server_dir: Path):
    """Place the vanilla jar where the Fabric launcher looks for it, sha1-checked
    against modpack.toml (so the test also proves the pinned vanilla jar)."""
    pack = mr.load_modpack()
    mc = pack["minecraft"]["version"]
    info = mr.mc_server_download(mc)
    if info["server_sha1"] != pack["minecraft"]["server_sha1"]:
        raise SystemExit("vanilla server sha1 in Mojang manifest differs from modpack.toml")
    data = mr.download(info["server_url"])
    if mr.sha1(data) != pack["minecraft"]["server_sha1"]:
        raise SystemExit("vanilla server jar sha1 mismatch")
    target = server_dir / ".fabric" / "server" / f"{mc}-server.jar"
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_bytes(data)


def dashboard_print(srv: Server) -> list[str]:
    """Run /dashboard print and return the panel lines (proves the sampler + renderer work)."""
    mark = len(srv.lines)
    srv.send("dashboard print")
    srv.wait_for(r"entities .* chunks", 20, mark)
    time.sleep(0.5)
    return [LOG_LINE.sub("", l).replace("System chat:", "").strip() for l in srv.lines[mark:]
            if LOG_LINE.match(l) and "Server thread/INFO" in l]


def check_history(srv: Server) -> list[str]:
    """The dashboard pages as text, and the history file that Crafty's performance page reads too."""
    problems = []
    for command, expect in (("dashboard menu", r"Busiest"), ("dashboard history 1h", r"1 hour ago +now")):
        if not srv.command(command, expect, 20):
            problems.append(f"/{command} printed no page")
    deadline = time.time() + 30
    rows: list[list[str]] = []
    while len(rows) < 2 and time.time() < deadline:
        time.sleep(1)
        rows = [l.split(",") for f in sorted((srv.cwd / "perfdash" / "history").glob("*.csv"))
                for l in f.read_text().splitlines()]
    if len(rows) < 2 or rows[0][:3] != ["time", "tps", "mspt"]:
        return problems + [f"the history file has no samples: {rows}"]
    last = dict(zip(rows[0], rows[-1]))
    if len(rows[-1]) != len(rows[0]) or abs(time.time() - int(last["time"])) > 60 or not 0 < float(last["tps"]) <= 20:
        problems.append(f"the last history sample looks wrong: {last}")
    return problems


def check_lag_finder(srv: Server) -> list[str]:
    """Spawners and a mob in one chunk: both must be found, counted and timed.

    In the void between the islands of the End, so that no other mobs or dungeons get into the lists."""
    end = "execute in minecraft:the_end run "
    srv.command(end + "forceload add 600 600", r"(?i)forceload|marked|chunks", 60)
    srv.command(end + "fill 592 200 592 607 200 599 spawner", r"Successfully filled 128", 30)
    srv.command(end + 'summon minecraft:pig 600 202 600 {NoAI:1b,NoGravity:1b,Tags:["lagtest"]}', r"Summoned", 20)
    problems = []
    if not srv.command("dashboard lag", r"pig +1 ", 20):
        problems.append("/dashboard lag does not list the mob")
    mark = len(srv.lines)
    srv.send("dashboard lag measure")
    # Lithium puts idle hoppers to sleep, which takes away their position in the middle of a tick.
    srv.command(end + "fill 592 200 600 607 200 607 hopper", r"Successfully filled 128", 30)
    srv.wait_for(r"Measured at .* A tick took", 40, mark)
    time.sleep(1)
    page = [l.split("System chat: ", 1)[1] for l in srv.lines[mark:] if "System chat: " in l]
    for expected in (r"mob spawner +128 +\d+\.\d\d", r"pig +1 +\d+\.\d\d"):
        if not any(re.match(expected, l) for l in page):
            problems.append(f"/dashboard lag measure has no line like {expected}")
    if problems:
        print("\n".join(page))
    srv.command("kill @e[tag=lagtest]", r"Killed", 20)
    srv.command(end + "fill 592 200 592 607 200 607 air", r"Successfully filled", 30)
    srv.command(end + "forceload remove 600 600", r"(?i)forceload|marked|chunks", 30)
    return problems


def check_settings(srv: Server) -> list[str]:
    """The settings page: a fresh server has the pack's defaults, changes apply and are saved, bad values are refused."""
    problems = []
    mark = len(srv.lines)
    if not srv.command("dashboard settings", r"Mob test: most mobs", 20):
        return ["/dashboard settings printed no page"]
    rows = [m.groups() for l in srv.lines[mark:] if (m := re.search(r"System chat: (\S.*?) +(?:\* +)?(\w+) +(\w+) +(\w+|-)$", l))]
    if len(rows) < 11:
        problems.append(f"/dashboard settings lists too few settings: {rows}")
    # The smoke test itself switches the pause off.
    problems += [f"the server does not start with the pack's default: {r}" for r in rows if r[1] != r[2] and r[0] not in ("Setting", "Pause when empty")]

    def saved(path: str, pattern: str) -> bool:
        return bool(re.search(pattern, (srv.cwd / path).read_text(), re.MULTILINE))

    for setting, value, answer, path, pattern in (
            ("simulation-distance", "7", r"Simulation distance: 10 -> 7", "server.properties", r"^simulation-distance=7$"),
            ("simulation-distance", "reset", r"Simulation distance: 7 -> 10", "server.properties", r"^simulation-distance=10$"),
            ("async-mobs", "off", r"Mobs on several cores: on -> off", "config/async.toml", r"^disabled = true$"),
            ("async-mobs", "on", r"Mobs on several cores: off -> on", "config/async.toml", r"^disabled = false$"),
            ("async-random-ticks", "on", r"off -> on", "config/async.toml", r"^enableAsyncRandomTicks = true$"),
            ("async-random-ticks", "reset", r"on -> off", "config/async.toml", r"^enableAsyncRandomTicks = false$"),
            ("mobtest-maximum", "5000.0", r"20000 -> 5000", "config/perfdash.properties", r"^mobTestMaximum=5000$"),
            ("mobtest-maximum", "reset", r"5000 -> 20000", "config/perfdash.properties", r"^mobTestMaximum=20000$"),
            ("simulation-distance", "99", r"must be a whole number from 3 to 32", "server.properties", r"^simulation-distance=10$"),
            ("async-mobs", "maybe", r"must be on, off or reset", "config/async.toml", r"^disabled = false$")):
        if not srv.command(f"dashboard settings {setting} {value}", answer, 20):
            problems.append(f"/dashboard settings {setting} {value} did not answer {answer!r}")
        elif not saved(path, pattern):
            problems.append(f"/dashboard settings {setting} {value} is not in {path}")
    return problems


def forceload(srv: Server):
    srv.command("forceload add -64 -64 63 63", r"(?i)forceload|marked|chunks", 60)
    time.sleep(5)


def mob_test(srv: Server, report: list[str]) -> list[str]:
    """Run /mobtest without a player (needs force-loaded chunks at 0,0) and check it finishes and cleans up."""
    report += ["", "## Mob capacity (`mobtest`)", ""]
    forceload(srv)
    srv.send("kill @e[type=!minecraft:player]")
    time.sleep(3)
    mark = len(srv.lines)
    srv.send("execute positioned 0 0 0 run mobtest")
    done = srv.wait_for(r"\[mobtest\] (Result: .*|Mob test ended early: .*)", 900, mark)
    time.sleep(1)
    report += ["```"] + [l.split("[mobtest] ", 1)[1] for l in srv.lines[mark:] if "[mobtest] " in l] + ["```"]
    if not done or not done.group(1).startswith("Result"):
        srv.send("mobtest stop")
        return [f"mobtest gave no result: {done.group(1) if done else 'timeout'}"]
    left = srv.command("execute if entity @e[tag=perfdash_mobtest]", r"Test (passed|failed)", 20)
    # The cage sits higher than y=149 where a mountain is in the way, so look for its glass up to the build limit.
    glass = srv.command("fill -6 149 -6 6 319 6 air replace glass", r"No blocks were filled|Successfully filled \d+", 20)
    problems = []
    if not left or left.group(1) != "failed":
        problems.append("mobtest left mobs behind")
    if not glass or glass.group(0) != "No blocks were filled":
        problems.append(f"mobtest left cage blocks behind: {glass.group(0) if glass else 'no answer'}")
    return problems


def load_test(srv: Server, report: list[str], problems: list[str], entities: int, chunky_radius: int):
    report += ["", "## Load test", ""]
    srv.command("time set day", r"Set .* to time marker")
    forceload(srv)
    kinds = ["minecraft:villager", "minecraft:cow", "minecraft:sheep", "minecraft:pig", "minecraft:chicken"]
    side = 112  # blocks, inside the force-loaded 128x128 area
    per_row = max(1, int(entities ** 0.5))
    t0 = time.time()
    for i in range(entities):
        x = -56 + (i % per_row) * side // per_row
        z = -56 + (i // per_row) * side // per_row
        srv.send(f"execute positioned {x} 0 {z} positioned over motion_blocking run summon {kinds[i % len(kinds)]} ~ ~ ~")
    srv.wait_for(r"Summoned new", 60, max(0, len(srv.lines) - 5))
    time.sleep(3)
    report.append(f"Summoned {entities} mobs ({', '.join(k.split(':')[1] for k in kinds)}) "
                  f"into 64 force-loaded chunks in {time.time() - t0:.1f}s; let them tick for 30s.")
    time.sleep(30)

    m = srv.command("async stats", r"Threads|threads|Entities", 20)
    stats = [l for l in srv.lines[-15:] if re.search(r"(?i)entit|thread|async", l)]
    tps_mark = len(srv.lines)
    srv.send("spark tps")
    srv.wait_for(r"(?i)tick durations|MSPT", 20, tps_mark)
    time.sleep(1)
    tps_lines = [LOG_LINE.sub("", l).replace("System chat:", "").strip() for l in srv.lines[tps_mark:] if "[⚡]" in l]
    q_mark = len(srv.lines)
    srv.send("tick query")
    time.sleep(2)
    tick_lines = [LOG_LINE.sub("", l).strip() for l in srv.lines[q_mark:] if re.search(r"(?i)tick|percentile|ms", l)]

    report += ["### Entity load", "", "```"] + [LOG_LINE.sub("", l).strip() for l in stats] + tps_lines + tick_lines + ["```"]
    panel = dashboard_print(srv)
    if not any("Mobs" in l for l in panel):
        problems.append(f"/dashboard print shows no Mobs load under entity load: {panel}")
    report += ["", "In-game dashboard (`/dashboard print`) under entity load:", "", "```"] + panel + ["```"]
    written = srv.command("dashboard profile 5", r"Profile (written to (.*)|failed.*)", 60)
    if not written or not written.group(2):
        problems.append(f"/dashboard profile failed: {written and written.group(0)}")
    elif "== Async-Tick-Pool-Thread" not in (srv.cwd / written.group(2)).read_text():
        problems.append("/dashboard profile has no samples of the mob threads")

    # Chunk generation throughput (C2ME + ScalableLux)
    srv.send("kill @e[type=!minecraft:player]")
    time.sleep(3)
    srv.send("forceload remove all")
    time.sleep(3)
    srv.send(f"chunky radius {chunky_radius}")
    mark = len(srv.lines)
    t0 = time.time()
    srv.send("chunky start")
    m = srv.wait_for(r"Task finished for minecraft:overworld.*", 600, mark)
    report += ["", "### Chunk generation (Chunky)", ""]
    if m:
        dur = time.time() - t0
        line = LOG_LINE.sub("", srv.lines[[i for i in range(mark, len(srv.lines)) if "Task finished" in srv.lines[i]][0]]).strip()
        chunks = (2 * chunky_radius // 16 + 1) ** 2
        report += [f"Pre-generated radius {chunky_radius} blocks (~{chunks} chunks) in {dur:.0f}s "
                   f"= **~{chunks / dur:.0f} chunks/s**", "", "```", line, "```"]
        tps_mark = len(srv.lines)
        srv.send("spark tps")
        srv.wait_for(r"(?i)tick durations|MSPT", 20, tps_mark)
        time.sleep(1)
        report += ["", "MSPT during/after generation:", "", "```"] + \
                  [LOG_LINE.sub("", l).replace("System chat:", "").strip() for l in srv.lines[tps_mark:] if "[⚡]" in l] + ["```"]
    else:
        report.append("Chunky did not finish within 600s (see log).")


def analyse(server_dir: Path, lines: list[str]) -> list[str]:
    problems = []
    log = server_dir / "logs" / "latest.log"
    text = log.read_text(encoding="utf-8", errors="replace").splitlines() if log.exists() else []
    all_lines = text + [l for l in lines if not LOG_LINE.match(l)]  # stdout-only lines (stack traces, JVM warnings)

    crash = server_dir / "crash-reports"
    if crash.exists() and any(crash.iterdir()):
        problems.append(f"crash report written: {[p.name for p in crash.iterdir()]}")

    allow = [re.compile(p) for p in ALLOW_PATTERNS]
    bad = [re.compile(p, re.IGNORECASE) for p in BAD_PATTERNS]
    for line in all_lines:
        if any(a.search(line) for a in allow):
            continue
        m = LOG_LINE.match(line)
        level = m.group("level") if m else ""
        if level in ("ERROR", "FATAL"):
            problems.append(f"{level}: {line}")
        elif any(b.search(line) for b in bad):
            problems.append(f"suspicious: {line}")

    joined = "\n".join(text)
    loaded = set(re.findall(r"^\s*(?:\|--|-)\s*([a-z0-9_\-]+) ", joined, re.MULTILINE))
    for mod_id in EXPECTED_MOD_IDS:
        if mod_id not in loaded:
            problems.append(f"mod not loaded: {mod_id}")
    for what, rx in REQUIRED_LINES.items():
        if not re.search(rx, joined):
            problems.append(f"missing expected log line ({what}): /{rx}/")
    return problems


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("zip", type=Path)
    ap.add_argument("--java", default=os.environ.get("JAVA_BIN", "java"))
    ap.add_argument("--heap", default="4G")
    ap.add_argument("--start-timeout", type=float, default=300)
    ap.add_argument("--load-test", action="store_true")
    ap.add_argument("--mob-test", action="store_true")
    ap.add_argument("--entities", type=int, default=3000)
    ap.add_argument("--chunky-radius", type=int, default=480)
    ap.add_argument("--prefetch-vanilla", action="store_true",
                    help="download+sha1-check the vanilla jar instead of letting the launcher do it")
    ap.add_argument("--summary", type=Path, default=os.environ.get("GITHUB_STEP_SUMMARY") or None)
    ap.add_argument("--keep", action="store_true", help="keep the temp server dir")
    args = ap.parse_args()

    tmp = Path(tempfile.mkdtemp(prefix="mc-smoke-"))
    server_dir = tmp / "server"
    with zipfile.ZipFile(args.zip) as zf:
        zf.extractall(server_dir)
    (server_dir / "eula.txt").write_text("eula=true\n")  # accepted in the temp copy only
    props = server_dir / "server.properties"
    set_property(props, "server-port", str(free_port()))
    set_property(props, "pause-when-empty-seconds", "-1")  # keep ticking with no players
    if args.prefetch_vanilla:
        prefetch_vanilla(server_dir)

    cmd = [args.java] + jvm_flags(args.heap) + ["-jar", "server.jar", "--nogui"]
    print("starting:", " ".join(cmd), flush=True)
    srv = Server(cmd, server_dir, tmp / "console.log")
    report = ["# Server smoke test", "", f"`{args.zip.name}`, {os.cpu_count()} cpus, heap {args.heap}", ""]
    problems: list[str] = []

    t0 = time.time()
    done = srv.wait_for(r"Done \(([\d.,]+)s\)! For help", args.start_timeout)
    if not done:
        problems.append(f"server did not reach 'Done' within {args.start_timeout:.0f}s (exit code {srv.proc.poll()})")
    else:
        report.append(f"Started in {done.group(1)}s (wall {time.time() - t0:.0f}s, includes first-run library download).")
        if not srv.command("async stats", r"Performance Statistics|Threads", 30):
            problems.append("/async stats produced no output")
        if not srv.command("spark tps", r"TPS from last", 30):
            problems.append("/spark tps produced no output")
        report += ["", "```"] + [LOG_LINE.sub("", l).replace("System chat:", "").strip()
                                 for l in srv.lines[-20:] if re.search(r"(?i)async|thread|entit|TPS|⚡", l)] + ["```"]
        time.sleep(2)  # let the dashboard sampler take two samples
        panel = dashboard_print(srv)
        if not any(re.search(r"Cores +\d+\.\d / \d+", l) for l in panel) or not any(re.search(r"TPS \d+\.\d +MSPT \d+\.\d", l) for l in panel):
            problems.append(f"/dashboard print did not render the panel: {panel}")
        title = next((m for l in panel if (m := re.search(r"Server load +(\S+)", l))), None)
        if not title or not args.zip.stem.endswith(f"-{title.group(1)}"):
            problems.append(f"/dashboard print does not show the pack version of {args.zip.name}: {panel}")
        report += ["", "Dashboard at idle (`/dashboard print`):", "", "```"] + panel + ["```"]
        problems += check_lag_finder(srv)  # before the selftest, which checks the page with the result too
        st = srv.command("dashboard selftest", r"perfdash selftest OK.*", 20)
        if not st:
            problems.append("/dashboard selftest failed (see the log)")
        else:
            report += ["", st.group(0)]
        problems += check_history(srv)
        problems += check_settings(srv)
        if args.load_test:
            load_test(srv, report, problems, args.entities, args.chunky_radius)
        if args.mob_test:
            problems += mob_test(srv, report)
        srv.send("stop")

    try:
        code = srv.proc.wait(timeout=180)
    except subprocess.TimeoutExpired:
        srv.proc.kill()
        code = srv.proc.wait()
        problems.append("server did not stop within 180s after 'stop'")
    if code != 0:
        problems.append(f"server exited with code {code}")

    problems += analyse(server_dir, srv.lines)
    report += ["", "## Result", ""]
    report += ["**PASS**"] if not problems else ["**FAIL**", ""] + [f"- `{p[:300]}`" for p in problems]
    text = "\n".join(report) + "\n"
    print("\n" + text)
    if args.summary:
        with open(args.summary, "a", encoding="utf-8") as fh:
            fh.write(text)

    if args.keep or problems:
        print(f"server dir kept at {server_dir}")
    else:
        shutil.rmtree(tmp, ignore_errors=True)
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
