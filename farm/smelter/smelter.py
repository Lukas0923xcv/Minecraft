"""Super smelter, 64 furnaces in two rows, both rows fed in step by hopper minecarts.
Usage: smelter.py OUTDIR X Y Z   (world position of the model's 0 0 0; Y is 2 above the ground block)"""
import json, sys
from pathlib import Path
N = 32                 # furnaces per row
CLOCK = 20             # items in the hopper clock, 16 ticks each
POWER = (4, 12, 20, 28)
SOLID = "smooth_stone"
B, LATE, CARTS = {}, {}, []
SWAP = {"north": "south", "south": "north"}
def put(x, y, z, b): B[x, y, z] = b
def late(x, y, z, b): LATE[x, y, z] = b

def row(mirror):
    f = (lambda d: SWAP.get(d, d)) if mirror else (lambda d: d)
    def p(x, y, z, b): put(x, y, 5 - z if mirror else z, b)
    def rail(x, y, z, a, b=None):
        if b is None: s = a
        else: s = f(a) + "_" + b                       # curve: north/south part first
        p(x, y, z, f"rail[shape={s}]")
    on = lambda x, y, z: p(x, y, z, "powered_rail[shape=east_west,powered=true]")
    off = lambda x, y, z: p(x, y, z, "powered_rail[shape=east_west,powered=false]")
    n, s = f("north"), f("south")
    for x in range(N):
        p(x, 2, 0, "hopper[facing=down]")
        p(x, 1, 0, f"furnace[facing={n}]")
        p(x, 1, 1, f"hopper[facing={n}]")
        p(x, 0, 0, "hopper[facing=down]" if x == N // 2 else "hopper[facing=west]")
        if x <= N // 2: p(x, -1, -1, "hopper[facing=west]")
        for y, z in ((3, 0), (2, 1)):
            (on if x in POWER else lambda *a: rail(*a, "east_west"))(x, y, z)
    # the far half goes down and runs in front of the near half: under it, it would empty the hoppers above
    p(N // 2, -1, 0, f"hopper[facing={n}]")
    for x in POWER: p(x, 3, -1, "redstone_block"); p(x, 2, 2, "redstone_block")
    # far end: three powered rails against a solid block. The cart must be fast again at the last hopper,
    # a slow cart fills a hopper twice
    for y, z in ((3, 0), (2, 1)):
        for x in (N, N + 1, N + 2): p(x, y - 1, z, "redstone_block" if x == N + 1 else SOLID); on(x, y, z)
        p(N + 3, y, z, SOLID)
    # ingredient lane to its station at x=-9. It crosses over in diagonal steps: on a stretch straight
    # towards the other lane the two carts push each other, and one can stop on the way
    for x in range(-6, 0): p(x, 2, 0, SOLID)
    for x in range(-5, 0): rail(x, 3, 0, "east_west")
    p(-5, 2, 0, "redstone_block"); on(-5, 3, 0)
    for x, z in ((-6, 1), (-7, 1), (-7, 2)): p(x, 2, z, SOLID)
    rail(-6, 3, 0, "south", "east"); rail(-6, 3, 1, "north", "west")
    rail(-7, 3, 1, "south", "east"); rail(-7, 3, 2, "north", "west")
    for x in (-8, -9): p(x, 2, 2, SOLID)
    rail(-8, 3, 2, "east_west"); off(-9, 3, 2); p(-10, 3, 2, SOLID)
    # fuel lane to its station at x=-4
    p(-1, 1, 1, SOLID); on(-1, 2, 1); p(-1, 2, 2, "redstone_block")
    p(-2, 1, 1, SOLID); rail(-2, 2, 1, "south", "east")
    for x in (-2, -3, -4): p(x, 1, 2, SOLID)
    rail(-2, 2, 2, "north", "west"); rail(-3, 2, 2, "east_west"); off(-4, 2, 2)
    # floor between the stations, end block of the fuel lane is part of it
    for x in (-6, -5):
        for z in (1, 2): p(x, 2, z, SOLID)
    # output chests
    for y in (0, -1):
        for x in (-1, -2):
            p(x, y, y, f"chest[facing={n},type={'right' if (x == -1) != mirror else 'left'}]")
    # redstone under the stations
    for x in range(-9, -4): p(x, 0, 2, SOLID)
    zz = 3 if mirror else 2
    for x in range(-9, -5): late(x, 1, zz, "redstone_wire")
    late(-5, 1, zz, "repeater[facing=west]")
    p(-10, 1, 2, SOLID); late(-10, 2, zz, "repeater[facing=west]")
    p(-11, 1, 2, SOLID); late(-11, 2, zz, "redstone_wire")
    CARTS.extend([(-9, 3, zz), (-4, 2, zz)])

def build():
    row(False); row(True)
    for y in (4, 6):
        put(-9, y, 2, "chest[facing=east,type=left]"); put(-9, y, 3, "chest[facing=east,type=right]")
    for z in (2, 3): put(-9, 5, z, "hopper[facing=down]")
    put(-4, 3, 2, "chest[facing=west,type=right]"); put(-4, 3, 3, "chest[facing=west,type=left]")
    for i, x in enumerate(range(-10, -6)): put(x, i - 1, -1, "stone_brick_stairs[facing=east]")
    for x in (-6, -5): put(x, 2, -1, SOLID)
    # hopper clock
    for x in (-14, -13, -12):
        for z in range(6): put(x, 1, z, SOLID)
    late(-14, 2, 2, "hopper[facing=south]"); late(-14, 2, 3, "hopper[facing=north]")
    late(-14, 2, 1, "comparator[facing=south]"); late(-14, 2, 4, "comparator[facing=north]")
    for z in (0, 5):
        put(-14, 2, z, SOLID)
        late(-13, 2, z, "redstone_wire[east=side,north=side,south=side,west=side]")
    late(-13, 2, 1, "sticky_piston[facing=south]"); late(-13, 2, 4, "sticky_piston[facing=north]")
    late(-13, 2, 2, "redstone_block"); late(-12, 2, 3, "redstone_wire")
    put(-15, 2, 3, SOLID); late(-15, 3, 3, "lever[face=floor,facing=west,powered=false]")
build()

def fills(cells):
    m = dict(cells); out = []
    for k in sorted(m):
        if k not in m: continue
        x, y, z = k; b = m[k]; x1 = x
        while m.get((x1 + 1, y, z)) == b: x1 += 1
        for a in range(x, x1 + 1): del m[a, y, z]
        out.append((x, y, z, x1, b))
    return out

def functions(X, Y, Z):
    a = lambda x, y, z: f"{X+x} {Y+y} {Z+z}"
    O = "execute in minecraft:overworld run "
    x0, x1, z0, z1, lo, hi = -16, N + 4, -3, 8, -1, 8
    fl = f"{X+x0} {Z+z0} {X+x1} {Z+z1}"
    area = f"x={X+x0},y={Y+lo},z={Z+z0},dx={x1-x0},dy={hi-lo},dz={z1-z0}"
    corners = sorted({(min(p, X+x1), min(q, Z+z1)) for p in range(X+x0, X+x1+16, 16) for q in range(Z+z0, Z+z1+16, 16)})
    wait = lambda n: [O + f"execute unless loaded {p} 64 {q} run return run schedule function smelter:{n} 1s" for p, q in corners]
    kill = O + f"kill @e[type=!player,{area}]"
    clear = [kill, O + f"fill {a(x0,lo,z0)} {a(x1,hi,z1)} air strict", kill]
    order = lambda t: ("redstone_block" in t[1], t[0])
    fn = {
        "place": [O + f"forceload add {fl}", "schedule function smelter:build 1s"],
        "build": wait("build") + clear
            + [O + f"fill {a(x,y,z)} {a(e,y,z)} {b} strict" for x, y, z, e, b in fills(B)]
            + [O + f"setblock {a(*k)} {b}" for k, b in sorted(LATE.items(), key=order)]
            + [O + f"summon hopper_minecart {X+x+.5} {Y+y+.0625} {Z+z+.5} {{Tags:[smelter]}}" for x, y, z in CARTS]
            + [O + f"item replace block {a(-14,2,2)} container.0 with cobblestone {CLOCK}",
               # a comparator placed by command only looks at its hopper after a neighbour changes
               *[O + f"setblock {a(-15,2,z)} {b}" for z in (1, 4) for b in ("stone", "air")],
               O + f"forceload remove {fl}", "say Super smelter: ready."],
        # for a test: 6,912 raw iron and 3,456 coal straight into the chests
        "fill": [O + f"item replace block {a(-9,y,z)} container.{i} with raw_iron 64" for y in (4, 6) for z in (2, 3) for i in range(27)]
            + [O + f"item replace block {a(-4,3,z)} container.{i} with coal 64" for z in (2, 3) for i in range(27)],
        "go": [O + f"tp @s {X-5} {Y+3} {Z+1.5} 90 10"],
        "remove": [O + f"forceload add {fl}", "schedule function smelter:clear 1s"],
        "clear": wait("clear") + clear + [O + f"forceload remove {fl}", "say Super smelter: removed."],
    }
    return fn

def write(out, X, Y, Z):
    r = Path(out) / "data/smelter/function"; r.mkdir(parents=True, exist_ok=True)
    for k, v in functions(X, Y, Z).items(): (r / f"{k}.mcfunction").write_text("\n".join(v) + "\n")
    (Path(out) / "pack.mcmeta").write_text(json.dumps({"pack": {"description": "Super smelter", "min_format": 88, "max_format": 9999}}))
if __name__ == "__main__":
    write(sys.argv[1], *map(int, sys.argv[2:5])); print(len(B), len(LATE))
