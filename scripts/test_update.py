#!/usr/bin/env python3
"""Check that swapping server.jar updates an existing server folder and keeps the user's files.

    python scripts/test_update.py dist/server.jar

Crafty's Update button only replaces server.jar, so this does the same. The EULA stays
unaccepted: the server then loads the pack, asks for the EULA and exits, which is enough here.
"""

from __future__ import annotations

import argparse
import os
import shutil
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import modrinth as mr  # noqa: E402
from smoke_test import prefetch_vanilla  # noqa: E402

FILES = "pack/files/"


def start(java: str, server: Path) -> str:
    run = subprocess.run([java, "-Xmx1G", "-jar", "server.jar", "nogui"], cwd=server, text=True,
                         stdout=subprocess.PIPE, stderr=subprocess.STDOUT, timeout=300)
    print("".join(f"  {line}\n" for line in run.stdout.splitlines() if line.startswith("[pack]")), flush=True)
    return run.stdout


def next_release(jar: Path, out: Path, dropped_mod: str, new_defaults: dict[str, bytes]) -> None:
    """The same server.jar as a later release: other tag, one mod less, changed config defaults."""
    with zipfile.ZipFile(jar) as src, zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as dst:
        index = []
        for line in src.read("pack/index.txt").decode().splitlines()[1:]:
            sha, mod, path = line.split("\t")
            if path != dropped_mod:
                index.append(f"{mr.sha256(new_defaults[path]) if path in new_defaults else sha}\t{mod}\t{path}")
        for name in src.namelist():
            path = name.removeprefix(FILES)
            if name == "pack/index.txt":
                dst.writestr(name, "\n".join(["# next", *index]) + "\n")
            elif path != dropped_mod:
                dst.writestr(name, new_defaults.get(path, src.read(name)))


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("jar", type=Path)
    ap.add_argument("--java", default=os.environ.get("JAVA_BIN", "java"))
    ap.add_argument("--prefetch-vanilla", action="store_true",
                    help="download+sha1-check the vanilla jar instead of letting the launcher do it")
    args = ap.parse_args()

    with zipfile.ZipFile(args.jar) as zf:
        pack = {n.removeprefix(FILES): zf.read(n) for n in zf.namelist() if n.startswith(FILES)}
    mods = {p for p in pack if p.startswith("mods/")}
    lithium = next(p for p in mods if "lithium" in p)
    spark = next(p for p in mods if "spark" in p)
    failures = []

    def check(what: str, ok: bool) -> None:
        print(f"{'ok  ' if ok else 'FAIL'}  {what}", flush=True)
        if not ok:
            failures.append(what)

    tmp = Path(tempfile.mkdtemp(prefix="mc-update-"))
    server = tmp / "server"
    own = {
        "server.properties": b"motd=mine\nserver-port=25599\n",
        "whitelist.json": b"[]\n",
        "world/keep.txt": b"world data\n",
        "config/async.toml": pack["config/async.toml"].replace(b"maxThreads = -1", b"maxThreads = 2"),
        "mods/own-mod.jar.disabled": b"a mod the pack does not know\n",
    }
    # An install from before server.jar could update itself: no pack/ folder, one older mod build
    for path, data in {**pack, **own}.items():
        if path != lithium:
            (server / path).parent.mkdir(parents=True, exist_ok=True)
            (server / path).write_bytes(data)
    (server / "mods/lithium-old.jar").write_bytes(pack[lithium])
    (server / spark).write_bytes(b"damaged")

    if args.prefetch_vanilla:
        prefetch_vanilla(server)

    def own_files_kept() -> bool:
        # The game re-saves the first two without comments, so look for the edited values
        return b"motd=mine" in (server / "server.properties").read_bytes() \
            and b"maxThreads = 2" in (server / "config/async.toml").read_bytes() \
            and all((server / p).read_bytes() == own[p] for p in ("world/keep.txt", "mods/own-mod.jar.disabled")) \
            and (server / "whitelist.json").exists()

    def jars() -> set[str]:
        return {f"mods/{p.name}" for p in (server / "mods").glob("*.jar")}

    print("1. first update of an old install")
    shutil.copy2(args.jar, server / "server.jar")
    out = start(args.java, server)
    check("Fabric starts and gets to the EULA check", "agree to the EULA" in out)
    check("mods/ is exactly the pack", jars() == mods)
    check("damaged mod is repaired", (server / spark).read_bytes() == pack[spark])
    check("older build of a pack mod is moved away", (server / "pack/old-mods/lithium-old.jar").exists())
    check("world, settings and edited config are kept", own_files_kept())

    print("2. restart without an update")
    (server / spark).unlink()
    start(args.java, server)
    check("a mod removed by hand stays removed", jars() == mods - {spark})

    print("3. next release")
    new = {"config/async.toml": pack["config/async.toml"] + b"\n# new default\n",
           "config/scalablelux.properties": pack["config/scalablelux.properties"] + b"\n# new default\n"}
    # Undo what the mods themselves wrote on start, so the file is the shipped default again
    (server / "config/scalablelux.properties").write_bytes(pack["config/scalablelux.properties"])
    (server / "config/async.toml").write_bytes(own["config/async.toml"])
    next_release(args.jar, server / "server.jar", lithium, new)
    out = start(args.java, server)
    check("the update is reported", "-> next" in out)
    check("a mod the release dropped is gone, the others are back", jars() == mods - {lithium})
    check("unedited config gets the new default", b"# new default" in (server / "config/scalablelux.properties").read_bytes())
    check("world, settings and edited config are kept again", own_files_kept())
    check("its new default is in pack/new-config/", (server / "pack/new-config/async.toml").read_bytes() == new["config/async.toml"])

    if failures:
        print(f"\n{len(failures)} check(s) failed, server folder kept at {server}")
        return 1
    shutil.rmtree(tmp, ignore_errors=True)
    print("\nall checks passed")
    return 0


if __name__ == "__main__":
    sys.exit(main())
