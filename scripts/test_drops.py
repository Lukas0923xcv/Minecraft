#!/usr/bin/env python3
"""Check that the dropindex mod (drops/) merges dropped items and XP orbs exactly as vanilla does.

    python scripts/test_drops.py [--minimal] [--part 1/2]
    python scripts/test_drops.py --async

Like test_crowd.py: each scenario fills a cage with drops and starts the server twice without and once with
dropindex, using the same random seeds and entity ids. Every 60 ticks everything that the drops would save to
disk (position, motion, age, count, item) goes into a hash, and the hashes have to be equal. Two runs without the
mod show that the scenario is repeatable.

A fourth run compares the index with vanilla's search every time something looks for a partner. Async is left out,
because two runs with it are never the same. What it needs is checked by `droptest race`, which changes an index
from several threads, and with --async by a server that has it: `droptest pickup` counts whether gold gets lost when a
piglin picks it up in the moment it dies, or when two stacks merge. `droptest lost` lets many other pairs of things
happen at the same time (Lost.java lists them) and counts what is missing or there twice afterwards. Then water carries
thousands of items around, past hoppers and piglins, with items ticking on the threads of Async, and all have to be there.
"""

from __future__ import annotations

import argparse
import contextlib
import io
import os
import re
import shutil
import sys
import tempfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import build_dashboard  # noqa: E402
import modrinth as mr  # noqa: E402
import smoke_test as st  # noqa: E402
import test_crowd as tc  # noqa: E402

CAGE = 14
PIGLINS = [f"summon piglin {x} -58 {z} {{CanPickUpLoot:1b,IsImmuneToZombification:1b,PersistenceRequired:1b}}"
           for x in (-5, -1, 1, 5) for z in (-4, 0, 4)]
SCENARIOS = {
    # name: commands for each round; 60 ticks and a hash follow. The cage is around a corner of four chunks.
    "items": [["droptest spawn 1500 {size} items"], ["droptest change"], ["droptest spawn 600 {size} few,items"], []],
    "orbs": [["droptest spawn 2000 {size} orbs"], ["droptest award 1500 {size}"], ["droptest award 300 3"], []],
    # other names, other stack sizes, drops for one player only, with a delay or that never merge
    "special": [["droptest spawn 1800 {size} special,few,orbs"], ["droptest change"], ["droptest spawn 500 {size} special"], []],
    # water carries drops from section to section, and hoppers take from the stacks
    "flow": [["setblock 0 -59 0 water", "setblock -5 -59 4 water", "fill -6 -60 -6 6 -60 -6 hopper",
              "droptest spawn 1500 {size} items,few,orbs"], ["droptest award 500 {size}"],
             ["setblock 0 -59 0 air", "droptest change"], ["droptest spawn 300 {size} few"]],
    # piglins look for gold and pick up what they walk over
    "mobs": [["droptest spawn 1500 {size} items", *PIGLINS], ["droptest spawn 900 {size} items,few"], ["droptest change"], [], []],
}
OFF, ON, VERIFYING = "-Ddropindex.enabled=false", "-Ddropindex.enabled=true", "-Ddropindex.verify=true"


def prepare(base: Path, cache: Path, minimal: bool) -> None:
    tc.prepare(base, cache, minimal)
    (base / "mods" / "crowdtest.jar").unlink()
    if minimal:
        (base / "mods" / "mobcrowd.jar").unlink()
    pack = mr.load_modpack()
    build_dashboard.build(pack, cache, base / "mods" / "dropindex.jar", "drops")
    build_dashboard.build(pack, cache, base / "mods" / "droptest.jar", "drops/test")


STREAM = ["kill @e[type=!player]", "fill -8 -61 -8 8 -55 8 minecraft:glass hollow", "fill -7 -60 -7 7 -60 7 minecraft:stone",
          "fill -6 -60 -6 6 -60 -6 hopper", "setblock 0 -59 0 water", "setblock -5 -59 4 water", "setblock 6 -58 6 water",
          "setblock 3 -59 3 stone_pressure_plate", "setblock -3 -59 -3 oak_pressure_plate"]


def run_stream(srv: st.Server) -> str:
    """Items on several threads, in real ticks, for half of the time after which an item vanishes."""
    for cmd in STREAM:
        srv.command(cmd, r"(?i)killed|no entity|filled|changed the block", 60)
    for i in range(40):
        srv.send(f"summon piglin {i % 8 - 4} -58 {i // 8 - 2} {{CanPickUpLoot:1b,IsImmuneToZombification:1b,PersistenceRequired:1b}}")
    before = srv.command(f"droptest spawn 4000 {CAGE} items,few", r"droptest spawned", 60) and srv.command("droptest total", r"droptest total (\d+).*", 60)
    for _ in range(5):
        srv.command("tick sprint 600", r"Sprint completed", 400)
    after = srv.command("droptest total", r"droptest total (\d+).*", 60)
    if not before or not after:
        return "FAIL: droptest total did not answer"
    result = "same" if before.group(1) == after.group(1) else "FAIL"
    return f"stream: {result}, before {before.group(0)}, after {after.group(0)}"


def run_async(base: Path, work: Path, java: str, cache: Path, port: int) -> str:
    shutil.copytree(base, work)
    mod = next(m for m in mr.load_modpack()["mods"] if m["slug"] == "async")
    (work / "mods" / mod["filename"]).write_bytes(tc.fetch_verified(mod["url"], "sha512", mod["sha512"], cache, mod["filename"]))
    st.set_property(work / "server.properties", "server-port", str(port))
    srv = st.Server([java, "-Xms1G", "-Xmx1G", "-Ddropindex.parallelItems=0", "-jar", "server.jar", "--nogui"], work, work / "console.log")
    if not srv.wait_for(r"Done \(", 300):
        raise SystemExit(f"server did not start, see {work / 'console.log'}")
    srv.send("gamerule spawn_mobs false")
    srv.command("forceload add -32 -32 31 31", r"(?i)force.?load", 180)
    srv.command("execute in minecraft:the_nether run forceload add 0 0 15 15", r"(?i)force.?load", 180)
    srv.command("tick freeze", r"(?i)frozen", 60)
    m = srv.command("droptest pickup", r"droptest pickup: .*", 240)
    lost = srv.command("droptest lost 1000 all", r"droptest lost finished", 400)
    stream = run_stream(srv)
    srv.send("stop")
    srv.proc.wait(timeout=120)
    lines = [m.group(0) if m else "FAIL: droptest pickup did not finish"]
    lines += re.findall(r"droptest lost [\w-]+: .*", "\n".join(srv.lines))
    lines.append(stream)
    return "\n".join(lines if lost else [*lines, "FAIL: droptest lost did not finish"])


def run(base: Path, work: Path, java: str, scenario: list, prop: str, port: int) -> tuple[list[str], str]:
    shutil.copytree(base, work)
    st.set_property(work / "server.properties", "server-port", str(port))
    srv = st.Server([java, "-Xms1G", "-Xmx1G", "-XX:+UnlockExperimentalVMOptions", "-XX:hashCode=2", prop,
                     "-jar", "server.jar", "--nogui"], work, work / "console.log")

    def need(cmd: str, expect: str) -> str:
        m = srv.command(cmd, expect, 180)
        if not m:
            raise SystemExit(f"no answer to '{cmd}', see {work / 'console.log'}")
        return m.group(0)

    if not srv.wait_for(r"Done \(", 300):
        raise SystemExit(f"server did not start, see {work / 'console.log'}")
    for cmd in ("gamerule spawn_mobs false", "gamerule advance_time false", "gamerule advance_weather false", "time set noon"):
        srv.send(cmd)
    need("forceload add -32 -32 31 31", r"(?i)force.?load")
    need("tick freeze", r"(?i)frozen")
    need("kill @e[type=!player]", r"(?i)killed|no entity")
    need("fill -8 -61 -8 8 -55 8 minecraft:glass hollow", r"(?i)filled")
    need("fill -7 -60 -7 7 -60 7 minecraft:stone", r"(?i)filled")
    need("droptest start", r"droptest started")
    hashes = []
    for commands in scenario:
        for cmd in commands:
            cmd = cmd.replace("{size}", str(CAGE))
            need(cmd, r"droptest \w+ \d+|Changed the block|Successfully filled|Summoned new")
        need("tick sprint 60", r"Sprint completed")
        hashes.append(need("droptest hash", r"droptest hash .*").removeprefix("droptest hash "))
    if prop == VERIFYING:
        need("droptest race", r"droptest race: .*")
    srv.send("stop")
    srv.proc.wait(timeout=120)
    return hashes, "\n".join(srv.lines)


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--java", default=os.environ.get("JAVA_BIN", "java"))
    ap.add_argument("--cache", type=Path, default=mr.ROOT / ".cache")
    ap.add_argument("--jobs", type=int, default=3, help="servers at the same time")
    ap.add_argument("--minimal", action="store_true", help="only Fabric API and dropindex, no other mods")
    ap.add_argument("--part", default="1/1", metavar="N/M", help="only every Mth scenario, starting with the Nth")
    ap.add_argument("--async", dest="with_async", action="store_true", help="only check that nothing gets lost with Async")
    ap.add_argument("--only", help="names of scenarios, with commas")
    args = ap.parse_args()

    part, parts = map(int, args.part.split("/"))
    names = args.only.split(",") if args.only else list(SCENARIOS)[part - 1::parts]
    if not names or part < 1:
        ap.error(f"--part {args.part} has no scenario")
    tmp = Path(tempfile.mkdtemp(prefix="mc-drops-"))
    prepare(tmp / "base", args.cache, args.minimal)
    if args.with_async:
        result = run_async(tmp / "base", tmp / "async", args.java, args.cache, st.free_port())
        print(result)
        lost = re.findall(r"droptest lost .*", result)
        if ("FAIL" in result or not lost or any(not line.endswith(" rounds, 0 lost, 0 copied") for line in lost)
                or not re.search(r"kills 0 wrong 0 lost, \d+ merges 0 wrong 0 lost", result)):
            print(f"server folder kept at {tmp}")
            return 1
        shutil.rmtree(tmp, ignore_errors=True)
        return 0
    failed = False
    results = []
    # Server.send prints every command; with three servers at once that is only noise
    with ThreadPoolExecutor(args.jobs) as pool, contextlib.redirect_stdout(io.StringIO()):
        ports: set[int] = set()

        def start(name: str, label: str, prop: str):
            while (port := st.free_port()) in ports:  # nobody listens on it until that server starts
                pass
            ports.add(port)
            return pool.submit(run, tmp / "base", tmp / f"{name}-{label}", args.java, SCENARIOS[name], prop, port)

        jobs = {name: [start(name, label, prop) for label, prop in
                       (("off", OFF), ("again", OFF), ("on", ON), ("verify", VERIFYING))] for name in names}
        for name, futures in jobs.items():
            (off, _), (again, _), (on, _), (verified, log) = (f.result() for f in futures)
            if off != again:
                result = "FAIL: not repeatable even without dropindex"
            elif off != on or off != verified:
                result = "FAIL: dropindex changes the result"
            else:
                result = "same"
            failed |= result != "same"
            results.append(f"{name}: {result}")
            for label, hashes in (("without", off), ("without", again), ("with", on)):
                results.append(f"  {label:8}" + " | ".join(hashes))
            m = re.search(r"dropindex verify: (\d+) searches, (\d+) partners, (\d+) mismatches", log)
            results.append("  " + (m.group(0) if m else "FAIL: no verify line"))
            failed |= not m or 0 in (int(m.group(1)), int(m.group(2))) or int(m.group(3)) != 0
            m = re.search(r"droptest race: (\d+) searches during (\d+) changes, (\d+) failed, (\d+) wrong", log)
            results.append("  " + (m.group(0) if m else "FAIL: droptest race did not finish"))
            failed |= not m or 0 in (int(m.group(1)), int(m.group(2))) or int(m.group(3)) + int(m.group(4)) != 0
    print("\n".join(results))
    if failed:
        print(f"server folders kept at {tmp}")
        return 1
    shutil.rmtree(tmp, ignore_errors=True)
    return 0


if __name__ == "__main__":
    sys.exit(main())
