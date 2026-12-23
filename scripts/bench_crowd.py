#!/usr/bin/env python3
"""Time a crowd on this machine in several set-ups of the pack (work in progress, not used by CI).

    python scripts/bench_crowd.py [--count 4000] [--ticks 200] [--profile] [async plain nopush exact]

async   the pack with Async and mobcrowd
plain   without the Async jar, with mobcrowd: every mob ticks on the server thread
nopush  like plain, but a team rule switches pushing off: what is left cannot be sped up by faster pushes
exact   like plain, with the exactmobs prototype (exact/)

Unlike test_crowd.py this leaves out -XX:hashCode=2, which gives every object the same identity hash
and so slows down hash maps that vanilla uses in every mob tick. Run one set-up at a time.
"""

from __future__ import annotations

import argparse
import os
import re
import shutil
import subprocess
import sys
import tempfile
from collections import Counter
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import build_dashboard  # noqa: E402
import modrinth as mr  # noqa: E402
import smoke_test as st  # noqa: E402
import test_crowd as tc  # noqa: E402

NO_PUSH = ("team add b", "team modify b collisionRule never", "team join b @e[type=!player]")


def bench(tmp: Path, setup: str, args: argparse.Namespace) -> None:
    work = tmp / setup
    tc.prepare(work, args.cache, False)
    if setup == "async":
        mod = next(m for m in mr.load_modpack()["mods"] if m["slug"] == "async")
        shutil.copy2(args.cache / mod["filename"], work / "mods")
    if setup.startswith("exact"):
        build_dashboard.build(mr.load_modpack(), args.cache, work / "mods" / "exactmobs.jar", "exact")
    st.set_property(work / "server.properties", "server-port", str(st.free_port()))
    record = tmp / f"{setup}.jfr"
    flags = ["-XX:FlightRecorderOptions:stackdepth=128",
             f"-XX:StartFlightRecording:filename={record},settings=profile,dumponexit=true"] if args.profile else []
    srv = st.Server([args.java, "-Xms4G", "-Xmx4G", *flags, *args.jvm, "-jar", "server.jar", "--nogui"], work, tmp / f"{setup}.log")

    def need(cmd: str, expect: str) -> str:
        m = srv.command(cmd, expect, 600)
        if not m:
            raise SystemExit(f"no answer to '{cmd}', see {tmp / setup}.log")
        return m.group(0)

    if not srv.wait_for(r"Done \(", 300):
        raise SystemExit(f"server did not start, see {tmp / setup}.log")
    for cmd in ("gamerule spawn_mobs false", "gamerule advance_time false", "gamerule advance_weather false",
                "gamerule max_entity_cramming 0", "time set noon"):
        srv.send(cmd)
    need("forceload add -64 -64 79 79", r"(?i)force.?load")
    need("tick freeze", r"(?i)frozen")
    need("kill @e[type=!player]", r"(?i)killed|no entity")
    need("fill -1 -60 -1 11 -55 11 minecraft:glass hollow", r"(?i)filled")
    need(f"crowdtest corners {args.count} 11 zombified_piglin", r"crowdtest spawned")
    for cmd in NO_PUSH if setup == "nopush" else ():
        srv.send(cmd)
    need(f"tick sprint {args.warmup}", r"Sprint completed")
    print("RESULT", setup, need(f"tick sprint {args.ticks}", r"Sprint completed.*"), flush=True)
    srv.send("stop")
    srv.proc.wait(timeout=180)
    for line in srv.lines:
        if "exactmobs stats" in line:
            print(line)
    if args.profile:
        report(record, args.java)


def report(record: Path, java: str) -> None:
    """Which methods the mob ticks spend their time in, with everything they call and on their own."""
    jfr = str(Path(shutil.which(java) or java).resolve().with_name("jfr"))
    text = subprocess.run([jfr, "print", "--events", "jdk.ExecutionSample", "--stack-depth", "128", str(record)],
                          capture_output=True, text=True, check=True).stdout
    total, own, samples = Counter(), Counter(), 0
    for event in text.split("jdk.ExecutionSample")[1:]:
        frames = [re.sub(r"\(.*", "", line.strip()) for line in event.splitlines() if "line:" in line]
        root = next((i for i, f in enumerate(frames) if "tickNonPassenger" in f), None)
        if root is not None:
            samples += 1
            own[frames[0]] += 1
            total.update(set(frames[:root + 1]))
    for method, count in total.most_common(110):
        print(f"{100 * count / samples:5.1f}% {100 * own[method] / samples:5.1f}% {method}")


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("setups", nargs="*", default=["async", "plain", "nopush"])
    ap.add_argument("--java", default=os.environ.get("JAVA_BIN", "java"))
    ap.add_argument("--cache", type=Path, default=mr.ROOT / ".cache")
    ap.add_argument("--count", type=int, default=4000)
    ap.add_argument("--warmup", type=int, default=100)
    ap.add_argument("--ticks", type=int, default=200)
    ap.add_argument("--jvm", action="append", default=[], help="another JVM option, for example --jvm=-Dexact.threads=2")
    ap.add_argument("--profile", action="store_true")
    args = ap.parse_args()
    tmp = Path(tempfile.mkdtemp(prefix="mc-bench-"))
    for setup in args.setups:
        bench(tmp, setup, args)
    shutil.rmtree(tmp, ignore_errors=True)
    return 0


if __name__ == "__main__":
    sys.exit(main())
