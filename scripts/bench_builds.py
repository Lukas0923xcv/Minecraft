#!/usr/bin/env python3
"""Measure ms per tick of a squeezed crowd with the pack's mods, Async included.

    python scripts/bench_builds.py --count 4500
    python scripts/bench_builds.py --count 1000 --mobs zombified_piglin,oak_boat --profile
    python scripts/bench_builds.py --jar /tmp/other-mobcrowd.jar      # compare with another build
    python scripts/bench_builds.py --race 4                           # only `crowdtest race`

Each run starts a new server with 225 force-loaded chunks. With fewer, pushed mobs reach unloaded chunks and
the worker threads wait for the main thread. Three sprints of 150 ticks are measured; the first one
includes warm-up. Runs differ by about 10 %, so compare builds by alternating them.
"""

from __future__ import annotations

import argparse
import os
import shutil
import sys
import tempfile
import time
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import build_dashboard  # noqa: E402
import modrinth as mr  # noqa: E402
import smoke_test as st  # noqa: E402
import test_crowd  # noqa: E402
from build import fetch_verified  # noqa: E402


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--java", default=os.environ.get("JAVA_BIN", "java"))
    ap.add_argument("--cache", type=Path, default=mr.ROOT / ".cache")
    ap.add_argument("--count", type=int, default=4500)
    ap.add_argument("--mobs", default="zombified_piglin")
    ap.add_argument("--spread", action="store_true", help="all over the cage instead of squeezed into the corners")
    ap.add_argument("--jar", type=Path, help="this mobcrowd jar instead of a fresh build")
    ap.add_argument("--profile", action="store_true", help="also record `dashboard profile`")
    ap.add_argument("--race", type=int, default=0, metavar="N", help="run `crowdtest race` N times instead")
    args = ap.parse_args()

    work = Path(tempfile.mkdtemp(prefix="mc-bench-"))
    server = work / "server"
    test_crowd.prepare(server, args.cache, False)
    pack = mr.load_modpack()
    for mod in pack["mods"]:
        if mod["slug"] == "async":
            (server / "mods" / mod["filename"]).write_bytes(
                fetch_verified(mod["url"], "sha512", mod["sha512"], args.cache, mod["filename"]))
    build_dashboard.build(pack, args.cache, server / "mods" / "perfdash.jar")
    if args.jar:
        shutil.copy(args.jar, server / "mods" / "mobcrowd.jar")
    st.set_property(server / "server.properties", "server-port", str(st.free_port()))

    srv = st.Server([args.java] + st.jvm_flags("3G") + ["-jar", "server.jar", "--nogui"], server, work / "console.log")
    if not srv.wait_for(r"Done \(", 240):
        raise SystemExit(f"server did not start, see {work / 'console.log'}")
    if args.race:
        for _ in range(args.race):
            print("RESULT", srv.command("crowdtest race", r"crowdtest race: .*", 60).group(0), flush=True)
    else:
        for cmd in ("gamerule spawn_mobs false", "gamerule max_entity_cramming 0", "time set noon"):
            srv.send(cmd)
        srv.command("forceload add -112 -112 127 127", r"(?i)force.?load", 30)
        srv.command("fill -1 -60 -1 11 -55 11 minecraft:glass hollow", r"(?i)filled", 30)
        srv.command(f"crowdtest {'spawn' if args.spread else 'corners'} {args.count} 11 {args.mobs}", "crowdtest spawned", 60)
        times = [srv.command("tick sprint 150", r"Sprint completed.*?([\d.]+) ms", 300).group(1) for _ in range(3)]
        print("RESULT", args.count, args.mobs, "ms per tick:", " ".join(times), flush=True)
        if args.profile:
            srv.send("dashboard profile 10")
            srv.send("tick sprint 400")
            srv.wait_for(r"Profile written", 90)
            time.sleep(1)
            print("profile:", server / "config" / "perfdash-profile.txt")
    srv.send("stop")
    srv.proc.wait(120)
    if not args.profile:
        shutil.rmtree(work, ignore_errors=True)
    return 0


if __name__ == "__main__":
    sys.exit(main())
