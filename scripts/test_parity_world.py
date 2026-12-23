#!/usr/bin/env python3
"""Compare saved worlds: world generation, and Mojang's own server without any loader.

    python scripts/test_parity_world.py worldgen     # same seed on vanilla (twice) and on the pack: every block and biome
    python scripts/test_parity_world.py mojang       # redstone and fluid worlds on Mojang's server.jar and on the "vanilla" side

scripts/test_parity.py needs a helper mod on every side, so its "vanilla" is vanilla with Fabric Loader. The second test shows
that this makes no difference where no random numbers are involved: Mojang's server can't be given fixed ones from outside.

Exit code 0: nothing differs that is not also different between two runs of vanilla.
"""

from __future__ import annotations

import argparse
import contextlib
import gzip
import io
import os
import shutil
import struct
import sys
import tempfile
import zlib
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import modrinth as mr  # noqa: E402
import smoke_test as st  # noqa: E402
import test_parity as tp  # noqa: E402

MOJANG = ["redstone", "pistons", "fluids"] + [f"heap{i}" for i in (1, 2, 3, 4, 5, 6)]
DIMENSIONS = {"overworld": "", "the_nether": "execute in the_nether run ", "the_end": "execute in the_end run "}


def read_nbt(data: bytes) -> dict:
    """Minecraft's save format, only as much as is needed to read chunks."""
    at = 0

    def take(fmt: str):
        nonlocal at
        value, = struct.unpack_from(">" + fmt, data, at)
        at += struct.calcsize(fmt)
        return value

    def text() -> str:
        nonlocal at
        size = take("H")
        at += size
        return data[at - size:at].decode("utf-8", "replace")

    def value(kind: int):
        nonlocal at
        if kind in (1, 2, 3, 4, 5, 6):
            return take("bhiqfd"[kind - 1])
        if kind == 8:
            return text()
        if kind == 9:
            inner, size = take("b"), take("i")
            return [value(inner) for _ in range(size)]
        if kind == 10:
            out = {}
            while inner := take("b"):
                name = text()
                out[name] = value(inner)
            return out
        size = take("i")
        fmt = {7: "b", 11: "i", 12: "q"}[kind]
        out = struct.unpack_from(f">{size}{fmt}", data, at)
        at += size * struct.calcsize(fmt)
        return out

    take("b")
    text()
    return value(10)


def read_chunks(folder: Path) -> dict[tuple[int, int], dict]:
    chunks = {}
    for file in sorted(folder.glob("r.*.mca")):
        data = file.read_bytes()
        for i in range(1024 if len(data) >= 8192 else 0):
            where = int.from_bytes(data[i * 4:i * 4 + 3], "big") * 4096
            if not where:
                continue
            size, how = struct.unpack_from(">IB", data, where)
            raw = data[where + 5:where + 4 + size]
            chunk = read_nbt({1: gzip.decompress, 2: zlib.decompress, 3: bytes}[how](raw))
            chunks[chunk["xPos"], chunk["zPos"]] = chunk
    return chunks


def cells(container: dict, amount: int, smallest: int) -> list[str]:
    """The palette and the packed numbers of a section as a list of names."""
    # blocks without properties and biomes are plain names; in a list with both kinds a name is wrapped as {"": name}
    palette = [entry if isinstance(entry, str) else entry[""] if "" in entry
               else entry["id"] + "".join(f" {k}={v}" for k, v in sorted(entry.get("properties", {}).items()))
               for entry in container["palette"]]
    if len(palette) == 1:
        return palette * amount
    bits = max(smallest, (len(palette) - 1).bit_length())
    per_long, mask = 64 // bits, (1 << bits) - 1
    out = []
    for number in container["data"]:
        out += [palette[number >> k * bits & mask] for k in range(min(per_long, amount - len(out)))]
    return out


def differences(a: dict, b: dict) -> tuple[int, int]:
    """Different blocks and biomes of two chunks."""
    counts = [0, 0]
    one, two = ({s["Y"]: s for s in chunk["sections"] if "block_states" in s} for chunk in (a, b))
    for y in one.keys() | two.keys():
        for n, (key, amount, smallest) in enumerate((("block_states", 4096, 4), ("biomes", 64, 1))):
            if y not in one or y not in two:
                counts[n] += amount
            elif one[y][key] != two[y][key]:
                counts[n] += sum(p != q for p, q in zip(cells(one[y][key], amount, smallest), cells(two[y][key], amount, smallest)))
    return counts[0], counts[1]


def region_folder(world: Path, dimension: str) -> Path:
    found = [p for p in world.rglob("region") if dimension in str(p.relative_to(world))]
    if not found and dimension == "overworld":
        found = [world / "region"]
    if len(found) != 1:
        raise RuntimeError(f"no region folder for {dimension} in {world}: {found}")
    return found[0]


def generate(side: str, base: Path, work: Path, java: str, seed: int, size: int) -> dict[str, dict]:
    """Generate size x size chunks in every dimension, far enough from the origin to be ordinary terrain."""
    server = tp.Side(side, base, work, java)
    corner = 1600
    for dimension, prefix in DIMENSIONS.items():
        area = f"{corner} {corner} {corner + size * 16 - 1} {corner + size * 16 - 1}"
        server.ask(f"{prefix}forceload add {area}", r"(?i)force.?load", 600)
    server.ask("probe ready", "probe ready|probe loading")
    while "ready" not in server.ask("probe ready", r"probe (ready|loading)"):
        pass
    server.ask("save-all flush", r"Saved the game", 300)
    server.stop()
    wanted = {(corner // 16 + x, corner // 16 + z) for x in range(size) for z in range(size)}
    out = {}
    for dimension in DIMENSIONS:
        chunks = {pos: c for pos, c in read_chunks(region_folder(work / "world", dimension)).items() if pos in wanted}
        if len(chunks) != len(wanted) or any(c["Status"] != "minecraft:full" for c in chunks.values()):
            raise RuntimeError(f"{side}: {dimension} is not complete")
        out[dimension] = chunks
    return out


def worldgen(base: Path, work: Path, java: str, jobs: int, seed: int, size: int) -> bool:
    for key, value in {"level-type": "minecraft\\\\:normal", "level-seed": str(seed), "generate-structures": "true"}.items():
        st.set_property(base / "server" / "server.properties", key, value)
    sides = ["vanilla", "again", "again2", "pack"]
    with ThreadPoolExecutor(jobs) as pool:
        worlds = dict(zip(sides, pool.map(lambda side: generate(side, base, work / side, java, seed, size), sides)))
    print(f"World generation, seed {seed}, {size * size} chunks per dimension, against the first run of vanilla")
    failed = False
    for dimension in DIMENSIONS:
        result = {}
        for side in sides[1:]:
            per_chunk = [differences(worlds["vanilla"][dimension][pos], worlds[side][dimension][pos]) for pos in worlds["vanilla"][dimension]]
            result[side] = blocks, biomes, chunks = sum(p[0] for p in per_chunk), sum(p[1] for p in per_chunk), sum(p != (0, 0) for p in per_chunk)
            print(f"  {dimension:11} {side:7} {blocks} blocks in {chunks} chunks and {biomes} biome cells differ")
        natural = max(result["again"][0], result["again2"][0])
        failed |= result["pack"][1] > 0 or result["pack"][0] > 3 * natural + 50
    return failed


def play(side: str, base: Path, work: Path, java: str, jar: Path) -> dict[str, list[str]]:
    """Build and run the worlds with commands only, then read the blocks from the saved world."""
    if side.startswith("mojang"):
        shutil.copytree(base / "server", work)
        shutil.copy2(jar, work / "server.jar")
        st.set_property(work / "server.properties", "server-port", str(st.free_port()))
        st.set_property(work / "server.properties", "initial-enabled-packs", "vanilla")
        srv = st.Server([java, "-Xms1500M", "-Xmx1500M", "-jar", "server.jar", "--nogui"], work, work / "console.log")
        if not srv.wait_for(r"Done \(", 300):
            raise RuntimeError(f"{side}: server did not start, see {work / 'console.log'}")
        if any("Fabric" in line for line in srv.lines):
            raise RuntimeError("this is not Mojang's server")
        server = tp.Side.__new__(tp.Side)
        server.side, server.work, server.srv = side, work, srv
        server.ask("tick freeze", r"(?i)frozen")
        for cmd in tp.SETTINGS:
            srv.send(cmd)
    else:
        server = tp.Side(side, base, work, java)
    order = list(tp.SCENARIOS)
    areas = {}
    for name in MOJANG:
        x, scenario = order.index(name) * 512, tp.SCENARIOS[name]
        areas[name] = x
        server.ask(f"forceload add {x - 32} -32 {x + 47} 47", r"(?i)force.?load")
        server.ask("tick sprint 2", "Sprint completed")
        mark = len(server.srv.lines)
        server.commands(scenario.build, x, 0)
        server.ask("seed", "Seed")
        if bad := [line for line in server.srv.lines[mark:] if tp.BAD_ANSWER.search(line)]:
            raise RuntimeError(f"{side} {name}: a build command failed: {bad[0]}")
        server.ask(f"tick sprint {scenario.ticks}", "Sprint completed")
        server.ask("save-all flush", r"Saved the game", 300)
        server.ask(f"forceload remove {x - 32} -32 {x + 47} 47", r"(?i)force.?load")
    server.stop()
    chunks = read_chunks(region_folder(work / "world", "overworld"))
    return {name: [chunks[x // 16 + dx, dz] for dx in range(-2, 3) for dz in range(-2, 3)] for name, x in areas.items()}


def mojang(base: Path, work: Path, java: str, jobs: int) -> bool:
    jar = next((base / "server" / ".fabric" / "server").glob("*-server.jar"))
    sides = ["mojang", "mojang again", "vanilla", "pack"]
    with ThreadPoolExecutor(jobs) as pool:
        worlds = dict(zip(sides, pool.map(lambda side: play(side, base, work / side.replace(" ", "-"), java, jar), sides)))
    print("Blocks after the run, against Mojang's server.jar without a loader")
    failed = False
    for name in MOJANG:
        found = {side: sum(differences(a, b)[0] for a, b in zip(worlds["mojang"][name], worlds[side][name])) for side in sides[1:]}
        failed |= any(found.values())
        print(f"  {name:10} " + ", ".join(f"{side}: {'identical' if not n else f'{n} blocks differ'}" for side, n in found.items()))
    return failed


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("what", choices=["worldgen", "mojang"])
    ap.add_argument("--seed", type=int, default=20261223)
    ap.add_argument("--size", type=int, default=12, help="chunks per side of the generated square, at most 16")
    ap.add_argument("--java", default=os.environ.get("JAVA_BIN", "java"))
    ap.add_argument("--cache", type=Path, default=mr.ROOT / ".cache")
    ap.add_argument("--jobs", type=int, default=2, help="servers at the same time")
    args = ap.parse_args()
    tmp = Path(tempfile.mkdtemp(prefix="mc-parity-"))
    tp.prepare(tmp / "base", args.cache)
    (tmp / "work").mkdir()
    quiet = io.StringIO()  # Server.send prints every command
    with contextlib.redirect_stdout(quiet):
        failed = worldgen(tmp / "base", tmp / "work", args.java, args.jobs, args.seed, args.size) if args.what == "worldgen" \
            else mojang(tmp / "base", tmp / "work", args.java, args.jobs)
    print("\n".join(line for line in quiet.getvalue().splitlines() if not line.startswith(">>> ")))
    shutil.rmtree(tmp, ignore_errors=True)
    return failed


if __name__ == "__main__":
    sys.exit(main())
