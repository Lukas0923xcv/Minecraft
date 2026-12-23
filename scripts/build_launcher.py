#!/usr/bin/env python3
"""Build server.jar: the Fabric server launcher plus every file of the pack.

Crafty's Update Center can only replace the server executable. So server.jar
contains mods/, config/, server.properties and eula.txt, and launcher/'s
PackLauncher unpacks them on the first start after an update.

Called by build.py.
"""

from __future__ import annotations

import json
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import modrinth as mr  # noqa: E402
from build_dashboard import ZIP_EPOCH, javac  # noqa: E402

SRC = mr.ROOT / "launcher" / "src" / "main" / "java"
MAIN_CLASS = "io.github.lukas0923xcv.packlauncher.PackLauncher"


def mod_id(jar: Path) -> str:
    with zipfile.ZipFile(jar) as zf:
        # strict=False: some mods have raw line breaks in their description
        return json.loads(zf.read("fabric.mod.json"), strict=False)["id"]


def build(pack: dict, tag: str, stage: Path, fabric_launcher: Path, out_jar: Path) -> Path:
    entries: dict[str, bytes] = {}
    with zipfile.ZipFile(fabric_launcher) as zf:
        for name in zf.namelist():
            if not name.endswith("/"):
                entries[name] = zf.read(name)

    manifest = entries["META-INF/MANIFEST.MF"].decode()
    fabric_main = "Main-Class: net.fabricmc.installer.ServerLauncher"
    if fabric_main not in manifest:
        raise SystemExit("the Fabric launcher has a new main class: update launcher/ and build_launcher.py")
    entries["META-INF/MANIFEST.MF"] = manifest.replace(fabric_main, f"Main-Class: {MAIN_CLASS}").encode()

    with tempfile.TemporaryDirectory(prefix="packlauncher-build-") as tmp:
        subprocess.run([javac(), "--release", str(pack["minecraft"]["java"]), "-proc:none", "-encoding", "UTF-8",
                        "-cp", str(fabric_launcher), "-d", tmp] + sorted(str(p) for p in SRC.rglob("*.java")), check=True)
        for p in Path(tmp).rglob("*.class"):
            entries[p.relative_to(tmp).as_posix()] = p.read_bytes()

    index = [f"# {tag}"]
    for p in sorted(x for x in stage.rglob("*") if x.is_file()):
        rel = p.relative_to(stage).as_posix()
        data = p.read_bytes()
        index.append(f"{mr.sha256(data)}\t{mod_id(p) if rel.startswith('mods/') else '-'}\t{rel}")
        entries[f"pack/files/{rel}"] = data
    entries["pack/index.txt"] = ("\n".join(index) + "\n").encode()

    # The manifest has to be the first entry for some jar readers
    names = sorted(entries, key=lambda n: (n != "META-INF/MANIFEST.MF", n))
    with zipfile.ZipFile(out_jar, "w", compression=zipfile.ZIP_DEFLATED) as zf:
        for name in names:
            info = zipfile.ZipInfo(name, date_time=ZIP_EPOCH)
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            info.create_system = 3
            zf.writestr(info, entries[name])
    return out_jar
