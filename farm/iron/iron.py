"""Iron farm with 9 villager groups on one timer. Writes the datapack part.
Usage: iron.py OUTDIR X Y Z   (X Y Z: world position of the model's 0 0 0)"""
import json, sys
from pathlib import Path
PX, PZ = (0, 14, 28), (-3, 10, 23)     # villagers of two groups must stay over 10 blocks apart
PODS = [(x, z) for x in PX for z in PZ]
F = 40                      # floor of pods and platforms
WALL, FLOOR, GLASS = "smooth_stone", "smooth_stone", "glass"
ROOF = "smooth_stone_slab[type=bottom]"
Z0, Z1 = -3, 29             # platforms and lanes along z
LANES = ((6, 7, 8), (20, 21, 22))
MID = (12, 13, 14)          # lava part of the lanes

B, LATE = {}, {}
def put(x, y, z, b): B[x, y, z] = b
def box(x0, x1, y0, y1, z0, z1, b):
    for x in range(x0, x1 + 1):
        for y in range(y0, y1 + 1):
            for z in range(z0, z1 + 1): put(x, y, z, b)
def late(x, y, z, b): B.pop((x, y, z), None); LATE[x, y, z] = b

def pod(px, pz):
    """Zombie at z=0, window at z=1, three beds at z=2 and 3. Everything one above the platforms."""
    P = F + 2                                          # level of the beds
    box(px-2, px+2, F, F+1, pz-1, pz+4, FLOOR)
    box(px-2, px+2, P, P+2, pz-1, pz+4, WALL)
    box(px-2, px+2, P+3, P+3, pz-1, pz+4, ROOF)
    put(px, P+1, pz, "air"); put(px, P+2, pz, "air")
    put(px, P, pz, "rail[shape=north_south]")
    for x in (px-1, px, px+1):
        put(x, P+1, pz+1, "spruce_trapdoor[facing=north,half=top,open=false]")   # window; the block above carries dust
        put(x, P, pz+2, "white_bed[facing=south,part=foot]")
        put(x, P, pz+3, "white_bed[facing=south,part=head]")
        for z in (pz+2, pz+3): put(x, P+1, z, "air"); put(x, P+2, z, "air")
        put(x, P+2, pz+2, "smooth_stone_slab[type=top]")    # keeps villagers at the back, where they see the zombie

def build():
    # platforms: water source next to the pods, two blocks of flow, open gates that hold the water back
    for src, flow, flow2, gate in ((3, 4, 5, 6), (11, 10, 9, 8), (17, 18, 19, 20), (25, 24, 23, 22)):
        back = src - 1 if flow > src else src + 1
        for z in range(Z0, Z1 + 1):
            for x in (src, flow, flow2): put(x, F, z, FLOOR)
            put(flow2, F+1, z, "water[level=2]")
            put(src, F+1, z, "water[level=0]"); put(flow, F+1, z, "water[level=1]")
            put(back, F+1, z, GLASS); put(back, F, z, GLASS)
            put(gate, F+1, z, "warped_fence_gate[facing=east,open=true]")
        # golems at the ends reach 0.2 blocks past the water, so the wall stands one block further out
        for z, wall in ((Z0 - 1, Z0 - 2), (Z1 + 1, Z1 + 2)):
            for x in (src, flow, flow2):
                put(x, F, z, GLASS); put(x, F+1, z, "warped_fence_gate[facing=north,open=true]"); put(x, F, wall, GLASS); put(x, F+1, wall, GLASS)
            put(back, F, z, GLASS); put(back, F+1, z, GLASS)
    for p in PODS: pod(*p)
    # lanes at the bottom: two streams run to the lava in the middle
    for lane in LANES:
        for z in range(Z0 - 1, Z1 + 2):
            d = max(0, min(z - Z0, Z1 - z))
            top = 21 if d <= 6 else 20
            for x in lane:
                put(x, top, z, FLOOR)
                if z in MID: continue
                if d == 0: put(x, 22, z, "water[level=0]")
                elif d <= 6: put(x, 22, z, f"water[level={d}]")
                elif d == 7: put(x, 22, z, "water[level=7]"); put(x, 21, z, "water[level=8]")
                else: put(x, 21, z, f"water[level={d-7}]")
            for x in (lane[0]-1, lane[-1]+1): box(x, x, 20, F-1, z, z, WALL)
        for z in (Z0 - 2, Z1 + 2): box(lane[0]-1, lane[-1]+1, 21, F-1, z, z, WALL)
        for z in (Z0 - 2, Z1 + 2):
            for x in range(lane[0]-1, lane[-1]+2): put(x, F, z, GLASS); put(x, F+1, z, GLASS)   # nothing to stand on
        to = "east" if lane is LANES[0] else "west"
        for x in lane:
            for z in MID:
                put(x, 20, z, f"hopper[facing={dict(zip(MID, ('south', to, 'north')))[z]}]")
                put(x, 21, z, "warped_fence_gate[facing=north,open=true]")
                put(x, 22, z, "lava[level=0]")
            for z in (MID[0]-1, MID[-1]+1): put(x, 22, z, "warped_fence_gate[facing=north,open=true]")
    for x in range(9, 14): put(x, 20, 13, "hopper[facing=east]")
    for x in range(15, 20): put(x, 20, 13, "hopper[facing=west]")
    for y in (20, 18, 16, 14):
        put(14, y, 12, "chest[facing=west,type=left]"); put(14, y, 13, "chest[facing=west,type=right]")
        if y > 14: put(14, y-1, 13, "hopper[facing=down]")
    # redstone: one line over each row of pods, a line that joins them, and the clock
    dust = "redstone_wire"
    for z in (p + 1 for p in PZ):
        for x in range(-2, 31):
            put(x, F+4, z, WALL)                      # golems are 2.7 high and fit under
            late(x, F+5, z, "repeater[facing=west]" if x in (-2, 5, 19) else dust)
    for z in range(-2, 25): put(-3, F+4, z, GLASS); late(-3, F+5, z, dust)
    for x in range(-10, -3): put(x, F+4, 11, GLASS); late(x, F+5, 11, "repeater[facing=west]" if x == -4 else dust)
    # hopper clock, x -16..-11
    y = F + 5
    box(-17, -10, F+4, F+4, 8, 12, GLASS)
    late(-14, y, 11, "hopper[facing=east]"); late(-13, y, 11, "hopper[facing=west]")
    # comparators read the hoppers and power a block, a dust cross next to it powers the piston (row z=10)
    late(-15, y, 11, "comparator[facing=east]"); late(-12, y, 11, "comparator[facing=west]")
    cross = "redstone_wire[east=side,north=side,south=side,west=side]"
    for x in (-16, -11): put(x, y, 11, WALL); late(x, y, 10, cross)
    late(-15, y, 10, "sticky_piston[facing=east]"); late(-12, y, 10, "sticky_piston[facing=west]")
    late(-13, y, 10, "redstone_block")
    late(-13, y, 9, dust)
    for x in range(-13, -9): late(x, y, 8, dust)
    # out line: along z=8, round to z=11 at x=-9
    for x in (-10,): LATE.pop((x, y, 11), None)
    for z in (8, 9, 10, 11): put(-9, F+4, z, GLASS); late(-9, y, z, dust)
build()

def fills(cells):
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

def functions(X, Y, Z, items=50):
    a = lambda x, y, z: f"{X+x} {Y+y} {Z+z}"
    solid = {k: v for k, v in B.items() if v != "air"}
    x0, x1, z0, z1 = -18, 31, -6, 32
    lo, hi = 14, 47
    fl = f"{X+x0} {Z+z0} {X+x1} {Z+z1}"
    area = f"x={X+x0},y={Y+lo-1},z={Z+z0},dx={x1-x0},dy={hi-lo+4},dz={z1-z0}"
    corners = [(p, q) for p in range(X+x0, X+x1+16, 16) for q in range(Z+z0, Z+z1+16, 16)]
    wait = lambda n: [f"execute unless loaded {min(p,X+x1)} 64 {min(q,Z+z1)} run return run schedule function ironfarm:{n} 1s" for p, q in corners]
    clear = [f"kill @e[type=!player,{area}]"] + [f"fill {a(x0,y,z0)} {a(x1,min(y+15,hi),z1)} air strict" for y in range(lo, hi+1, 16)] + [f"kill @e[type=item,{area}]"]
    mobs = []
    for px, pz in PODS:
        mobs.append(f"summon minecart {X+px+.5} {Y+F+2.0625} {Z+pz+.5} {{Tags:[ironfarm],Passengers:[{{id:zombie,Tags:[ironfarm],IsBaby:0b,CanPickUpLoot:0b,PersistenceRequired:1b,CustomName:\"Zombie\"}}]}}")
        for i in (-1, 0, 1): mobs.append(f"summon villager {X+px+i+.5} {Y+F+2.6} {Z+pz+3.5} {{Tags:[ironfarm],PersistenceRequired:1b}}")
    fn = {}
    fn["place"] = [f"forceload add {fl}", "say Iron farm: loading the area.", "schedule function ironfarm:build 1s"]
    fn["build"] = wait("build") + clear + [f"fill {a(x,y,z)} {a(p,y,q)} {b} strict" for x, y, z, p, q, b in fills(solid)] \
        + [f"setblock {a(*k)} {b}" for k, b in sorted(LATE.items(), key=lambda t: (t[1].startswith("redstone_wire"), "redstone_block" in t[1], t[0]))] \
        + [f"item replace block {a(-14,F+5,11)} container.0 with cobblestone {items}"] + mobs \
        + ["say Iron farm: ready. Villagers must sleep once before golems come.", f"forceload remove {fl}"]
    fn["go"] = [f"tp @s {X-8} {Y+F+8} {Z+11} -90 30"]
    fn["remove"] = [f"forceload add {fl}", "schedule function ironfarm:clear 1s"]
    fn["clear"] = wait("clear") + clear + [f"forceload remove {fl}", "say Iron farm: removed."]
    return fn

def write(out, X, Y, Z):
    r = Path(out)/"data/ironfarm/function"; r.mkdir(parents=True, exist_ok=True)
    for k, v in functions(X, Y, Z).items(): (r/f"{k}.mcfunction").write_text("\n".join(v)+"\n")
    (Path(out)/"pack.mcmeta").write_text(json.dumps({"pack": {"description": "Iron farm", "min_format": 88, "max_format": 9999}}))
if __name__ == "__main__":
    write(sys.argv[1], *map(int, sys.argv[2:5])); print(len(B), len(LATE))
