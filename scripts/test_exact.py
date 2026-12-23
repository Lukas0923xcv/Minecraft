#!/usr/bin/env python3
"""Check that the exactmobs prototype (exact/) gives the same mobs as vanilla, bit for bit.

    python scripts/test_exact.py [--minimal] [--part 1/2] [--only packed,blocks]

Like test_crowd.py: every scenario runs twice without the engine, to show that it is repeatable, and then with it,
once without worker threads, once with workers that are held up at random moments, and once while the original
runs next to every shortcut. After every 60 ticks the position, motion, rotation, health and random state of every
mob goes into a hash, and all hashes have to be equal. The engine also counts what it did, so a run in which it
never took part fails too.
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
import test_crowd as tc  # noqa: E402

# The light is calculated on other threads, and what zombies do depends on it. Every snow layer that a snow golem
# puts down starts such a calculation, so vanilla isn't repeatable then. In a closed dark box the light is always 0.
# The random numbers of the world itself (random ticks, blocks that break) also differ from run to run.
DARK_BOX = "fill -1 -60 -1 11 -55 11 bedrock outline"

SCENARIOS = tc.SCENARIOS | {
    # more than 24 neighbours hurt: mobs die and slimes split in the middle of a tick
    "cramming": ("zombified_piglin,slime,cow", 900, 9, 24, []),
    # Snow golems put snow at the feet of others and melt, sheep eat grass, plates open trapdoors.
    # No creepers: they would blow up the floor and let light in
    "blocks": ("zombified_piglin,snow_golem,zombie,sheep", 900, 11, 0, [
        DARK_BOX, "gamerule random_tick_speed 0", "fill 0 -60 0 10 -60 10 grass_block",
        "fill 2 -59 2 8 -59 2 oak_pressure_plate", "fill 2 -59 3 8 -59 3 oak_trapdoor",
        "fill 2 -59 7 8 -59 7 oak_pressure_plate", "fill 2 -59 8 8 -59 8 oak_trapdoor",
        "later: summon lightning_bolt 2 -59 8", "later: effect give @e[type=sheep] levitation 5"]),
    # TNT throws, hurts and kills. Nothing may break, not even snow, which can't lie on barriers
    "blasts": ("zombified_piglin,snow_golem,zombie,sheep", 900, 11, 0, [
        "fill -1 -60 -1 11 -55 11 barrier outline", "summon tnt 3 -58 3 {fuse:25}", "summon tnt 8 -58 7 {fuse:45}",
        "later: summon tnt 5 -58 8 {fuse:20}"]),
    # Sixteen sections meet here, so mobs change their sections and the section keys are negative too
    "border": ("zombified_piglin,zombie", 1000, 11, 0, ["execute as @e[type=!player] at @s run tp @s ~-5.5 ~ ~-5.5"]),
}
# border needs a cage around the origin instead of the usual one
BORDER_CAGE = ["fill -7 -60 -7 6 -55 6 air", "fill -7 -60 -7 6 -55 6 glass hollow"]
SCENARIOS["border"][4][:0] = BORDER_CAGE

COMMON = ["-Dexact.stats=true", "-Dexact.min=16", "-Dexact.max-odd=100000"]


def run(base: Path, work: Path, java: str, scenario: tuple, options: str, rounds: int) -> tuple[list[str], str]:
    try:
        return tc.run(base, work, java, scenario, options, rounds)
    except SystemExit:
        # two servers that start at the same moment can pick the same free port
        if "FAILED TO BIND TO PORT" not in (work / "console.log").read_text(errors="replace"):
            raise
        shutil.rmtree(work)
        return tc.run(base, work, java, scenario, options, rounds)


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--java", default=os.environ.get("JAVA_BIN", "java"))
    ap.add_argument("--cache", type=Path, default=mr.ROOT / ".cache")
    ap.add_argument("--rounds", type=int, default=3)
    ap.add_argument("--jobs", type=int, default=3, help="servers at the same time")
    ap.add_argument("--minimal", action="store_true", help="against vanilla: only Fabric API, and mobcrowd switched off")
    ap.add_argument("--part", default="1/1", metavar="N/M", help="only every Mth scenario, starting with the Nth")
    ap.add_argument("--only", help="names of scenarios, with commas")
    ap.add_argument("--jittered", type=int, default=1, help="runs with random delays")
    args = ap.parse_args()
    part, parts = map(int, args.part.split("/"))
    names = args.only.split(",") if args.only else list(SCENARIOS)[part - 1::parts]

    tmp = Path(tempfile.mkdtemp(prefix="mc-exact-"))
    tc.prepare(tmp / "base", args.cache, args.minimal)
    build_dashboard.build(mr.load_modpack(), args.cache, tmp / "base" / "mods" / "exactmobs.jar", "exact")
    # The engine records pushes where vanilla makes them, and mobcrowd's shortcut for boats goes around that
    crowd = "-Dmobcrowd.enabled=false" if args.minimal else "-Dmobcrowd.boats=false"
    setups = {
        "vanilla": ["-Dexact.enabled=false", "-Dmobcrowd.enabled=false"],
        "again": ["-Dexact.enabled=false", "-Dmobcrowd.enabled=false"],
        "1 core": [*COMMON, "-Dexact.threads=0", crowd],
    }
    for i in range(args.jittered):
        setups[f"cores {i + 1}"] = [*COMMON, "-Dexact.threads=3", "-Dexact.jitter=true", crowd]
    # also calls the original for every shortcut and compares the two
    setups["checked"] = [*COMMON, "-Dexact.threads=1", "-Dexact.verify=true", crowd]
    failed = False
    results = []
    with ThreadPoolExecutor(args.jobs) as pool, contextlib.redirect_stdout(io.StringIO()):
        jobs = {}
        for name in names:
            for setup, flags in setups.items():
                work = tmp / f"{name}-{setup.replace(' ', '-')}"
                options = tmp / f"{work.name}.args"
                options.write_text("\n".join(flags))
                jobs[name, setup] = pool.submit(run, tmp / "base", work, args.java, SCENARIOS[name], f"@{options}", args.rounds)
        for name in names:
            runs = {}
            for setup in setups:
                try:
                    runs[setup] = jobs[name, setup].result()
                except (Exception, SystemExit) as e:
                    runs[setup] = ([f"FAILED: {e}"], "")
            expected = runs["vanilla"][0]
            result = "same"
            if expected != runs["again"][0]:
                result = "FAIL: not repeatable even in vanilla"
            elif any(hashes != expected for hashes, _ in runs.values()):
                result = "FAIL: the engine changes the result"
            details = []
            for setup, (hashes, log) in runs.items():
                details.append(f"  {setup:8} " + " | ".join(hashes))
                if setup not in ("vanilla", "again"):
                    m = re.search(r"exactmobs stats: \d+ phases, \d+ restarts, (\d+) mobs pushed.*", log)
                    details.append("           " + (m.group(0) if m else "no statistics"))
                    wrong = re.search(r"exactmobs verify: \d+ collisions, (\d+) wrong.*", log)
                    if setup == "checked":
                        details.append("           " + (wrong.group(0) if wrong else "no verify line"))
                        if result == "same" and (not wrong or int(wrong.group(1)) != 0):
                            result = "FAIL: a shortcut gives another result"
                    if result == "same" and (not m or int(m.group(1)) == 0):
                        result = "FAIL: the engine did nothing"
            failed |= result != "same"
            results += [f"{name}: {result}", *details]
    print("\n".join(results))
    if failed:
        print(f"server folders kept at {tmp}")
        return 1
    shutil.rmtree(tmp, ignore_errors=True)
    return 0


if __name__ == "__main__":
    sys.exit(main())
