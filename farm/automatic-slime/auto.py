"""Fully automatic oozing slime farm: chickens lay eggs, chicks ooze, the farm brews its own potions."""
import os, json, random
B = {}      # (x,y,z) -> block, placed first
LATE = []   # (pos, block), redstone and moving parts, placed with updates in this order
DATA = []   # items
STONE = "smooth_stone"; GLASS = "glass"
DUST = "redstone_wire[east=side,west=side,north=side,south=side]"
OPP = dict(north="south", south="north", east="west", west="east")
VEC = dict(north=(0, 0, -1), south=(0, 0, 1), east=(1, 0, 0), west=(-1, 0, 0), up=(0, 1, 0), down=(0, -1, 0))
def b(x, y, z, s): B[(x, y, z)] = s
def hop(x, y, z, f): b(x, y, z, f"hopper[facing={f}]")
late = {}
def L(x, y, z, s, sup=True):
    late[(x, y, z)] = s
    if sup and (x, y-1, z) not in B: B[(x, y-1, z)] = STONE
def dust(*ps):
    for p in ps: L(*p, DUST)
def rep(x, y, z, out, d=1): L(x, y, z, f"repeater[facing={OPP[out]},delay={d}]")
def comp(x, y, z, out, mode="compare"): L(x, y, z, f"comparator[facing={OPP[out]},mode={mode}]")
def wtorch(x, y, z, f): L(x, y, z, f"redstone_wall_torch[facing={f}]", False)
def clock(x, y, z, turn, d=4):
    """torch clock, 12*d+4 ticks. (x,y,z) is the output dust, turn quarter turns from 'device in the west'"""
    F = ["east", "south", "west", "north"]
    def r(dx, dz):
        for _ in range(turn): dx, dz = -dz, dx
        return x+dx, y, z+dz
    f = lambda n: F[(F.index(n)+turn) % 4]
    dust(r(0, 0)); wtorch(*r(1, 0), f("west")); b(*r(2, 0), STONE)
    dust(r(1, 1)); rep(*r(1, 2), f("south"), d); dust(r(1, 3), r(2, 3)); rep(*r(2, 2), f("north"), d); rep(*r(2, 1), f("north"), d)
def ring(x, y, z, s=GLASS):
    for d in ("north", "south", "east", "west"):
        p = (x+VEC[d][0], y, z+VEC[d][2])
        if p not in B and p not in late: B[p] = s

def build(CLOCK=300):
    B.clear(); late.clear(); DATA.clear()
    # killing pit: soul campfires on hoppers, crafter, lift. 5 wide, because a slime that appears in a wall gets out
    R = 2; LX = R+2
    for x in range(-R-1, LX+4):
        for z in range(-R-3, R+3): b(x, 0, z, STONE)
    for x in range(-R, R+1):
        for z in range(-R, R+1):
            hop(x, 1, z, "east" if z == 0 else ("south" if z < 0 else "north")); b(x, 2, z, "soul_campfire"); b(x, 6, z, GLASS)
    for y in range(2, 6):
        for x in range(-R-1, R+2):
            for z in range(-R-1, R+2):
                if max(abs(x), abs(z)) == R+1: b(x, y, z, GLASS)
    for y in (2, 3, 4, 5):   # keeps the chicks in the middle, away from the outer walls
        for p in ((1, y, 0), (-1, y, 0), (0, y, 1), (0, y, -1)): b(*p, GLASS)
    b(R+1, 1, 0, "crafter[orientation=east_up]"); L(R+1, 1, -1, "observer[facing=north]"); clock(R+1, 1, -2, 3, 2)   # short pulses, a powered crafter locks its hopper
    b(LX, 0, 0, "soul_sand")
    for y in range(1, 16):
        b(LX, y, 0, "water")
        for p in ((LX+1, y, 0), (LX, y, 1), (LX, y, -1), (LX-1, y, 0)):
            if p not in B: b(*p, GLASS)
    del B[(LX, 15, 1)]
    for p in ((LX, 15, 2), (LX-1, 15, 1), (LX+1, 15, 1), (LX, 16, 1), (LX, 16, 0)): b(*p, GLASS)
    for x in range(3, LX+1): hop(x, 14, 1, "west")
    for z in range(1, 10): hop(2, 14, z, "south")
    b(2, 14, 10, "chest[facing=south,type=left]"); b(3, 14, 10, "chest[facing=south,type=right]")
    # cobweb shaft and hatching cell
    for y in range(6, 11): b(0, y, 0, "cobweb")
    b(-1, 11, 0, "dispenser[facing=east]"); b(0, 11, 1, "dispenser[facing=north]"); b(-1, 9, 0, "dispenser[facing=east]")
    b(0, 12, 0, GLASS)
    hop(-1, 12, 0, "down"); hop(0, 12, 1, "down")
    for x in range(-6, 0): hop(x, 13, 0, "east")
    hop(0, 13, 0, "south"); hop(0, 13, 1, "down")
    # egg clock
    b(-1, 11, 1, STONE); b(-1, 10, 1, STONE)
    rep(-1, 11, 2, "north"); comp(-2, 11, 3, "south", "subtract"); dust((-2, 11, 4), (-1, 11, 4), (-1, 11, 3))
    dust(*[(x, 11, 2) for x in range(-9, -1)])
    # potion: thrown when the egg window ends
    dust((-2, 10, 1), (-2, 9, 0)); b(-2, 9, -1, STONE); wtorch(-1, 9, -1, "east")
    # main clock
    y = 11
    for x in range(-15, -9):
        for z in (1, 2): b(x, y-1, z, STONE)
    hop(-13, y, 2, "east"); hop(-12, y, 2, "west"); comp(-14, y, 2, "west"); comp(-11, y, 2, "east")
    b(-15, y, 2, STONE); b(-10, y, 2, STONE); dust((-15, y, 1), (-10, y, 1))
    # chickens
    hop(-6, 14, 0, "west"); b(-6, 16, 0, STONE); b(-6, 17, 0, "scaffolding[distance=0,bottom=false]"); b(-6, 18, 0, GLASS); b(-7, 18, 0, GLASS)
    for yy in (14, 15, 16): b(-7, yy, 0, "dropper[facing=up]")
    b(-7, 17, 0, "dispenser[facing=east]")
    L(-6, 15, 0, "rail[shape=north_south]", False)
    b(-6, 13, 1, STONE); L(-6, 13, 2, "lever[face=wall,facing=south,powered=false]", False)
    rep(-8, 15, 0, "east"); clock(-9, 15, 0, 2, 1); dust((-9, 15, -1), (-9, 16, -2), (-8, 17, -2), (-7, 17, -2)); rep(-7, 17, -1, "south")
    L(-11, 16, 0, "lever[face=floor,facing=north,powered=true]", False)
    # brewer, stand at 3 10 8
    X, Y, Z = 3, 10, 8
    b(X, Y, Z, "brewing_stand"); hop(X, Y+1, Z, "down"); hop(X, Y+2, Z, "down")
    hop(X+1, Y, Z, "west"); b(X+1, Y+1, Z, "water"); b(X+1, Y+2, Z, "dispenser[facing=down]")
    for p in ((X+2, Y+1, Z), (X+1, Y+1, Z-1), (X+1, Y+1, Z+1)): b(*p, GLASS)
    hop(X, Y, Z-1, "south")
    b(X-1, Y+2, Z, "dropper[facing=east]"); b(X, Y+2, Z-1, "dropper[facing=south]"); b(X, Y+2, Z+1, "dropper[facing=north]")
    for x in (X, X-1, X-2, X-3): hop(x, Y-1, Z, "west")
    for z in range(1, Z+1): hop(-1, Y-1, z, "north")
    comp(X-3, Y-1, Z+1, "south"); comp(X-3, Y-1, Z+2, "east", "subtract"); rep(X-4, Y-1, Z+2, "east")
    dust((X-2, Y-1, Z+2)); rep(X-1, Y-1, Z+2, "east"); b(X, Y-1, Z+2, STONE)
    wtorch(X, Y-1, Z+1, "north"); wtorch(X, Y-1, Z+3, "south")
    rep(X+1, Y-1, Z+2, "east"); dust((X+2, Y-1, Z+2), (X+2, Y, Z+1)); b(X+2, Y, Z, STONE)
    dust((X-1, Y-1, Z+3), (X-2, Y, Z+3), (X-3, Y+1, Z+3), (X-3, Y+2, Z+2), (X-2, Y+2, Z+2), (X-1, Y+2, Z+2)); b(X, Y+2, Z+2, STONE)
    rep(X-2, Y+2, Z+1, "north", 4); b(X-2, Y+2, Z, STONE); rep(X-2, Y+2, Z-1, "north", 4)
    dust((X-2, Y+2, Z-2), (X-1, Y+2, Z-2)); b(X, Y+2, Z-2, STONE)
    b(X-2, Y, Z+2, STONE)   # keeps the dust below from joining the staircase
    hop(X-1, Y+3, Z, "down"); dust((X-2, Y+3, Z))
    # bottle filler stops as soon as one bottle waits
    clock(X+2, Y+2, Z, 0)
    comp(X+1, Y, Z-1, "north"); rep(X+1, Y, Z-2, "north"); dust((X+1, Y, Z-3), (X+2, Y+1, Z-3), (X+3, Y+2, Z-3), (X+4, Y+2, Z-3), (X+4, Y+2, Z-2), (X+4, Y+2, Z-1))
    # brewer signal from the main clock
    dust(*[(-7, 11, z) for z in (3, 4, 5, 6)]); rep(-7, 11, 7, "south"); dust((-7, 11, 8), (-7, 10, 9), *[(x, 9, 10) for x in range(-7, -1)])
    # glass around everything that holds mobs or water
    for yy in range(7, 12): ring(0, yy, 0)
    ring(-6, 17, 0); ring(-6, 15, 0)
    for p in list(B):
        if p in late: del B[p]
    n = CLOCK
    DATA.append(((-12, 11, 2), "container", [("redstone", 64)]*(n//64)+([("redstone", n % 64)] if n % 64 else [])))
    DATA.append(((3, 12, 9), "container", [("nether_wart", 64)]))
    DATA.append(((3, 12, 7), "container", [("gunpowder", 64)]))
    DATA.append(((3, 10, 7), "container", [("blaze_powder", 64)]))
    DATA.append(((4, 12, 8), "container", [("glass_bottle", 64)]*9))
    DATA.append(((2, 12, 8), "container", [("slime_block", 8)]))
def commands(X, Y, Z):
    a = lambda p: f"{X+p[0]} {Y+p[1]} {Z+p[2]}"
    out = []
    solid = [(p, s) for p, s in sorted(B.items(), key=lambda q: (q[0][1], q[0])) if s != "water"]
    out += [f"setblock {a(p)} {s} strict" for p, s in solid]
    out += [f"setblock {a(p)} water strict" for p, s in sorted(B.items()) if s == "water"]
    order = lambda s: 0 if "wire" in s else 1 if "rail" in s else 2 if "lever" in s else 3 if "repeater" in s else 4 if "comparator" in s else 5
    lt = sorted(late.items(), key=lambda q: (order(q[1]), q[0][1], q[0]))
    out += [f"setblock {a(p)} {s}" for p, s in lt]
    out += [f"setblock {a((4,15,0))} water", f"setblock {a((4,1,0))} air", f"setblock {a((4,1,0))} water"]
    for p, _, its in DATA[:1]:
        out += [f"item replace block {a(p)} container.{i} with {n} {c}" for i, (n, c) in enumerate(its)]
    out += [f"summon hopper_minecart {X-6}.5 {Y+15}.0625 {Z}.5" if False else f"summon hopper_minecart {X-6+.5} {Y+15.0625} {Z+.5}"]
    # main clock last: pistons, then the redstone block
    out += [f"setblock {a((-14,11,1))} sticky_piston[facing=east]", f"setblock {a((-11,11,1))} sticky_piston[facing=west]", f"setblock {a((-13,11,1))} redstone_block"]
    return out
def fill(X, Y, Z):
    """second step, a few seconds later: ingredients (earlier, the droppers would fire while the redstone is being placed)"""
    return [f"item replace block {X+p[0]} {Y+p[1]} {Z+p[2]} container.{i} with {n} {c}" for p, _, its in DATA[1:] for i, (n, c) in enumerate(its)]
def runs(cells):
    """merge neighbours along x into fills"""
    out = []; done = set()
    for p in sorted(cells, key=lambda q: (q[1], q[2], q[0])):
        if p in done: continue
        x, y, z = p; q = x
        while cells.get((q+1, y, z)) == cells[p]: q += 1
        done |= {(i, y, z) for i in range(x, q+1)}; out.append((x, y, z, q, y, z, cells[p]))
    return out
def functions(X, Y, Z, N="autoslime"):
    build()
    a = lambda x, y, z: f"{X+x} {Y+y} {Z+z}"
    al = list(B)+list(late); lo = [min(p[i] for p in al)-2 for i in range(3)]; hi = [max(p[i] for p in al)+2 for i in range(3)]; lo[1] += 2
    fl = f"{X+lo[0]} {Z+lo[2]} {X+hi[0]} {Z+hi[2]}"
    area = f"x={X+lo[0]},y={Y+lo[1]},z={Z+lo[2]},dx={hi[0]-lo[0]},dy={hi[1]-lo[1]},dz={hi[2]-lo[2]}"
    wait = lambda n: [f"execute unless loaded {X+x} {Y} {Z+z} run return run schedule function {N}:{n} 1s" for x in (lo[0], hi[0]) for z in (lo[2], hi[2])]
    clear = [f"kill @e[type=!player,{area}]", f"fill {a(*lo)} {a(*hi)} air strict", f"kill @e[type=item,{area}]"]
    solid = {p: s for p, s in B.items() if s != "water"}; wet = {p: s for p, s in B.items() if s == "water"}
    cmds = commands(X, Y, Z); k = [i for i, c in enumerate(cmds) if c.endswith(" strict")][-1]+1
    fn = {}
    fn["place"] = [f"forceload add {fl}", "say Automatic slime farm: loading the area.", f"schedule function {N}:build 1s"]
    fn["build"] = wait("build")+clear+[f"fill {a(*r[:3])} {a(*r[3:6])} {r[6]} strict" for r in runs(solid)+runs(wet)]+cmds[k:]+[f"schedule function {N}:fill 5s"]
    fn["fill"] = fill(X, Y, Z)+["say Automatic slime farm: ready."]
    fn["chickens"] = [f"summon chicken {X-6+.5} {Y+17.05} {Z+.5} {{Tags:[lay],EggLayTime:{1+(i*37)%9000}}}" for i in range(1000)]
    fn["go"] = [f"tp @s {X+1.5} {Y+14.5} {Z+12.5} 180 30"]
    fn["unload"] = [f"forceload remove {fl}"]
    fn["remove"] = [f"forceload add {fl}", f"schedule function {N}:clear 1s"]
    fn["clear"] = wait("clear")+clear+[f"forceload remove {fl}", "say Automatic slime farm: removed."]
    return fn
def write(out, X, Y, Z, N="autoslime"):
    r = f"{out}/data/{N}/function"; os.makedirs(r, exist_ok=True)
    for n, v in functions(X, Y, Z, N).items(): open(f"{r}/{n}.mcfunction", "w").write("\n".join(v)+"\n")
if __name__ == "__main__":
    import sys
    write(sys.argv[1], *map(int, sys.argv[2:5])); print(len(B), len(late), [min(p[i] for p in B) for i in range(3)], [max(p[i] for p in B) for i in range(3)])
