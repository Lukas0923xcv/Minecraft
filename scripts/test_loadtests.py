#!/usr/bin/env python3
"""Check /loadtest and /mobtest on local servers: they run, stop and leave nothing behind.

    python scripts/test_loadtests.py dist/minecraft-server-*.zip      (needs JDK 25)

Counts are small, so this says nothing about speed. Every scenario runs from start to result; the 90
second hold is sped up with `tick sprint`. Then come stopping, blocks in the way, a normal shutdown and
kill -9 in the middle of a test, and simulated players must leave no data. Several servers run at once.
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
import time
import zipfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import smoke_test as st  # noqa: E402

AREA = "-16 150 -16 31 163 31"  # the lowest 14 layers of a test at 0,0; more is over the limit of /fill
AREA_AT = "execute positioned 0 150 0 run "
TAGS = ("perfdash_loadtest", "perfdash_mobtest")
START = r"\[(?:loadtest|mobtest)\] .* started.*"
END = r"\[(?:loadtest|mobtest)\] (Result: .*|.* ended early: .*|failed.*)"


class Failed(Exception):
    pass


class Case:
    """One server folder with a flat world, so a test always starts at y=150 if the place is free."""

    def __init__(self, base: Path, name: str, java: str):
        self.java = java
        self.dir = base.parent / name / "server"
        shutil.copytree(base, self.dir)
        self.lines: list[str] = []  # of earlier starts
        self.boot()

    def boot(self):
        st.set_property(self.dir / "server.properties", "server-port", str(st.free_port()))
        self.srv = st.Server([self.java] + st.jvm_flags("2G") + ["-jar", "server.jar", "--nogui"], self.dir,
                             self.dir.parent / f"console-{time.time_ns()}.log")
        if not self.srv.wait_for(r"Done \(", 300):
            raise Failed("server did not start")
        self.ask("forceload add -112 -112 127 127", r"(?i)force.?load")

    def ask(self, command: str, expect: str, timeout: float = 60) -> re.Match:
        found = self.srv.command(command, expect, timeout)
        if not found:
            raise Failed(f"no answer to '{command}' (expected {expect})")
        return found

    def count(self, selector: str) -> int:
        found = self.ask(f"execute if entity @e[{selector}]", r"Test (failed|passed(?:\W+[Cc]ount: (\d+))?)")
        return 0 if found.group(1) == "failed" else int(found.group(2) or 1)

    def start(self, test: str, y: int = 150):
        found = self.ask(AREA_AT + test, f"{START}|{END}|in the way|Incorrect argument", 120)
        if test.startswith("loadtest") and f"started at y={y}:" not in found.group(0):
            raise Failed(f"{test} did not start at y={y}: {found.group(0)}")

    def hold(self, test: str, y: int = 150):
        """Starts a test and waits until its 90 seconds begin with everything in place."""
        mark = len(self.srv.lines)
        self.start(test, y)
        found = self.srv.wait_for(rf"Checking if|{END}", 240, mark)
        if not found or "Checking if" not in found.group(0):
            raise Failed(f"{test} did not get to the hold: {found and found.group(0)}")
        time.sleep(3)

    def finish(self, test: str):
        """The rest of a test, as fast as the server can tick."""
        mark = len(self.srv.lines)
        self.srv.send("tick sprint 2400")
        found = self.srv.wait_for(END, 300, mark)
        if not found or not found.group(1).startswith("Result"):
            raise Failed(f"{test} gave no result: {found and found.group(0)}")
        self.srv.send("tick sprint stop")
        self.srv.wait_for(r"Sprint completed|No tick sprint", 30, mark)

    def clean(self, after: str):
        time.sleep(1)
        for tag in TAGS:
            if left := self.count(f"tag={tag}"):
                raise Failed(f"{after}: {left} entities left behind")
        if self.count("type=item") or self.count("type=experience_orb"):
            raise Failed(f"{after}: items or XP orbs left behind")
        # The layers far above are empty, so every difference is a block that was left.
        self.ask(f"execute if blocks {AREA} -16 300 -16 all", r"Test passed")
        if (self.dir / "world/perfdash-loadtest.properties").exists():
            raise Failed(f"{after}: the note for a crash is still there")

    def full(self, test: str, *during):
        self.hold(test)
        for check in during:
            check()
        self.finish(test)
        self.clean(test)

    def stop(self):
        self.srv.send("stop")
        if self.srv.proc.wait(180) != 0:
            raise Failed(f"server exited with code {self.srv.proc.returncode}")
        self.lines += self.srv.lines

    def kill(self):
        self.srv.proc.kill()
        self.srv.proc.wait()

    def expect(self, what: str, found: int, wanted: int):
        if found < wanted:
            raise Failed(f"only {found} of {wanted} {what}")


def blocks(case: Case):
    case.full("loadtest hoppers 10 320")
    # twice in the same place: planned ticks of the first repeaters must not disturb the next ones
    case.full("loadtest redstone 10 50")
    case.full("loadtest redstone 10 50")

    # a block in the way moves the test up, and is still there afterwards
    case.ask("setblock 0 150 0 stone", r"Changed the block")
    case.hold("loadtest hoppers 10 160", 151)
    case.ask("loadtest stop", r"ended early: Stopped")
    case.ask("execute if block 0 150 0 stone", r"Test passed")
    # no gap that is high enough for the largest test
    case.ask("setblock 0 150 0 air", r"Changed the block")
    case.ask("setblock 0 235 0 stone", r"Changed the block")
    case.ask(AREA_AT + "loadtest hoppers 10 100000", r"Blocks or players are in the way")
    case.ask("setblock 0 235 0 air", r"Changed the block")

    # a normal shutdown in the middle of a test
    case.hold("loadtest hoppers 10 160")
    case.stop()
    case.boot()
    case.clean("shutdown")
    case.stop()


def entities(case: Case):
    case.full("loadtest items 10 500", lambda: case.expect("items", case.count("type=item"), 500))
    case.full("loadtest drops 10 200")
    case.full("loadtest orbs 10 300", lambda: case.expect("orbs", case.count("type=experience_orb"), 300))
    case.full("loadtest villagers 10 40",
              lambda: case.expect("villagers", case.count("type=villager"), 40),
              lambda: case.expect("villagers with a job", case.count('type=villager,nbt={VillagerData:{profession:"minecraft:fletcher"}}'), 30),
              lambda: case.expect("villagers with a bed", case.count('type=villager,nbt={Brain:{memories:{"minecraft:home":{}}}}'), 30))
    case.ask("loadtest results", r"villagers, 10 TPS: 40")
    case.stop()


def players(case: Case):
    case.full("loadtest players 10 12", lambda: case.expect("players", case.count("type=player"), 12))
    if case.count("type=player"):
        raise Failed("simulated players are still online")
    case.full("loadtest goldfarm 10 40", lambda: case.expect("dropped items", case.count("type=item"), 1),
              lambda: case.ask("execute if entity @e[type=zombified_piglin]", "Test failed"))  # killed at once
    case.full("mobtest 10 300", lambda: case.expect("mobs", case.count("tag=perfdash_mobtest"), 300))
    case.stop()
    if any("moved too quickly" in line or "moved wrongly" in line for line in case.lines):
        raise Failed("the server rejected moves of simulated players")
    saved = [p for p in (case.dir / "world").rglob("*") if p.is_file() and "players" in p.relative_to(case.dir).parts]
    cache = case.dir / "usercache.json"
    if saved or cache.exists() and "loadtest_" in cache.read_text():
        raise Failed(f"data of simulated players was saved: {saved or cache}")


def crash(case: Case):
    for test in ("loadtest villagers 10 40", "loadtest redstone 10 50", "mobtest 10 200"):
        case.hold(test)
        case.ask("save-all flush", r"Saved the game", 60)
        case.kill()
        case.boot()
        if not any("cut off by a crash" in line for line in case.srv.lines):
            raise Failed(f"{test}: the start after a crash did not clear the area")
        time.sleep(5)  # entities load after the chunks
        case.clean(f"{test} after kill -9")
    case.stop()


CASES = (blocks, entities, players, crash)


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("zip", type=Path)
    ap.add_argument("--java", default=os.environ.get("JAVA_BIN", "java"))
    ap.add_argument("--jobs", type=int, default=2, help="servers at the same time")
    ap.add_argument("--only", help="names of the parts to run, separated by commas")
    args = ap.parse_args()

    tmp = Path(tempfile.mkdtemp(prefix="mc-load-"))
    base = tmp / "base"
    with zipfile.ZipFile(args.zip) as zf:
        zf.extractall(base)
    (base / "eula.txt").write_text("eula=true\n")  # accepted in the temp copy only
    st.set_property(base / "server.properties", "level-type", "minecraft\\\\:flat")
    st.set_property(base / "server.properties", "generator-settings",
                    '{"biome":"minecraft:plains","layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:dirt","height":3}]}')
    # The seed is random, and a village next to the test drops items of its own
    st.set_property(base / "server.properties", "generate-structures", "false")
    st.prefetch_vanilla(base)

    def run(part) -> list[str]:
        case = None
        began = time.time()
        try:
            case = Case(base, part.__name__, args.java)
            part(case)
            problems = st.analyse(case.dir, case.lines)
            problems += [line for line in case.lines if "] failed" in line and "test]" in line]
        except Failed as e:
            problems = [str(e)]
            if case:
                problems += [line for line in case.srv.lines[-300:] if "test]" in line][-12:]
        finally:
            if case and case.srv.proc.poll() is None:
                case.kill()
        print(f"{part.__name__}: {'FAIL' if problems else 'ok'} ({time.time() - began:.0f} s)", file=sys.__stdout__, flush=True)
        for problem in problems:
            print(f"  {problem[:300]}", file=sys.__stdout__, flush=True)
        return problems

    parts = [p for p in CASES if not args.only or p.__name__ in args.only.split(",")]
    # Server.send prints every command; with several servers at once that is only noise
    with ThreadPoolExecutor(args.jobs) as pool, contextlib.redirect_stdout(io.StringIO()):
        failed = any(list(pool.map(run, parts)))
    if failed:
        print(f"server folders kept at {tmp}")
        return 1
    shutil.rmtree(tmp, ignore_errors=True)
    return 0


if __name__ == "__main__":
    sys.exit(main())
