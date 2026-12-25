#!/usr/bin/env python3
"""Check that the mobcrowd mod (crowd/) leaves the behaviour of mobs exactly as it is.

    python scripts/test_crowd.py [--minimal] [--part 1/2]
    python scripts/test_crowd.py --async

Each scenario fills a cage with mobs and starts the server twice, with and without mobcrowd, using the same
random seeds. After every 60 ticks the position, motion, rotation and health of every mob is hashed, bit
for bit. The hashes of both runs have to be equal. A third run without mobcrowd shows that the
scenario itself is repeatable; without that, equal or different hashes would mean nothing.

The last scenario also asks vanilla at every single neighbour search, line of sight and other shortcut, and
compares the answers.

Async is left out here: it ticks mobs on several threads, so two runs with it are never the same.

What Async needs is checked on its own: `crowdtest race` searches on some threads while others move mobs, and
with --async a player on a server with Async watches a crowd with loot. Afterwards the client's picture has to match,
and the player has to tick before the mobs every time.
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
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import build_dashboard  # noqa: E402
import modrinth as mr  # noqa: E402
import smoke_test as st  # noqa: E402
from build import fetch_verified  # noqa: E402

MIXED = ("zombified_piglin,cow,sheep,chicken,zombie,slime,iron_golem,spider,bat,armor_stand,creeper,ghast,wolf,"
         "parrot,horse,magma_cube")
# All mobs with a brain except piglins, and shulkers, which are solid
BRAINS = ("villager,hoglin,frog,allay,goat,axolotl,camel,creaking,shulker,warden,armadillo,sniffer,copper_golem,happy_ghast,"
          "breeze,tadpole,zoglin,nautilus,zombie_nautilus")
# Walls of all shapes for the lines of sight. Mobs that end up inside a block look out of it.
ROOMS = [
    "fill 3 -59 0 3 -57 9 glass", "fill 6 -59 4 6 -58 13 stone_slab[type=top]", "fill 9 -59 0 9 -57 7 oak_fence",
    "fill 10 -59 7 13 -58 7 oak_stairs[facing=north]", "fill 0 -57 11 3 -57 13 oak_trapdoor[half=top]",
    "fill 4 -58 11 5 -58 13 oak_trapdoor[half=bottom]", "fill 4 -59 2 5 -57 2 oak_trapdoor[open=true]",
    "fill 10 -59 10 11 -58 11 water", "fill 12 -59 11 13 -57 11 scaffolding", "fill 7 -59 1 8 -59 3 powder_snow",
    "fill 0 -59 5 2 -59 5 soul_sand", "fill 12 -58 2 13 -58 4 iron_bars", "setblock 1 -58 3 cake",
    "fill 6 -59 1 6 -59 3 ladder", "fill 6 -58 1 6 -58 3 oak_trapdoor[open=true]",
]
SCENARIOS = {
    # name: (mobs, count, cage size, max_entity_cramming, commands after spawning[, "corners"])
    # A command with "later: " in front runs after the first round, when the mobs are already indexed.
    "packed": ("zombified_piglin", 1500, 11, 0, []),
    # squeezed into the corners, where a crowd ends up by itself after a few minutes
    "corners": ("zombified_piglin,zombified_piglin,zombified_piglin,husk", 1100, 11, 24, [], "corners"),
    "mixed": (MIXED, 900, 14, 24, []),
    "terrain": ("zombified_piglin,zombie,cow,spider", 1000, 24, 0, [
        "fill 3 -59 3 20 -57 12 ladder", "fill 5 -59 16 20 -59 20 water",
        "team add a", "team modify a collisionRule pushOwnTeam", "team join a @e[type=zombie]",
        "team add b", "team modify b collisionRule never", "team join b @e[type=cow]"]),
    # a vehicle isn't pushed and a passenger doesn't push; the sheep get off again later
    "riders": ("zombified_piglin,cow,zombie,sheep", 800, 11, 0, [
        "execute as @e[type=zombie] at @s run ride @s mount @e[type=cow,sort=nearest,limit=1]",
        "execute as @e[type=sheep] at @s run ride @s mount @e[type=zombified_piglin,sort=nearest,limit=1]",
        "later: execute as @e[type=sheep] run ride @s dismount"]),
    # Boats pick up mobs, push boats and mobs by different rules, and are solid. At different heights they lie
    # on top of each other. Some mobs get out again later.
    "boats": ("oak_boat,zombified_piglin,birch_chest_boat,cow,oak_boat,zombified_piglin,bamboo_raft,minecart", 700, 11, 24, [
        "execute as @e[type=oak_boat,limit=60] at @s run tp @s ~ ~1.5 ~",
        "later: execute as @e[type=cow] run ride @s dismount"], "corners"),
    # Piglins look for gold, for zombified ones to run away from and for wither skeletons to fight. Some of the mobs
    # are hard to see, and later others are.
    "piglins": ("piglin,zombified_piglin,piglin,piglin_brute,piglin,creeper,piglin,skeleton,piglin,wither_skeleton", 600, 14, 0, [
        *ROOMS, "execute as @e[type=piglin,limit=60] run data merge entity @s {IsBaby:1b}",
        "execute as @e[type=creeper] at @s run summon item ~ ~2 ~ {Item:{id:'minecraft:gold_ingot'}}",
        "execute as @e[type=creeper] at @s run summon item ~ ~2 ~ {Item:{id:'minecraft:porkchop'}}",
        "item replace entity @e[type=zombified_piglin,limit=30] armor.head with piglin_head",
        "effect give @e[type=wither_skeleton,limit=30] invisibility infinite",
        "later: item replace entity @e[type=zombified_piglin] armor.head with golden_helmet",
        "later: effect clear @e[type=wither_skeleton]",
        "later: effect give @e[type=piglin_brute,limit=30] invisibility infinite"]),
    "brains": (BRAINS, 500, 14, 0, [
        *ROOMS, "execute as @e[type=allay] at @s run summon item ~ ~1 ~ {Item:{id:'minecraft:bread',count:4}}",
        "item replace entity @e[type=allay] weapon.mainhand with bread"]),
}
VERIFYING = "-Dmobcrowd.verify=true"
ENABLED = "-Dmobcrowd.enabled=true"
VERIFY = (BRAINS + ",piglin,oak_boat,piglin", 900, 14, 24, [
    *ROOMS, "execute as @e[type=frog] at @s run summon item ~ ~2 ~ {Item:{id:'minecraft:gold_ingot'}}"])


def prepare(base: Path, cache: Path, minimal: bool) -> None:
    pack = mr.load_modpack()
    mc, fab = pack["minecraft"], pack["fabric"]
    (base / "mods").mkdir(parents=True)
    for mod in pack["mods"]:
        if mod["slug"] == "async" or minimal and mod["slug"] != "fabric-api":
            continue
        (base / "mods" / mod["filename"]).write_bytes(
            fetch_verified(mod["url"], "sha512", mod["sha512"], cache, mod["filename"]))
    build_dashboard.build(pack, cache, base / "mods" / "mobcrowd.jar", "crowd")
    build_dashboard.build(pack, cache, base / "mods" / "crowdtest.jar", "crowd/test")
    # the plain Fabric launcher: the pack's own server.jar would put Async back
    url = mr.fabric_launcher_url(mc["version"], fab["loader"], fab["installer"])
    (base / "server.jar").write_bytes(fetch_verified(url, "sha256", fab["launcher_sha256"], cache, "fabric-launcher.jar"))
    vanilla = base / ".fabric" / "server" / f"{mc['version']}-server.jar"
    vanilla.parent.mkdir(parents=True)
    shutil.copy2(cache / f"minecraft-server-{mc['version']}.jar", vanilla)
    shutil.copytree(mr.ROOT / "server" / "config", base / "config")
    shutil.copy2(mr.ROOT / "server" / "server.properties", base)
    (base / "eula.txt").write_text("eula=true\n")  # accepted in the temp copy only
    for key, value in {"pause-when-empty-seconds": "-1", "level-type": "minecraft\\\\:flat", "level-seed": "42",
                       "max-tick-time": "-1"}.items():
        st.set_property(base / "server.properties", key, value)


def run(base: Path, work: Path, java: str, scenario: tuple, prop: str, rounds: int) -> tuple[list[str], str]:
    mobs, count, size, cramming, commands, *where = scenario
    shutil.copytree(base, work)
    st.set_property(work / "server.properties", "server-port", str(st.free_port()))
    # hashCode=2: identity hashes are otherwise random too
    srv = st.Server([java, "-Xms1500M", "-Xmx1500M", "-XX:+UnlockExperimentalVMOptions", "-XX:hashCode=2", prop,
                     "-jar", "server.jar", "--nogui"], work, work / "console.log")

    def need(cmd: str, expect: str) -> str:
        m = srv.command(cmd, expect, 300)
        if not m:
            raise SystemExit(f"no answer to '{cmd}', see {work / 'console.log'}")
        return m.group(0)

    if not srv.wait_for(r"Done \(", 300):
        raise SystemExit(f"server did not start, see {work / 'console.log'}")
    for cmd in ("gamerule spawn_mobs false", "gamerule advance_time false", "gamerule advance_weather false",
                f"gamerule max_entity_cramming {cramming}", "time set noon"):
        srv.send(cmd)
    need("forceload add -32 -32 47 47", r"(?i)force.?load")
    need("tick freeze", r"(?i)frozen")
    need("kill @e[type=!player]", r"(?i)killed|no entity")
    need("kill @e[type=!player]", r"(?i)killed|no entity")  # what those dropped would count as touching
    need(f"fill -1 -60 -1 {size} -55 {size} minecraft:glass hollow", r"(?i)filled")
    need(f"crowdtest {where[0] if where else 'spawn'} {count} {size} {mobs}", r"crowdtest spawned")
    for cmd in commands:
        if not cmd.startswith("later: "):
            srv.send(cmd)
    if commands:
        time.sleep(2)  # the light of changed blocks is calculated on another thread, and mobs look at it
    hashes = []
    for i in range(rounds):
        if i == 1:
            for cmd in commands:
                if cmd.startswith("later: "):
                    srv.send(cmd.removeprefix("later: "))
        need("tick sprint 60", r"Sprint completed")
        hashes.append(need("crowdtest hash", r"crowdtest hash .*").removeprefix("crowdtest hash "))
    if prop in (VERIFYING, ENABLED):  # verifying switches some shortcuts off, so both
        need("crowdtest race", r"crowdtest race: .*")
    srv.send("stop")
    srv.proc.wait(timeout=180)
    return hashes, "\n".join(srv.lines)


def run_async(base: Path, work: Path, java: str, cache: Path) -> list[str]:
    """With Async, what a player gets to see is worked out on several threads. Compares it with what is there.
    Also counts the ticks in which a mob came before the player."""
    shutil.copytree(base, work)
    mod = next(m for m in mr.load_modpack()["mods"] if m["slug"] == "async")
    (work / "mods" / mod["filename"]).write_bytes(fetch_verified(mod["url"], "sha512", mod["sha512"], cache, mod["filename"]))
    st.set_property(work / "server.properties", "server-port", str(st.free_port()))
    srv = st.Server([java, "-Xms1500M", "-Xmx1500M", "-jar", "server.jar", "--nogui"], work, work / "console.log")
    if not srv.wait_for(r"Done \(", 300):
        raise SystemExit(f"server did not start, see {work / 'console.log'}")

    def need(cmd: str, expect: str) -> str:
        m = srv.command(cmd, expect, 300)
        if not m:
            raise SystemExit(f"no answer to '{cmd}', see {work / 'console.log'}")
        return m.group(0)

    def watched(label: str) -> str:
        need("tick freeze", r"(?i)frozen")
        time.sleep(5)  # 60 ticks and some more: the server also tells players what is there while time stands still
        return f"{label}: " + need("crowdtest watched", r"crowdtest watch: .*")

    srv.send("gamerule spawn_mobs false")
    srv.send("gamerule mob_griefing false")  # a mob that takes a part of a stack doesn't tell the players, also in vanilla
    need("forceload add -32 -32 47 47", r"(?i)force.?load")
    need("fill -1 -60 -1 14 -55 14 minecraft:glass hollow", r"(?i)filled")
    need("execute positioned 7 -50 7 run crowdtest watch", r"crowdtest watch started")
    need("crowdtest spawn 1200 14 zombified_piglin,item_frame,cow,chicken,piglin,zombie", r"crowdtest spawned")
    srv.send("item replace entity @e[type=zombie,limit=100] weapon.mainhand with golden_sword")
    # loot for 300 ticks: items appear, move, merge and get picked up
    srv.send("setblock 7 -59 7 water")
    lines = []
    for i in range(3):
        need("tick unfreeze", r"(?i)normally|running|unfro")
        for _ in range(5):
            srv.send("execute as @e[type=cow,limit=40,sort=random] at @s run loot spawn ~ ~1 ~ loot minecraft:chests/simple_dungeon")
            srv.send("kill @e[type=chicken,limit=20]")
            time.sleep(1)
        lines.append(watched(f"near {i + 1}"))
    # out of sight and back, with entities older and younger than the 200 ticks after which VMP sorts them by chunk
    need("execute positioned 400 -50 400 run crowdtest watch", r"crowdtest watch started")
    lines.append(watched("away"))
    need("execute positioned 7 -50 7 run crowdtest watch", r"crowdtest watch started")
    lines.append(watched("back"))
    srv.send("stop")
    srv.proc.wait(timeout=180)
    lines += [line for line in srv.lines if "Error during" in line or "Mixin apply" in line][:5]
    return lines


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--java", default=os.environ.get("JAVA_BIN", "java"))
    ap.add_argument("--cache", type=Path, default=mr.ROOT / ".cache")
    ap.add_argument("--rounds", type=int, default=3)
    ap.add_argument("--jobs", type=int, default=3, help="servers at the same time")
    ap.add_argument("--minimal", action="store_true", help="only Fabric API and mobcrowd, no other mods")
    ap.add_argument("--part", default="1/1", metavar="N/M", help="only every Mth scenario, starting with the Nth")
    ap.add_argument("--async", dest="with_async", action="store_true", help="only check with Async what a player gets to see")
    args = ap.parse_args()
    part, parts = map(int, args.part.split("/"))
    if not 1 <= part <= parts:
        ap.error("--part must look like 1/2")
    # The names come from SCENARIOS, so a new scenario always lands in one of the parts
    names = [*SCENARIOS, "verify"][part - 1::parts]
    if not names:
        ap.error(f"--part {args.part} has no scenario")

    tmp = Path(tempfile.mkdtemp(prefix="mc-crowd-"))
    prepare(tmp / "base", args.cache, args.minimal)
    if args.with_async:
        lines = run_async(tmp / "base", tmp / "async", args.java, args.cache)
        print("\n".join(lines))
        good = r"\w+( \d)?: crowdtest watch: (\d+) entities, \d+ packets, 0 missing, 0 misplaced, 0 miscounted, 0 gone, 0 added twice, " \
               r"\d{3,} player ticks, 0 after a mob"
        found = [re.fullmatch(good, line) for line in lines]
        if not all(found) or any((int(m.group(2)) == 0) != line.startswith("away") for m, line in zip(found, lines)):
            print(f"FAIL: the player saw something else. Server folder kept at {tmp}")
            return 1
        shutil.rmtree(tmp, ignore_errors=True)
        return 0
    off, on = "-Dmobcrowd.enabled=false", ENABLED
    failed = False
    results = []
    # Server.send prints every command; with three servers at once that is only noise
    with ThreadPoolExecutor(args.jobs) as pool, contextlib.redirect_stdout(io.StringIO()):
        def start(name, scenario, prop):
            return pool.submit(run, tmp / "base", tmp / name, args.java, scenario, prop, args.rounds)

        jobs = {name: [start(f"{name}-{i}", scenario, prop) for i, prop in enumerate((off, off, on))]
                for name, scenario in SCENARIOS.items() if name in names}
        checked = start("verify", VERIFY, VERIFYING) if "verify" in names else None
        for name, futures in jobs.items():
            without, again, with_mod = (f.result()[0] for f in futures)
            if without != again:
                result = "FAIL: not repeatable even without mobcrowd"
            elif without != with_mod:
                result = "FAIL: mobcrowd changes the result"
            else:
                result = "same"
            failed |= result != "same"
            results.append(f"{name}: {result}")
            for label, hashes in (("without", without), ("without", again), ("with", with_mod)):
                results.append(f"  {label:8}" + " | ".join(hashes))
        if checked:
            m = re.search(r"mobcrowd verify: (\d+) indexed queries, \d+ neighbours, (\d+) free and (\d+) blocked lines of sight, "
                          r"(\d+) mismatches", checked.result()[1])
            results.append(m.group(0) if m else "FAIL: no verify line")
            failed |= not m or "0" in m.groups()[:3] or m.group(4) != "0"
        for run_with_race in [futures[2] for futures in jobs.values()] + ([checked] if checked else []):
            m = re.search(r"crowdtest race: (\d+) searches during (\d+) moves, (\d+) wrong", run_with_race.result()[1])
            results.append(m.group(0) if m else "FAIL: no race line")
            failed |= not m or int(m.group(1)) == 0 or int(m.group(3)) != 0
    print("\n".join(results))
    if failed:
        print(f"server folders kept at {tmp}")
        return 1
    shutil.rmtree(tmp, ignore_errors=True)
    return 0


if __name__ == "__main__":
    sys.exit(main())
