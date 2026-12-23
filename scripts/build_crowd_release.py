#!/usr/bin/env python3
"""Build mobcrowd as a single jar for its own download on GitHub, and check that it is fit to be published.

    python scripts/build_crowd_release.py

Output in dist/:
    mobcrowd-<version>+mc<minecraft>.jar          the mod, with the LICENSE file inside
    mobcrowd-<version>+mc<minecraft>.jar.sha512   its hash in the format of sha512sum

Nothing is uploaded. The script stops if something is missing that a server owner needs, such
as a licence or a dependency in fabric.mod.json. --draft prints these points and builds the jar anyway.
"""

from __future__ import annotations

import argparse
import json
import re
import sys
import tempfile
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import build_dashboard  # noqa: E402
import modrinth as mr  # noqa: E402

LICENSE = mr.ROOT / "crowd" / "LICENSE"
# Package of a Fabric API module -> its mod id. Loader only names a missing dependency if it is declared.
FABRIC_MODULES = {
    "net/fabricmc/fabric/api/event/lifecycle/": "fabric-lifecycle-events-v1",
    "net/fabricmc/fabric/api/command/": "fabric-command-api-v2",
    "net/fabricmc/fabric/api/networking/": "fabric-networking-api-v1",
    "net/fabricmc/fabric/api/entity/event/": "fabric-entity-events-v1",
}


def find_problems(entries: dict[str, bytes]) -> list[str]:
    meta = json.loads(entries["fabric.mod.json"])
    depends = meta.get("depends", {})
    problems = []
    classes = b"".join(data for name, data in entries.items() if name.endswith(".class"))
    for package, module in FABRIC_MODULES.items():
        if package.encode() in classes and module not in depends and "fabric-api" not in depends:
            problems.append(f"the code uses {module}, but fabric.mod.json doesn't depend on it")
    if not LICENSE.exists():
        problems.append("crowd/ has no LICENSE file")
    if "license" not in meta:
        problems.append('fabric.mod.json has no "license"')
    if "issues" not in meta.get("contact", {}):
        problems.append('fabric.mod.json has no "contact.issues" link')
    if meta.get("icon") and meta["icon"] not in entries:
        problems.append(f"the icon {meta['icon']} isn't in the jar")
    if not re.fullmatch(r"\d+\.\d+\.\d+", meta["version"]):
        problems.append(f"the version {meta['version']} isn't of the form 1.2.3")
    if meta.get("environment") != "server":
        problems.append("the mod isn't marked as server-side")
    return problems


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--draft", action="store_true", help="build the jar even if something is missing")
    ap.add_argument("--cache", type=Path, default=mr.ROOT / ".cache")
    ap.add_argument("--out", type=Path, default=mr.ROOT / "dist")
    args = ap.parse_args()

    pack = mr.load_modpack()
    name = f"mobcrowd-{pack['crowd']['version']}+mc{pack['minecraft']['version']}.jar"
    with tempfile.TemporaryDirectory() as tmp:
        built = build_dashboard.build(pack, args.cache, Path(tmp) / name, "crowd")
        with zipfile.ZipFile(built) as zf:
            entries = {n: zf.read(n) for n in zf.namelist()}
    if LICENSE.exists():
        entries["LICENSE_mobcrowd"] = LICENSE.read_bytes()

    problems = find_problems(entries)
    for problem in problems:
        print(f"MISSING: {problem}")
    if problems and not args.draft:
        return 1

    args.out.mkdir(parents=True, exist_ok=True)
    jar = args.out / name
    with zipfile.ZipFile(jar, "w", compression=zipfile.ZIP_DEFLATED) as zf:
        for entry in sorted(entries):
            info = zipfile.ZipInfo(entry, date_time=build_dashboard.ZIP_EPOCH)
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            info.create_system = 3
            zf.writestr(info, entries[entry])
    digest = mr.sha512(jar.read_bytes())
    (args.out / f"{name}.sha512").write_text(f"{digest}  {name}\n")
    print(f"built {jar}\nsha512 {digest}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
