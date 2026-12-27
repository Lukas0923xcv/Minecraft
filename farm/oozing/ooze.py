"""Oozing slime farm. ooze.py OUT_DIR X Y Z writes the datapack functions oozefarm:place, :go, :remove.
Y is the height of the ground block. +z is the player's side."""
import sys, json
from pathlib import Path
B, LATE = {}, {}
WALL, FLOOR, GLASS = "smooth_stone", "smooth_stone", "glass"
import os
H = int(os.environ.get("OH", 24))   # height of the trapdoor floor: the drop has to kill every mob
P = [H+3+3*i for i in range(int(os.environ.get("OP", 2)))]     # spawning floors
ROOF = P[-1]+3
X0, X1, Z0, Z1 = -5, 10, -6, 13     # inside of the dark rooms
BX = X0-2           # barrel for the potions, outside the tower
C = H+1             # level of the redstone
ITEMS = 90          # timer: 16 ticks per item and round

def put(x, y, z, b): B[x, y, z] = b
def late(x, y, z, b): LATE[x, y, z] = b
def box(x0, x1, y0, y1, z0, z1, b):
    for x in range(x0, x1+1):
        for y in range(y0, y1+1):
            for z in range(z0, z1+1): put(x, y, z, b)
def rep(x, y, z, frm, delay=1): late(x, y, z, f"repeater[facing={frm},delay={delay}]")
DUST = "redstone_wire"

def hoppers():
    h = [(x, 0, z, "east") for z in (7, 8) for x in (1, 2, 3)] + [(x, 0, 6, "east") for x in (1, 2, 3, 4)] + [(3, 0, 9, "east")]
    return h + [(4, 0, z, "south") for z in range(7, 12)] + [(5, 0, z, "south") for z in range(6, 12)]
def build():
    B.clear(); LATE.clear()
    # shaft with the arena at its foot
    box(-2, 6, 0, H, -2, 9, WALL); box(-1, 5, 1, H-1, -1, 8, "air")
    # chamber: beams, trapdoors, dust on the beams under a cover
    box(-2, 6, H, H+2, -2, 9, WALL)
    for x in (0, 1, 3, 4):
        for z in range(8):
            for y in (H+1, H+2): put(x, y, z, "air")
            late(x, H, z, "oak_trapdoor[half=bottom,facing=%s]" % ("east" if x in (0, 3) else "west"))
    for z in range(8): put(2, H+2, z, "air")
    put(2, H+2, 3, WALL)    # the potion breaks on this block, in the middle
    # inner rows: dust on the middle beam. Outer rows: a repeater next to each trapdoor, dust behind them.
    # (Dust on side beams leaves a ledge where spiders get stuck.)
    for z in range(-1, 8): late(2, C, z, DUST)
    for x, r, d, w, f in ((0, -1, -2, -3, "west"), (4, 5, 6, 7, "east")):
        for z in range(-1, 8):
            put(w, H, z, WALL); late(d, H, z, DUST)
            if z >= 0: put(r, H-1, z, WALL); late(r, H, z, f"repeater[facing={f}]")
        put(d, C, -1, GLASS)     # lets the dust run down one step
    for x in range(-2, 7): late(x, C, -2, DUST)
    # spawning floors around the opening, open trapdoors at the rim
    box(X0-1, X1+1, P[0], ROOF-1, Z0-1, Z1+1, WALL)
    box(X0, X1, P[0], ROOF-1, Z0, Z1, "air")
    for p in P:
        box(X0, X1, p, p, Z0, Z1, FLOOR); box(0, 4, p, p, 0, 7, "air")
        for z in range(8):
            late(0, p, z, "oak_trapdoor[half=top,open=true,facing=east]"); late(4, p, z, "oak_trapdoor[half=top,open=true,facing=west]")
        for x in (1, 2, 3):
            late(x, p, 0, "oak_trapdoor[half=top,open=true,facing=south]"); late(x, p, 7, "oak_trapdoor[half=top,open=true,facing=north]")
    box(X0-1, X1+1, ROOF, ROOF, Z0-1, Z1+1, "smooth_stone_slab[type=bottom]")
    # potion dispenser, fed from a barrel above a hopper
    late(-1, H+2, 3, "dispenser[facing=east]"); 
    for x in range(BX, -1): late(x, H+2, 3, "hopper[facing=east]")
    late(BX, H+3, 3, "barrel[facing=west]")
    box(BX-1, -5, H, H, -12, -10, FLOOR); box(BX-1, BX-1, H, H, -9, 4, FLOOR)
    # timer and pulse, on a small balcony
    box(-4, 6, H, H, -12, -3, FLOOR)
    late(1, C, -10, "hopper[facing=east]"); late(2, C, -10, "hopper[facing=west]")
    late(0, C, -10, "comparator[facing=east]"); late(3, C, -10, "comparator[facing=west]")
    cross = "redstone_wire[east=side,north=side,south=side,west=side]"
    for x in (-1, 4): put(x, C, -10, WALL); late(x, C, -9, cross)
    late(0, C, -9, "sticky_piston[facing=east]"); late(3, C, -9, "sticky_piston[facing=west]")
    late(2, C, -9, "redstone_block")
    late(2, C, -8, DUST); late(2, C, -7, DUST)
    rep(2, C, -6, "north", 1); late(2, C, -5, DUST)
    late(2, C, -4, "comparator[facing=north,mode=subtract]"); rep(2, C, -3, "north")
    for x in (3, 4, 5): rep(x, C, -5, "west", 4); rep(x, C, -4, "east", 4)
    late(6, C, -5, DUST); late(6, C, -4, DUST)
    for x in range(-3, 2): late(x, C, -7, DUST)
    for z in (-6, -5, -4): late(-3, C, z, DUST)
    for z in range(-3, 3): put(-3, C, z, WALL); late(-3, C+1, z, DUST)
    rep(-3, C+1, -1, "north")
    late(-2, C+1, 2, DUST); put(-2, C, 2, WALL)
    for y in range(1, H+1): late(5, y, -3, "ladder[facing=north]")
    # an iron golem behind a wall 1.5 blocks high: slimes hunt it, so they all come to this side
    box(-1, 3, 0, 4, 10, 12, WALL); box(0, 1, 1, 3, 10, 11, "air")
    for x in (0, 1): put(x, 2, 9, "smooth_stone_slab[type=bottom]"); put(x, 3, 9, "air")
    # the player's room next to it, half a block lower. The slit in front is half a block high: no slime fits
    # through (0.52), nothing pushes the player, and mobs behind it don't see the player's eyes
    box(3, 4, 1, 3, 10, 11, WALL); box(3, 3, 0, 3, 12, 12, "air"); box(3, 3, 1, 2, 10, 10, "air")
    put(3, 0, 12, FLOOR); put(3, 0, 10, "smooth_stone_slab[type=bottom]"); put(3, 0, 11, FLOOR)
    put(3, 1, 9, "smooth_stone_slab[type=bottom]"); put(3, 2, 9, WALL)
    late(3, 1, 11, "oak_door[half=lower,facing=south]"); late(3, 2, 11, "oak_door[half=upper,facing=south]")
    # hoppers in front, two barrels in the ground next to the door
    for h in hoppers(): late(*h[:3], f"hopper[facing={h[3]}]")
    for x in (4, 5): put(x, 0, 10, WALL); put(x, 0, 11, WALL); late(x, 0, 12, "barrel[facing=up]")
    for h in hoppers(): B.pop(h[:3], None)
build()

def runs(cells):
    m = dict(cells); out = []
    for k in sorted(m):
        if k not in m: continue
        x, y, z = k; b = m[k]; z1 = z
        while m.get((x, y, z1+1)) == b: z1 += 1
        x1 = x
        while all(m.get((x1+1, y, q)) == b for q in range(z, z1+1)): x1 += 1
        for a in range(x, x1+1):
            for q in range(z, z1+1): del m[a, y, q]
        out.append((x, y, z, x1, z1, b))
    return out
def order(kv):
    b = kv[1]
    return ("wire" in b, "piston" in b, "redstone_block" in b, kv[0])
POTION = 'splash_potion[potion_contents={potion:"minecraft:oozing"}]'
def functions(X, Y, Z, items=None, potions=27):
    items = items or ITEMS
    a = lambda x, y, z: f"{X+x} {Y+y} {Z+z}"
    x0, x1, z0, z1, top = BX-1, X1+1, -12, Z1+1, ROOF
    fl = f"{X+x0} {Z+z0} {X+x1} {Z+z1}"
    area = f"x={X+x0},y={Y},z={Z+z0},dx={x1-x0},dy={top+2},dz={z1-z0}"
    wait = lambda n: [f"execute unless loaded {X+p} {Y} {Z+q} run return run schedule function oozefarm:{n} 1s" for p in (x0, x1) for q in (z0, z1)]
    clear = [f"kill @e[type=!player,{area}]"] + [f"fill {a(x0,y,z0)} {a(x1,min(y+15,top),z1)} air strict" for y in range(1, top+1, 16)] \
        + [f"fill {a(x0,0,z0)} {a(x1,0,z1)} sandstone strict", f"kill @e[type=item,{area}]"]
    fn = {}
    fn["place"] = [f"forceload add {fl}", "say Slime farm: loading the area.", "schedule function oozefarm:build 1s"]
    fn["build"] = wait("build") + clear + [f"fill {a(x,y,z)} {a(p,y,q)} {b} strict" for x, y, z, p, q, b in runs({k: v for k, v in B.items() if not (v == "air" and k[1] == 0)})] \
        + [f"setblock {a(*k)} {b}" for k, b in sorted(LATE.items(), key=order)] \
        + [f"item replace block {a(1,C,-10)} container.0 with cobblestone {min(items,64)}"] + ([f"item replace block {a(1,C,-10)} container.1 with cobblestone {items-64}"] if items > 64 else []) \
        + [f"item replace block {a(BX,H+3,3)} container.{i} with {POTION}" for i in range(potions)] \
        + [f"summon iron_golem {X+1.0} {Y+1} {Z+11.0} {{PlayerCreated:1b,PersistenceRequired:1b,Tags:[oozefarm]}}"] \
        + ["say Slime farm: ready.", f"forceload remove {fl}"]
    fn["go"] = [f"tp @s {X+3.5} {Y+0.5} {Z+10.31} 180 24"]
    fn["remove"] = [f"forceload add {fl}", "schedule function oozefarm:clear 1s"]
    fn["clear"] = wait("clear") + clear + [f"forceload remove {fl}", "say Slime farm: removed."]
    return fn
def write(out, X, Y, Z, **k):
    r = Path(out)/"data/oozefarm/function"; r.mkdir(parents=True, exist_ok=True)
    for n, v in functions(X, Y, Z, **k).items(): (r/f"{n}.mcfunction").write_text("\n".join(v)+"\n")
    (Path(out)/"pack.mcmeta").write_text(json.dumps({"pack": {"description": "Oozing slime farm", "min_format": 88, "max_format": 9999}}))
if __name__ == "__main__":
    write(sys.argv[1], *map(int, sys.argv[2:5])); print(len(B), len(LATE))
