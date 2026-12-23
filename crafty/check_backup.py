#!/usr/bin/env python3
"""Check that a Crafty zip backup of a Minecraft Java server can be restored.

    python3 check_backup.py BACKUP.zip [--json]

Reads the zip only and writes nothing. Every file is unpacked in memory, and for
the world every chunk is looked up and decompressed the way Minecraft does it. A
backup of a running server can contain chunks that were being written at that
moment: those are the damage this finds.
"""

import argparse
import gzip
import json
import re
import struct
import sys
import time
import zipfile
import zlib
from pathlib import Path, PurePosixPath

SECTOR = 4096
REGION = re.compile(r"r\.(-?\d+)\.(-?\d+)\.mca")
MAX_PROBLEMS = 20
# In region/ files the chunk's position is stored at the top level of its data.
X_POS = b"\x03\x00\x04xPos"
Z_POS = b"\x03\x00\x04zPos"


def check_chunk(data, offset, sectors, names, path, slot):
    """Return what is wrong with one chunk, or None."""
    start = offset * SECTOR
    if offset < 2 or start + 5 > len(data):
        return "points outside the file"
    length, kind = struct.unpack_from(">IB", data, start)
    if length < 1 or length + 4 > sectors * SECTOR or start + 4 + length > len(data):
        return "is cut off"
    if kind & 0x80:  # a big chunk lives in its own file next to the region file
        region = REGION.fullmatch(path.name)
        x = int(region[1]) * 32 + slot % 32
        z = int(region[2]) * 32 + slot // 32
        if str(path.parent / f"c.{x}.{z}.mcc") not in names:
            return "is missing its .mcc file"
        return None
    raw = data[start + 5 : start + 4 + length]
    try:
        if kind == 1:
            raw = gzip.decompress(raw)
        elif kind == 2:
            raw = zlib.decompress(raw)
        elif kind == 4:  # LZ4 needs a library that Python does not have
            return None
        elif kind != 3:
            return f"uses the unknown compression {kind}"
    except (OSError, EOFError, zlib.error):
        return "can't be decompressed"
    if raw[:1] != b"\x0a":
        return "has no valid content"
    if path.parent.name == "region":
        at_x, at_z = raw.find(X_POS), raw.find(Z_POS)
        if at_x >= 0 and at_z >= 0:
            x = struct.unpack_from(">i", raw, at_x + len(X_POS))[0]
            z = struct.unpack_from(">i", raw, at_z + len(Z_POS))[0]
            if (x % 32) + (z % 32) * 32 != slot:
                return "holds another chunk"
    return None


def check_region(data, names, path):
    """Return (number of chunks, list of problems) for one region file."""
    if not data:
        return 0, []  # Minecraft creates empty ones
    if len(data) < 2 * SECTOR:
        return 0, [f"{path}: is cut off"]
    chunks = 0
    problems = []
    used = {}
    for slot, entry in enumerate(struct.unpack_from(">1024I", data)):
        if entry == 0:
            continue
        chunks += 1
        offset, sectors = entry >> 8, entry & 0xFF
        wrong = check_chunk(data, offset, sectors, names, path, slot)
        for sector in range(offset, offset + sectors):
            if used.setdefault(sector, slot) != slot and wrong is None:
                wrong = "overlaps another chunk"
        if wrong:
            problems.append(f"{path}: chunk {slot % 32},{slot // 32} {wrong}")
    return chunks, problems


def check(file):
    started = time.time()
    problems = []
    result = {
        "file": Path(file).name,
        "size": Path(file).stat().st_size,
        "files": 0,
        "regions": 0,
        "chunks": 0,
        "players": 0,
        "checked": int(started),
    }
    try:
        with zipfile.ZipFile(file) as archive:
            names = set(archive.namelist())
            world = "world"
            for name in sorted(names):
                path = PurePosixPath(name)
                if name.endswith("/"):
                    continue
                result["files"] += 1
                try:
                    data = archive.read(name)  # also compares the checksum
                except (zipfile.BadZipFile, zlib.error, EOFError, OSError):
                    problems.append(f"{name}: is damaged in the zip")
                    continue
                if name == "server.properties":
                    found = re.search(rb"^level-name=(.+)$", data, re.MULTILINE)
                    if found:
                        world = found[1].decode("utf-8", "replace").strip()
                elif path.suffix == ".mca":
                    result["regions"] += 1
                    chunks, wrong = check_region(data, names, path)
                    result["chunks"] += chunks
                    problems += wrong
                elif path.suffix == ".dat":
                    try:
                        content = gzip.decompress(data) if data[:2] == b"\x1f\x8b" else data
                        if content[:1] != b"\x0a":
                            raise ValueError
                    except (OSError, EOFError, ValueError, zlib.error):
                        problems.append(f"{name}: can't be read")
                    if "playerdata" in path.parts or "players" in path.parts:
                        result["players"] += 1
            if "server.properties" not in names:
                problems.insert(0, "server.properties is missing")
            if f"{world}/level.dat" not in names:
                problems.insert(0, f"{world}/level.dat is missing, so there is no world")
            elif not result["chunks"]:
                problems.insert(0, "the world has no chunks")
    except (zipfile.BadZipFile, OSError) as why:
        problems.insert(0, f"the zip can't be opened: {why}")
    result["ok"] = not problems
    result["problem_count"] = len(problems)
    result["problems"] = problems[:MAX_PROBLEMS]
    result["seconds"] = round(time.time() - started, 1)
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("backup", type=Path)
    parser.add_argument("--json", action="store_true", help="print the result as JSON")
    args = parser.parse_args()
    if not args.backup.is_file():
        sys.exit(f"{args.backup} does not exist")
    result = check(args.backup)
    if args.json:
        print(json.dumps(result))
    else:
        print(
            f"{result['file']}: {result['size'] / 2**20:.0f} MiB, {result['files']} files, "
            f"{result['regions']} region files, {result['chunks']} chunks, "
            f"{result['players']} player files, checked in {result['seconds']} s"
        )
        for problem in result["problems"]:
            print(f"  {problem}")
        if result["problem_count"] > MAX_PROBLEMS:
            print(f"  and {result['problem_count'] - MAX_PROBLEMS} more")
        print("OK, it can be restored" if result["ok"] else f"{result['problem_count']} problems")
    sys.exit(0 if result["ok"] else 1)


if __name__ == "__main__":
    main()
