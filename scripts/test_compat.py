#!/usr/bin/env python3
"""Run mobcrowd together with other mods from Modrinth, on a plain Fabric server.

    python scripts/test_compat.py lithium vmp-fabric lithium+c2me-fabric

Each argument is a Modrinth slug, or several joined with "+" that run together. The newest build for the
pinned Minecraft version is used. Every combination starts three servers with the same 700 mobs: mobcrowd
off, on, and with verify. "same" means that off and on gave identical hashes (see test_crowd.py). That can't be
expected with mods that tick mobs on several threads, such as Async.
"""

from __future__ import annotations

import argparse
import contextlib
import hashlib
import io
import json
import os
import re
import shutil
import sys
import tempfile
import urllib.parse
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import modrinth as mr  # noqa: E402
import smoke_test as st  # noqa: E402
import test_crowd  # noqa: E402

FABRIC_API = "P7dR8mSH"
MODES = {"off": ["-Dmobcrowd.enabled=false"], "on": [], "verify": ["-Dmobcrowd.verify=true"]}
PROBLEM = re.compile(r"/(ERROR|FATAL)\]|mismatch|NoClassDef|NoSuchMethod|Incompatible mods|Caused by")
HARMLESS = re.compile(r"minecraftservices|Services|No key layers in MapLike| 0 mismatches")


def api(path: str, **query):
    return json.loads(mr.download(f"{mr.MODRINTH}/{path}?{urllib.parse.urlencode(query)}"))


def fetch(slug: str, mc: str, cache: Path, found: dict[str, Path]) -> None:
    if slug in found:
        return
    versions = api(f"project/{slug}/version", loaders='["fabric"]', game_versions=json.dumps([mc]))
    if not versions:
        raise LookupError(f"{slug} has no Fabric build for {mc}")
    file = next((f for f in versions[0]["files"] if f["primary"]), versions[0]["files"][0])
    target = cache / file["filename"]
    if not target.exists():
        data = mr.download(file["url"])
        if hashlib.sha512(data).hexdigest() != file["hashes"]["sha512"]:
            raise SystemExit(f"HASH MISMATCH for {file['filename']}")
        target.write_bytes(data)
    found[slug] = target
    for dep in versions[0]["dependencies"]:
        if dep["dependency_type"] == "required" and dep["project_id"] not in (None, FABRIC_API):
            fetch(api(f"project/{dep['project_id']}")["slug"], mc, cache, found)


def run(base: Path, work: Path, java: str, mods: dict[str, Path], flags: list[str]) -> tuple[list[str], list[str]]:
    shutil.copytree(base, work)
    for mod in mods.values():
        shutil.copy2(mod, work / "mods")
    st.set_property(work / "server.properties", "server-port", str(st.free_port()))
    srv = st.Server([java, "-Xms1500M", "-Xmx1500M", "-XX:+UnlockExperimentalVMOptions", "-XX:hashCode=2", *flags,
                     "-jar", "server.jar", "--nogui"], work, work / "console.log")
    hashes: list[str] = []
    try:
        if srv.wait_for(r"Done \(", 240):
            for cmd in ("gamerule spawn_mobs false", "gamerule advance_time false", "gamerule advance_weather false",
                        "gamerule max_entity_cramming 0", "time set noon"):
                srv.send(cmd)
            srv.command("forceload add -32 -32 47 47", r"(?i)force.?load", 120)
            srv.command("tick freeze", r"(?i)frozen", 60)
            srv.command("kill @e[type=!player]", r"(?i)killed|no entity", 60)
            srv.command("fill -1 -60 -1 11 -55 11 minecraft:glass hollow", r"(?i)filled", 60)
            srv.command("crowdtest spawn 700 11 zombified_piglin,cow,zombie,zombified_piglin", r"crowdtest spawned", 120)
            for _ in range(3):
                if not srv.command("tick sprint 60", r"Sprint completed", 200):
                    break
                found = srv.command("crowdtest hash", r"crowdtest hash (\w+)", 60)
                hashes.append(found.group(1) if found else "none")
            srv.send("stop")
            srv.proc.wait(timeout=120)
    except OSError:  # the server crashed and closed its input
        pass
    finally:
        if srv.proc.poll() is None:
            srv.proc.kill()
    return hashes, list(srv.lines)


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("combinations", nargs="+")
    ap.add_argument("--java", default=os.environ.get("JAVA_BIN", "java"))
    ap.add_argument("--cache", type=Path, default=mr.ROOT / ".cache")
    args = ap.parse_args()

    tmp = Path(tempfile.mkdtemp(prefix="mc-compat-"))
    args.cache.mkdir(parents=True, exist_ok=True)
    test_crowd.prepare(tmp / "base", args.cache, True)
    shutil.rmtree(tmp / "base" / "config")  # the settings of the pack don't belong on a plain server
    mc = mr.load_modpack()["minecraft"]["version"]
    failed = False
    for combination in args.combinations:
        mods: dict[str, Path] = {}
        try:
            for slug in combination.split("+"):
                fetch(slug, mc, args.cache, mods)
        except LookupError as exc:
            print(f"{combination}: NOT TESTED, {exc}")
            continue
        with ThreadPoolExecutor(3) as pool, contextlib.redirect_stdout(io.StringIO()):
            jobs = {mode: pool.submit(run, tmp / "base", tmp / f"{combination}-{mode}", args.java, mods, flags)
                    for mode, flags in MODES.items()}
            results = {mode: job.result() for mode, job in jobs.items()}
        same = len(results["on"][0]) == 3 and results["off"][0] == results["on"][0]
        failed |= not same
        print(f"{combination}: {'same' if same else 'DIFFERENT OR CRASHED'}  ({', '.join(p.name for p in mods.values())})")
        for mode, (hashes, lines) in results.items():
            print(f"  {mode:6} {' '.join(hashes) or 'no result'}")
            shown = [x for x in lines if "mobcrowd verify:" in x]
            shown += [x for x in dict.fromkeys(lines) if PROBLEM.search(x) and not HARMLESS.search(x)][:5]
            for line in shown:
                print(f"         {line[:220]}")
    print(f"logs: {tmp}")
    return int(failed)


if __name__ == "__main__":
    sys.exit(main())
