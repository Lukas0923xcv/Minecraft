"""Datapack functions that place and measure the creeper farm without cats, from its Litematica file.
usage: dry.py farm.litematic <old zip> <new zip> X Y Z"""
import json, os, sys, zipfile
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "creeper-farm"))
from litematic import load, blocks, bs
src, old, new = sys.argv[1:4]; X, Y, Z = map(int, sys.argv[4:7])
N = O = "creeperdry"; r = next(iter(load(src)["Regions"].values()))
SX, SY, SZ = (abs(r["Size"][k]) for k in "xyz")
B = {(x, y, z): bs(p) for x, y, z, p in blocks(r) if p["Name"] != "minecraft:air"}
at = lambda x, y, z: f"{X+x} {Y+y} {Z+z}"
def snbt(v, k=""):
    if isinstance(v, dict): return "{" + ",".join(f"{json.dumps(a)}:{snbt(b, a)}" for a, b in v.items()) + "}"
    if isinstance(v, (list, tuple)): return "[" + ",".join(snbt(i) for i in v) + "]"
    if isinstance(v, str): return json.dumps(v)
    return f"{v}b" if k == "Slot" else str(v)
nbt = {(t["x"], t["y"], t["z"]): {k: v for k, v in t.items() if k not in ("x", "y", "z", "id")} for t in r["TileEntities"]}
cont = [p for p, b in B.items() if b.split("[")[0][10:] in ("hopper", "dropper", "dispenser", "chest", "white_shulker_box")]
done, cmds = set(), []
for (x, y, z), s in sorted(B.items(), key=lambda q: (q[0][1], q[0][2], q[0][0])):
    if (x, y, z) in done: continue
    if nbt.get((x, y, z)):
        cmds.append(f"setblock {at(x, y, z)} {s}{snbt(nbt[x, y, z])} strict"); continue
    w = x
    while B.get((w+1, y, z)) == s and not nbt.get((w+1, y, z)): w += 1
    done |= {(q, y, z) for q in range(x, w+1)}
    cmds.append(f"fill {at(x, y, z)} {at(w, y, z)} {s} strict")
box = f"x={X-2},y={Y},z={Z-2},dx={SX+3},dy={SY+3},dz={SZ+3}"
area = f"{X-2} {Z-2} {X+SX+1} {Z+SZ+1}"
wait = lambda n: [f"execute unless loaded {X+a} {Y} {Z+b} run return run schedule function {N}:{n} 1s" for a in (-2, SX//2, SX+1) for b in (-2, SZ//2, SZ+1)]
clear = [f"kill @e[type=!player,{box}]"] + [f"fill {at(-1, y, -1)} {at(SX, min(y+15, SY), SZ)} air strict" for y in range(0, SY+1, 16)] + [f"kill @e[type=item,{box}]"]
# the flat test world is a desert, where snow golems melt
biome = [f"fillbiome {at(0, y, 0)} {at(SX-1, min(y+31, SY-1), SZ-1)} plains" for y in range(0, SY, 32)]
golems = [f"summon snow_golem {X+e['Pos'][0]} {Y+e['Pos'][1]} {Z+e['Pos'][2]} {{PersistenceRequired:1b,Tags:[\"keep\"]}}" for e in r["Entities"]]
S = "scoreboard players"
count = [f"{S} add #min {O} 1"] + [f"{S} set #{q} {O} 0" for q in ("store", "box", "ground")]
for k in cont:
    count += [f"execute store result score #t {O} run execute if items block {at(*k)} container.* gunpowder", f"{S} operation #store {O} += #t {O}",
              f"execute store result score #t {O} run execute if items block {at(*k)} container.* *[container~{{items:{{contains:[{{items:\"minecraft:gunpowder\"}}],size:27}}}}]", f"{S} operation #box {O} += #t {O}"]
count += [f"execute as @e[type=item,{box}] if items entity @s contents gunpowder store result score @s {O} run data get entity @s Item.count",
          f"{S} operation #ground {O} += @e[type=item,scores={{{O}=1..}}] {O}",
          f"{S} operation #total {O} = #box {O}", f"{S} operation #total {O} *= #full {O}", f"{S} operation #total {O} += #store {O}",
          f"execute if score #min {O} matches 0 run {S} operation #base {O} = #total {O}", f"{S} operation #total {O} -= #base {O}"]
count += [f"execute store result storage {N}:c {v} int 1 run {S} get #{v} {O}" for v in ("min", "total", "box", "ground")]
for v, sel in dict(creepers="type=creeper", golems="type=snow_golem", mobs="type=!player,type=!item,type=!snow_golem,type=!creeper,type=!snowball,type=!experience_orb").items():
    count.append(f"execute store result storage {N}:c {v} int 1 run execute if entity @e[{sel},{box}]")
count.append(f"function {N}:say with storage {N}:c")
fn = {"place": [f"forceload add {area}", f"schedule function {N}:build 2s"],
      "build": wait("build") + clear + biome + cmds + golems + [f"forceload remove {area}", "say Dry creeper farm: placed."],
      "remove": [f"forceload add {area}", f"schedule function {N}:clear 2s"],
      "clear": wait("clear") + clear + [f"forceload remove {area}", "say Dry creeper farm: removed."],
      "go": [f"tp @s {X-12} {Y+30} {Z-12} -45 0"],
      "count": count, "measure": [f"function {N}:count", f"schedule function {N}:measure 1200t"],
      "start": [f"scoreboard objectives add {O} dummy", f"{S} set #min {O} -1", f"{S} set #full {O} 1728", f"function {N}:measure"],
      "stop": [f"schedule clear {N}:measure"],
      "say": ["$say dry creeper farm minute $(min): gunpowder $(total) stored, full boxes $(box), on the floor $(ground), creepers $(creepers), golems $(golems), other mobs $(mobs)"]}
with zipfile.ZipFile(old) as a, zipfile.ZipFile(new, "w", zipfile.ZIP_DEFLATED) as b:
    for i in a.infolist():
        if not i.filename.startswith(f"data/{N}/"): b.writestr(i, a.read(i))
    for k, v in fn.items(): b.writestr(f"data/{N}/function/{k}.mcfunction", "\n".join(v) + "\n")
print(len(cmds), "commands", len(golems), "golems", len(cont), "containers")
