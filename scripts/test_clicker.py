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

CARPET = "https://cdn.modrinth.com/data/TQTTVgYE/versions/yt9oDFOj/fabric-carpet-26.3%2Bv260915.jar"
CARPET_SHA512 = "7a479ba69eb5049cb94365d5044bd58c9f970c50b3484861fe3675f1917f7c99c1b1f50a5e01bdd9ded940d76a995539009a3656e05be2f513f20ec14de991a7"
# When the sensor turns active: how much of its 10 ticks of red the golem still has. That compares the hit with
# the ticks of the mobs, which is what redstone beside a killing floor has to fit.
SCRIPT = [
    "global_heard = {}; global_was = false",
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


def clicks(case: Case):
    case.ask("player tester spawn at 0.5 -60 0.5 facing 0 90 in minecraft:overworld in survival", "tester joined the game")
    case.ask("effect give tester resistance infinite 4 true", "Applied effect")
    case.ask("summon iron_golem 0.5 -61.5 0.5 {NoAI:1b,NoGravity:1b,Invulnerable:0b}", "Summoned")
    time.sleep(4)
    before = health(case)
    case.ask("clicker tester 20", "tester clicks every 20 ticks")
    time.sleep(8.5)
    case.ask("clicker tester stop", "tester stopped clicking")
    lost = before - health(case)
    if not 6 <= lost <= 9:
        raise Failed(f"{lost} hits in 8.5 seconds, one per second expected")
    after = health(case)
    time.sleep(3)
    if health(case) != after:
        raise Failed("still hits after stop")

    case.ask("setblock 3 -60 0 sculk_sensor", "Changed the block")
    for line in SCRIPT:
        case.srv.send("script run " + line)
    ours = heard(case, "clicker tester 60", "clicker tester stop")
    carpet = heard(case, "player tester attack interval 60", "player tester stop")
    print(f"HurtTime when the sensor hears the hit: /clicker {ours}, Carpet's attack {carpet}")

    case.ask("clicker tester 20", "tester clicks every 20 ticks")
    case.ask("player tester kill", "tester left the game")
    case.ask("player tester spawn at 0.5 -60 0.5 facing 0 90 in minecraft:overworld in survival", "tester joined the game")
    case.ask("clicker tester stop", "wasn't clicking")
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
                       ("spawn-monsters", "false"),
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
