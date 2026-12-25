#!/usr/bin/env python3
"""Check /clicker on a local server, with Carpet added to the pack.

    python scripts/test_clicker.py dist/minecraft-server-*.zip      (needs JDK 25)

It clicks in its rhythm and stops, refuses real players, and a sculk sensor hears its hits one tick earlier than
those of Carpet's own attack.
"""

from __future__ import annotations

import argparse
import os
import re
import shutil
import sys
import tempfile
import time
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import modrinth as mr  # noqa: E402
import smoke_test as st  # noqa: E402
from build import fetch_verified  # noqa: E402
from test_loadtests import Case, Failed  # noqa: E402

# The fake player is called zz_clicktest_zz because Carpet takes the skin and spelling of an existing account.
CARPET = "https://cdn.modrinth.com/data/TQTTVgYE/versions/yt9oDFOj/fabric-carpet-26.3%2Bv260915.jar"
CARPET_SHA512 = "7a479ba69eb5049cb94365d5044bd58c9f970c50b3484861fe3675f1917f7c99c1b1f50a5e01bdd9ded940d76a995539009a3656e05be2f513f20ec14de991a7"
# When the sensor turns active: how much of its 10 ticks of red the golem still has. That compares the hit with
# the ticks of the mobs, which is what redstone beside a killing floor has to fit.
SCRIPT = [
    "global_heard = {}; global_was = false; global_hits = []",
    "on_hit(p, e) -> (global_hits += tick_time(); null)",
    "handle_event('player_attacks_entity', 'on_hit')",
    "watch() -> (on = block_state(3, -60, 0, 'sculk_sensor_phase') == 'active'; "
    "if(on && !global_was, k = entity_selector('@e[type=iron_golem]'):0 ~ 'nbt':'HurtTime'; "
    "global_heard:k = (global_heard:k || 0) + 1); global_was = on; schedule(1, 'watch'))",
    "watch()",
]


def health(case: Case) -> float:
    return float(case.ask("data get entity @e[type=iron_golem,limit=1] Health", r"entity data: ([\d.]+)f").group(1))


def heard(case: Case, start: str, stop: str) -> int:
    """Lets the player hit for some seconds and returns the golem's HurtTime when the sensor hears it, always the same."""
    case.ask("script run global_heard = {}; 'cleared'", "cleared")
    case.srv.send(start)
    time.sleep(13)
    case.srv.send(stop)
    found = case.ask("script run 'delays ' + global_heard", r"delays \{(.*?)\}").group(1)
    delays = re.findall(r"(-?\d+): (\d+)", found)
    if len(delays) != 1 or int(delays[0][1]) < 3:
        raise Failed(f"{start}: HurtTime of the golem when the sensor heard it: {{{found}}}")
    return int(delays[0][0])


def rhythm(case: Case, where: str):
    """Compares ticks, because a server that has fallen behind runs more than 20 of them in a second."""
    case.ask("script run global_hits = []; 'cleared'", "cleared")
    case.ask("clicker zz_clicktest_zz 20", "zz_clicktest_zz clicks every 20 ticks")
    time.sleep(8.5)
    case.ask("clicker zz_clicktest_zz stop", "zz_clicktest_zz stopped clicking")
    found = case.ask("script run 'hits ' + global_hits", r"hits \[(.*?)\]").group(1)
    ticks = [int(t) for t in found.split(", ") if t]
    if len(ticks) < 5 or {b - a for a, b in zip(ticks, ticks[1:])} != {20}:
        raise Failed(f"{where}: hits in the ticks {ticks}, one every 20 ticks expected")


def clicks(case: Case):
    case.ask("player zz_clicktest_zz spawn at 0.5 -60 0.5 facing 0 90 in minecraft:overworld in survival", "zz_clicktest_zz joined the game")
    case.ask("effect give zz_clicktest_zz resistance infinite 4 true", "Applied effect")
    case.ask("summon iron_golem 0.5 -61.5 0.5 {NoAI:1b,NoGravity:1b,Invulnerable:0b}", "Summoned")
    # They share a place, and a player pushed away by the golem makes steps that the sensor hears.
    case.ask("team add still", "Created team")
    case.ask("team modify still collisionRule never", "[Cc]ollision rule")
    case.ask("team join still @e[type=!item]", "Added .* to team")
    for line in SCRIPT:
        case.srv.send("script run " + line)
    time.sleep(4)
    before = health(case)
    rhythm(case, "golem below the player")
    after = health(case)
    if after >= before:
        raise Failed("the hits do no damage")
    time.sleep(3)
    if health(case) != after:
        raise Failed("still hits after stop")

    case.ask("setblock 3 -60 0 sculk_sensor", "Changed the block")
    ours = heard(case, "clicker zz_clicktest_zz 60", "clicker zz_clicktest_zz stop")
    carpet = heard(case, "player zz_clicktest_zz attack interval 60", "player zz_clicktest_zz stop")
    # A player crawling in the same block as an armor stand, as in the gold farm, looks from inside its box.
    case.ask("tp @e[type=iron_golem] 0.5 -60 0.5", "Teleported")
    rhythm(case, "eyes inside the golem")
    print(f"HurtTime when the sensor hears the hit: /clicker {ours}, Carpet's attack {carpet}")

    case.ask("clicker zz_clicktest_zz 20", "zz_clicktest_zz clicks every 20 ticks")
    case.ask("player zz_clicktest_zz kill", "zz_clicktest_zz left the game")
    case.ask("player zz_clicktest_zz spawn at 0.5 -60 0.5 facing 0 90 in minecraft:overworld in survival", "zz_clicktest_zz joined the game")
    case.ask("clicker zz_clicktest_zz stop", "wasn't clicking")
    if ours != carpet + 1:
        raise Failed(f"/clicker's hits should be heard one tick earlier than Carpet's: {ours} and {carpet}")


def refuses(case: Case):
    """Simulated players of /loadtest are real players for the server."""
    case.start("loadtest players 19 8")
    deadline = time.time() + 60
    while time.time() < deadline:
        if case.srv.command("clicker @r 20", r"loadtest_\d+ is a real player", 3):
            break
    else:
        raise Failed("no answer that a simulated player is a real one")
    case.srv.send("loadtest stop")
    time.sleep(3)


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("zip", type=Path)
    ap.add_argument("--java", default=os.environ.get("JAVA_BIN", "java"))
    args = ap.parse_args()

    tmp = Path(tempfile.mkdtemp(prefix="mc-click-"))
    base = tmp / "base"
    with zipfile.ZipFile(args.zip) as zf:
        zf.extractall(base)
    (base / "eula.txt").write_text("eula=true\n")  # accepted in the temp copy only
    for key, value in (("level-type", "minecraft\\\\:flat"), ("generate-structures", "false"),
                       ("generator-settings", '{"biome":"minecraft:plains","layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:dirt","height":3}]}'),
                       ("spawn-monsters", "false"), ("spawn-animals", "false"),
                       ("online-mode", "false")):
        st.set_property(base / "server.properties", key, value)
    st.prefetch_vanilla(base)

    failed = False
    for part, carpet in ((refuses, False), (clicks, True)):
        if carpet:
            cache = mr.ROOT / ".cache"
            fetch_verified(CARPET, "sha512", CARPET_SHA512, cache, "carpet-26.3.jar")
            shutil.copyfile(cache / "carpet-26.3.jar", base / "mods" / "carpet.jar")
        case = None
        try:
            case = Case(base, part.__name__, args.java)
            part(case)
            case.stop()
            problems = st.analyse(case.dir, case.lines)
        except Failed as e:
            problems = [str(e)]
        finally:
            if case and case.srv.proc.poll() is None:
                case.kill()
        print(f"{part.__name__}: {'FAIL' if problems else 'ok'}", *problems, sep="\n  ", flush=True)
        failed |= bool(problems)
    if failed:
        print(f"server folders kept at {tmp}")
        return 1
    shutil.rmtree(tmp, ignore_errors=True)
    return 0


if __name__ == "__main__":
    sys.exit(main())
