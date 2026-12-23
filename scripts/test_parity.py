#!/usr/bin/env python3
"""Compare the pack with vanilla: same world, same seeds, tick by tick.

    python scripts/test_parity.py                       # the short set
    python scripts/test_parity.py mechanics --strict --sides pack                              # used by CI
    python scripts/test_parity.py chance --strict --sort-chunks --sides again same-dice        # used by CI
    python scripts/test_parity.py --stats 40 --sides again pack     # averages over many runs, about 25 minutes on 4 cores
    python scripts/test_parity.py hoppers tnt --sides vanilla pack-async

Every scenario in parity/scenarios.py is built by commands in a flat world and runs on several servers ("sides").
A small helper mod (parity/probe, never shipped) sets all random numbers to the same start and records every block
change in order, plus a hash of all containers and entities per tick. Two sides are identical if these records are.

Sides
  vanilla      Fabric Loader and the helper, nothing else
  again        the same once more (also again2, again3, ...): shows that a scenario is repeatable, without that a
               comparison means nothing
  pack         every mod of the pack with the pack's settings
  same-dice    the pack without Async and without the parts of Lithium in SAME_DICE; use --sort-chunks too
  +lithium     vanilla plus one mod (any mod id)
  pack-async   the pack without one mod (any mod id)
  pack-async~world.explosions~math.sine_lut
               the same with parts of Lithium switched off (names from Lithium's configuration file wiki, without "mixin.")
"""

from __future__ import annotations

import argparse
import contextlib
import io
import json
import os
import random
import re
import shutil
import subprocess
import sys
import tempfile
import time
from concurrent.futures import ThreadPoolExecutor
from dataclasses import replace
from pathlib import Path
from statistics import mean, stdev

sys.path.insert(0, str(Path(__file__).resolve().parent))
import build_dashboard  # noqa: E402
import modrinth as mr  # noqa: E402
import smoke_test as st  # noqa: E402
from build import fetch_verified  # noqa: E402

PARITY = mr.ROOT / "parity"
sys.path.insert(0, str(PARITY))
from scenarios import SCENARIOS, Scenario, State  # noqa: E402

# No chance and no thread is involved here, so the whole pack has to match vanilla, Async included. Heaps 16 and 19 contain TNT.
MECHANICS = ["redstone", "pistons", "hoppers", "items", "experience", "fluids"] \
    + [f"heap{i}" for i in range(1, 21) if i not in (16, 19)]
GROUPS = {"mechanics": MECHANICS, "chance": [name for name in SCENARIOS if name not in MECHANICS]}
MOD_IDS = {"fabric-api": "fabric-api", "async": "async", "c2me-fabric": "c2me", "scalablelux": "scalablelux", "lithium": "lithium",
           "ferrite-core": "ferritecore", "vmp-fabric": "vmp", "spark": "spark", "chunky": "chunky"}
OWN = {"mobcrowd": "crowd", "perfdash": "dashboard", "dropindex": "drops"}
# These parts of Lithium are switched off on the side "same-dice", which is the pack without them and without Async. Whatever still
# differs from vanilla there is something new. PARITY.md says what each of them changes.
SAME_DICE = "pack-async" + "".join(f"~{option}" for option in (
    # the same odds, but the random numbers are used in another order, so the same seed gives another result
    "world.chunk_ticking.random_block_ticking",  # picks one of the blocks that can grow, vanilla tries any block of the section
    "world.explosions.block_raycast",  # hands over the blocks of a crater in another order before they are shuffled
    "entity.sprinting_particles",  # vanilla rolls for particles nobody sees on a server
    "ai.task.run",  # goats and frogs pick a jump target with another formula
    "ai.poi",  # search for beds and work places
    # not only dice: a mob that changes what it does in the middle of a tick starts the new behaviors one tick later than in vanilla
    "ai.task.launch",
))
BAD_ANSWER = re.compile(r"<--\[HERE\]|Unknown or incomplete|Incorrect argument|Expected |Invalid |That position is not loaded|"
                        r"unexpected error|Too many |Unable to |No entity was found|out of this world|Unknown ")
SETTINGS = ["gamerule spawn_mobs false", "gamerule advance_time false", "gamerule advance_weather false", "gamerule random_tick_speed 0",
            "gamerule max_entity_cramming 24", "gamerule spawn_patrols false", "gamerule spawn_wandering_traders false",
            "gamerule spawn_phantoms false", "time set noon", "weather clear", "difficulty normal"]


def prepare(base: Path, cache: Path, simulation_distance: int | None = None) -> None:
    """base/<side> can be put together from base/mods, one file per mod id."""
    pack = mr.load_modpack()
    pack["parity"] = {"version": "1"}
    mc, fab = pack["minecraft"], pack["fabric"]
    (base / "mods").mkdir(parents=True)
    for mod in pack["mods"]:
        data = fetch_verified(mod["url"], "sha512", mod["sha512"], cache, mod["filename"])
        (base / "mods" / f"{MOD_IDS.get(mod['slug'], mod['slug'])}.jar").write_bytes(data)
    for mod_id, source in OWN.items():
        build_dashboard.build(pack, cache, base / "mods" / f"{mod_id}.jar", source)
    build_dashboard.build(pack, cache, base / "mods" / "parityprobe.jar", "parity/probe")
    server = base / "server"
    vanilla = server / ".fabric" / "server" / f"{mc['version']}-server.jar"
    vanilla.parent.mkdir(parents=True)
    url = mr.fabric_launcher_url(mc["version"], fab["loader"], fab["installer"])
    # the plain Fabric launcher: the pack's own server.jar would put all mods back
    (server / "server.jar").write_bytes(fetch_verified(url, "sha256", fab["launcher_sha256"], cache, "fabric-launcher.jar"))
    shutil.copy2(cache / f"minecraft-server-{mc['version']}.jar", vanilla)
    shutil.copy2(mr.ROOT / "server" / "server.properties", server)
    (server / "eula.txt").write_text("eula=true\n")  # accepted in the temp copy only
    for key, value in {"pause-when-empty-seconds": "-1", "level-type": "minecraft\\\\:flat", "level-seed": "42", "max-tick-time": "-1",
                       "online-mode": "false", "white-list": "false", "generate-structures": "false"}.items():
        st.set_property(server / "server.properties", key, value)
    if simulation_distance:
        st.set_property(server / "server.properties", "simulation-distance", str(simulation_distance))
    java = Path(build_dashboard.javac()).with_name("java")
    subprocess.run([java, PARITY / "FixSetOrder.java", base / "jdk"], check=True)


def mods_of(side: str, base: Path) -> list[str]:
    side = side.replace("same-dice", SAME_DICE).split("~")[0]
    everything = sorted(p.stem for p in (base / "mods").glob("*.jar") if p.stem != "parityprobe")
    if side == "vanilla" or re.fullmatch(r"again\d*", side):
        chosen = []
    elif side.startswith("+"):
        chosen = side[1:].split("+")
        chosen += ["fabric-api"] * (chosen[0] != "ferritecore")
    elif side == "pack" or side.startswith("pack-"):
        gone = side.split("-", 1)[1].split("-") if "-" in side else []
        chosen = [m for m in everything if m not in gone]
        if missing := [m for m in gone if m not in everything]:
            raise SystemExit(f"unknown mod in side {side}: {missing}")
    else:
        raise SystemExit(f"unknown side {side}")
    if unknown := [m for m in chosen if m not in everything]:
        raise SystemExit(f"unknown mod in side {side}: {unknown}")
    return sorted(set(chosen)) + ["parityprobe"]


class Side:
    """One running server."""

    def __init__(self, side: str, base: Path, work: Path, java: str, sort_chunks: bool = False):
        self.side, self.work = side, work
        shutil.copytree(base / "server", work, dirs_exist_ok=True)
        (work / "mods").mkdir()
        mods = mods_of(side, base)
        for mod in mods:
            shutil.copy2(base / "mods" / f"{mod}.jar", work / "mods")
        if mods != ["parityprobe"]:
            shutil.copytree(mr.ROOT / "server" / "config", work / "config")
            with (work / "config" / "lithium.properties").open("a") as f:
                f.writelines(f"\nmixin.{option}=false" for option in side.replace("same-dice", SAME_DICE).split("~")[1:])
        st.set_property(work / "server.properties", "server-port", str(st.free_port()))
        # hashCode=2: identity hashes are otherwise random too
        self.srv = st.Server([java, "-Xms1500M", "-Xmx1500M", "-XX:+UnlockExperimentalVMOptions", "-XX:hashCode=2",
                              f"-Dparityprobe.sortChunks={str(sort_chunks).lower()}",
                              f"--patch-module=java.base={base / 'jdk'}", "-jar", "server.jar", "--nogui"], work, work / "console.log")
        if not self.srv.wait_for(r"Done \(", 300):
            raise RuntimeError(f"{side}: server did not start, see {work / 'console.log'}")
        self.ask("tick freeze", r"(?i)frozen")
        for cmd in SETTINGS:
            self.srv.send(cmd)

    def ask(self, cmd: str, expect: str, timeout: float = 600) -> str:
        m = self.srv.command(cmd, f"{expect}|{BAD_ANSWER.pattern.replace('No entity was found|', '')}", timeout)
        if m and not re.search(expect, m.group(0)):
            raise RuntimeError(f"{self.side}: '{cmd}' was refused: {m.string.strip()}")
        if not m:
            raise RuntimeError(f"{self.side}: no answer to '{cmd}', see {self.work / 'console.log'}")
        return m.group(0)

    def run(self, name: str, scenario: Scenario, seed: int, x: int, z: int) -> dict[str, str]:
        """Build and run one scenario; returns the recorded files."""
        r = scenario.chunks * 16
        area = f"{x - r} {z - r} {x + r + 15} {z + r + 15}"
        self.ask(f"forceload add {area}", r"(?i)force.?load|no chunks were marked")
        if scenario.nether:
            self.ask(f"execute in the_nether run forceload add {x // 8 - 48} {z // 8 - 48} {x // 8 + 48} {z // 8 + 48}", r"(?i)force.?load|no chunks were marked", 300)
        self.ask("probe leave", "probe leave")
        self.ask("probe clear", "probe clear")
        for cmd in SETTINGS:
            self.srv.send(cmd)
        mark = len(self.srv.lines)
        self.commands(scenario.prepare, x, z)
        self.ask(f"tick sprint {40 if scenario.prepare else 2}", "Sprint completed")
        self.ask("probe clear", "probe clear")
        self.ask(f"probe begin {seed}", "probe begin")
        # A player ticks even while the game is frozen, and nobody controls for how many ticks, so it joins in tick 0 of the run
        player = [cmd for cmd in scenario.build if cmd.startswith(("player: ", "probe join"))]
        self.commands([cmd for cmd in scenario.build if cmd not in player], x, z)
        self.commands(player, x, z, "probe at 0 ")
        if player:
            self.commands([cmd.replace("join", "watch") for cmd in player if cmd.startswith("probe join")], x, z)
        deadline = time.time() + 120
        while "ready" not in self.ask("probe ready", r"probe (ready|loading)"):
            if time.time() > deadline:
                raise RuntimeError(f"{self.side} {name}: the chunks did not finish loading")
        self.ask("seed", r"Seed")
        if bad := [line for line in self.srv.lines[mark:] if BAD_ANSWER.search(line)]:
            raise RuntimeError(f"{self.side} {name}: a build command failed: {bad[0]}")
        files = f"{name}-{seed}"
        for tick, commands in scenario.then:
            self.commands(commands, x, z, f"probe at {tick} ")
        self.ask(f"probe run {files} {scenario.ticks} {scenario.every} {x - r} -63 {z - r} {x + r + 15} {-60 + scenario.height} {z + r + 15}",
                 "Sprint completed")
        if bad := [line for line in self.srv.lines[mark:] if BAD_ANSWER.search(line) and "No entity was found" not in line]:
            raise RuntimeError(f"{self.side} {name}: a command failed: {bad[0]}")
        self.ask(f"forceload remove {area}", r"(?i)force.?load|no chunks")
        out = {}
        for kind in ("trace", "blocks", "entities", "chunks", "state"):
            path = self.work / "probe" / f"{files}.{kind}"
            out[kind] = path.read_text(encoding="utf-8")
            path.unlink()
        return out

    def commands(self, commands: list[str], x: int, z: int, prefix: str = "") -> None:
        for cmd in commands:
            who = "execute as @a at @s run " if cmd.startswith("player: ") else f"execute positioned {x} -60 {z} run "
            self.srv.send(prefix + who + cmd.removeprefix("player: "))

    def stop(self) -> None:
        self.srv.send("stop")
        try:
            self.srv.proc.wait(timeout=180)
        except subprocess.TimeoutExpired:
            self.srv.proc.kill()


def first_difference(a: dict[str, str], b: dict[str, str]) -> str | None:
    """None if both runs are identical, otherwise where they part.

    C2ME ticks the same chunks in another order. That alone is not counted; what it leads to shows up in the other records."""
    a, b = (one | {"chunks": re.sub(r" order \w+", "", one["chunks"])} for one in (a, b))
    if all(a[k] == b[k] for k in a):
        return None
    parts = []
    for one, two in zip(a["chunks"].splitlines(), b["chunks"].splitlines()):
        if one != two:
            parts.append(f"chunks: '{one}' / '{two}'")
            break
    for one, two in zip(a["trace"].splitlines(), b["trace"].splitlines()):
        if one != two:
            fa, fb = one.split(), two.split()
            what = [n for n, i in (("blocks", 3), ("containers", 5), ("entities", 8)) if fa[i] != fb[i]]
            parts.append(f"first at tick {fa[0]} in {', '.join(what)}")
            break
    for one, two in zip(a["entities"].splitlines(), b["entities"].splitlines()):
        if one != two:
            tick, number, kind, _ = one.split()
            parts.append(f"entity {kind} ({number}) at tick {tick}")
            break
    for n, (one, two) in enumerate(zip(a["blocks"].splitlines(), b["blocks"].splitlines())):
        if one != two:
            parts.append(f"block change {n}: '{one}' / '{two}'")
            break
    la, lb = a["state"].splitlines(), b["state"].splitlines()
    different = len(set(la) ^ set(lb))
    parts.append(f"end: {different} different lines of {len(la)}/{len(lb)}")
    return "; ".join(parts)


def run_side(side: str, names: list[str], base: Path, tmp: Path, java: str, seeds: list[int], ticks: int | None,
             sort_chunks: bool, end_only: bool = False) -> dict:
    results = {}
    server = None
    order = list(SCENARIOS)
    for name in names:
        scenario = replace(SCENARIOS[name], ticks=ticks or SCENARIOS[name].ticks)
        if end_only:
            scenario = replace(scenario, every=scenario.ticks)
        for number, seed in enumerate(seeds):
            try:
                if server is None:
                    server = Side(side, base, Path(tempfile.mkdtemp(prefix=f"{side[:40]}-", dir=tmp)), java, sort_chunks)
                t0 = time.time()
                results[name, seed] = server.run(name, scenario, seed, order.index(name) * 512, number * 512)  # fresh ground for every run
                print(f"{side}: {name} seed {seed} done in {time.time() - t0:.0f}s", file=sys.stderr, flush=True)
            except (RuntimeError, OSError) as e:
                results[name, seed] = e
                print(f"{side}: {name} seed {seed} FAILED: {e}", file=sys.stderr, flush=True)
                if server:
                    server.srv.proc.kill()
                server = None
    if server:
        server.stop()
    return results


def statistics(sides: list[str], names: list[str], amount: int, base: Path, work: Path, java: str, jobs: int, report: Path | None) -> int:
    """Run every scenario with many seeds, no seed twice, and compare the averages of what comes out."""
    per_server = 10
    parts = []  # (side, seeds)
    for i, side in enumerate(["vanilla"] + sides):
        seeds = range(1 + i * amount, 1 + (i + 1) * amount)
        parts += [(side, list(seeds[k:k + per_server])) for k in range(0, amount, per_server)]
    values: dict[str, dict[str, dict[str, list[float]]]] = {name: {side: {} for side in ["vanilla"] + sides} for name in names}

    broken: list[str] = []

    def one_part(part: tuple[str, list[int]]) -> None:
        side, seeds = part
        for (name, _), files in run_side(side, names, base, work, java, seeds, None, False, end_only=True).items():
            if not isinstance(files, dict):
                broken.append(f"{side} {name}: {files}")
                continue
            for key, value in SCENARIOS[name].measure(State.parse(files["state"])).items():
                values[name][side].setdefault(key, []).append(value)  # append is atomic

    with ThreadPoolExecutor(jobs) as pool, contextlib.redirect_stdout(io.StringIO()):
        list(pool.map(one_part, parts))
    if report:
        report.with_suffix(".json").write_text(json.dumps(values))

    if broken:
        raise SystemExit("\n".join(["these runs gave no result:"] + broken))
    rows = []
    for name in names:
        for key, vanilla in values[name]["vanilla"].items():
            for side in sides:
                rows.append((name, key, side, vanilla, values[name][side][key]))
    chances = {side: holm([permutation_test(a, b) for _, _, s, a, b in rows if s == side]) for side in sides}
    failed = False
    lines = [f"{amount} runs per side, every run with its own seed. +- is the 95 % range of the average.", "",
             "| Scenario | Measured | vanilla | " + " | ".join(f"{side} | p" for side in sides) + " |",
             "|---|---|---|" + "---|---|" * len(sides)]
    for name in names:
        for key, vanilla in values[name]["vanilla"].items():
            cells = [average(vanilla)]
            for side in sides:
                p = chances[side].pop(0)
                failed |= p < 0.01 and not side.startswith("again")
                cells += [average(values[name][side][key]), "1" if p > 0.995 else f"{p:.2g}"]
            lines.append(f"| {name} | {key} | " + " | ".join(cells) + " |")
    lines += ["", "p is the chance of seeing at least this distance between two sides that behave the same, corrected for the number of",
              "comparisons (Holm). Below 0.01 counts as a difference."]
    print("\n".join(lines))
    if report:
        report.write_text("\n".join(lines) + "\n")
    return failed


def average(values: list[float]) -> str:
    spread = 1.96 * stdev(values) / len(values) ** 0.5
    digits = 1 if mean(values) >= 10 else 2
    return f"{mean(values):.{digits}f} +- {spread:.{digits}f}"


def permutation_test(a: list[float], b: list[float], rounds: int = 20000) -> float:
    """How often two random halves of all values are at least as far apart as a and b."""
    r = random.Random(1)
    both, seen = a + b, abs(mean(a) - mean(b)) - 1e-9
    total, n, m = sum(both), len(a), len(b)
    hits = 0
    for _ in range(rounds):
        part = sum(r.sample(both, n))
        hits += abs(part / n - (total - part) / m) >= seen
    return (hits + 1) / (rounds + 1)


def holm(chances: list[float]) -> list[float]:
    order = sorted(range(len(chances)), key=chances.__getitem__)
    out, worst = [0.0] * len(chances), 0.0
    for rank, i in enumerate(order):
        worst = max(worst, min(1.0, chances[i] * (len(chances) - rank)))
        out[i] = worst
    return out


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("names", nargs="*", help="scenarios, or the groups mechanics and chance (default: the short set)")
    ap.add_argument("--all", action="store_true", help="all scenarios")
    ap.add_argument("--sides", nargs="+", default=["again", "pack-async", "pack"], help="compared with vanilla")
    ap.add_argument("--seeds", type=int, nargs="+", default=[1])
    ap.add_argument("--sort-chunks", action="store_true", help="tick chunks in the same order on all sides (C2ME changes it)")
    ap.add_argument("--simulation-distance", type=int, help="on all sides (default: the pack's)")
    ap.add_argument("--ticks", type=int, help="stop after this many ticks, to look at the first difference")
    ap.add_argument("--every", type=int, help="record the state every so many ticks (default: set per scenario)")
    ap.add_argument("--java", default=os.environ.get("JAVA_BIN", "java"))
    ap.add_argument("--cache", type=Path, default=mr.ROOT / ".cache")
    ap.add_argument("--strict", action="store_true", help="fail if any side differs from vanilla, not only if one gives no result")
    ap.add_argument("--stats", type=int, metavar="N", help="compare averages over N runs per side instead of tick by tick")
    ap.add_argument("--report", type=Path, help="with --stats: also write the table to this file, and the values next to it as JSON")
    ap.add_argument("--jobs", type=int, default=3, help="servers at the same time")
    ap.add_argument("--keep", type=Path, help="keep the recorded files in this folder")
    args = ap.parse_args()
    if args.stats and not args.names:
        args.names = [n for n, s in SCENARIOS.items() if s.measure]
    args.names = [n for name in args.names for n in GROUPS.get(name, [name])]
    names = args.names or [n for n, s in SCENARIOS.items() if args.all or s.core]
    if args.every:
        SCENARIOS.update({n: replace(s, every=args.every) for n, s in SCENARIOS.items()})
    if unknown := [n for n in names if n not in SCENARIOS]:
        raise SystemExit(f"unknown scenario {unknown}, there are {', '.join(SCENARIOS)}")

    tmp = Path(tempfile.mkdtemp(prefix="mc-parity-"))
    prepare(tmp / "base", args.cache, args.simulation_distance)
    work = tmp / "work"
    work.mkdir()
    sides = ["vanilla"] + args.sides
    for side in sides:
        mods_of(side, tmp / "base")  # stops here if a name is wrong
    if args.stats:
        failed = statistics(args.sides, names, args.stats, tmp / "base", work, args.java, args.jobs, args.report)
        shutil.rmtree(tmp, ignore_errors=True)
        return failed
    # Server.send prints every command; with several servers at once that is only noise
    with ThreadPoolExecutor(args.jobs) as pool, contextlib.redirect_stdout(io.StringIO()):
        jobs = {side: pool.submit(run_side, side, names, tmp / "base", work, args.java, args.seeds, args.ticks, args.sort_chunks) for side in sides}
        results = {side: job.result() for side, job in jobs.items()}
    if args.keep:
        for side, runs in results.items():
            for (name, seed), files in runs.items():
                if isinstance(files, dict):
                    (args.keep / side).mkdir(parents=True, exist_ok=True)
                    for kind, text in files.items():
                        (args.keep / side / f"{name}-{seed}.{kind}").write_text(text)

    failed = False
    for name in names:
        for seed in args.seeds:
            vanilla = results["vanilla"][name, seed]
            print(f"{name} seed {seed}: {SCENARIOS[name].title}")
            for side in args.sides:
                other = results[side][name, seed]
                if not isinstance(vanilla, dict) or not isinstance(other, dict):
                    text = f"NO RESULT: {vanilla if not isinstance(vanilla, dict) else other}"
                    failed = True
                else:
                    difference = first_difference(vanilla, other)
                    failed |= args.strict and difference is not None
                    text = "identical" if difference is None else f"DIFFERENT, {difference}"
                print(f"  {side:14} {text}")
    if failed and not args.strict:
        print(f"server folders kept at {tmp}")
    else:
        shutil.rmtree(tmp, ignore_errors=True)
    return failed


if __name__ == "__main__":
    sys.exit(main())
