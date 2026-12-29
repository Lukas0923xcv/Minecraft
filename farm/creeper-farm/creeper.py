"""Turns a creeper farm .litematic (Minecraft 1.19) into datapack functions for 26.3 that place it and count its gunpowder.
usage: creeper.py farm.litematic <old zip> <new zip> X Y Z"""
import json, os, sys, zipfile
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from litematic import load, blocks, bs
src, old, new = sys.argv[1:4]; X, Y, Z = map(int, sys.argv[4:7])
N = "creeperfarm"; r = next(iter(load(src)["Regions"].values()))
SX, SY, SZ = (r["Size"][k] for k in "xyz")
B = {(x, y, z): bs(p) for x, y, z, p in blocks(r) if p["Name"] != "minecraft:air"}
at = lambda x, y, z: f"{X+x} {Y+y} {Z+z}"
def item(i):                                      # 1.19 item format to today's
    c, t = [], i.get("tag", {})
    if "display" in t: c.append('"minecraft:custom_name":' + json.dumps(json.loads(t["display"]["Name"])["text"]))
    b = t.get("BlockEntityTag", {}).get("Items")
    if b: c.append('"minecraft:container":[' + ",".join(f'{{slot:{q["Slot"]},item:{item(q)}}}' for q in b) + "]")
    return f'{{id:"{i["id"]}",count:{i["Count"]}' + (",components:{" + ",".join(c) + "}" if c else "") + "}"
cont, cmds = {}, []
for t in r["TileEntities"]:
    k = t["x"], t["y"], t["z"]; n = B[k].split("[")[0][10:]
    if n in ("hopper", "dropper", "dispenser", "chest", "white_shulker_box"): cont[k] = t.get("Items") or []
done = set()
for (x, y, z), s in sorted(B.items(), key=lambda q: (q[0][1], q[0][2], q[0][0])):
    if (x, y, z) in done or cont.get((x, y, z)): continue
    w = x
    while B.get((w+1, y, z)) == s and not cont.get((w+1, y, z)): w += 1
    done |= {(q, y, z) for q in range(x, w+1)}
    cmds.append(f"fill {at(x, y, z)} {at(w, y, z)} {s} strict")
for k, it in cont.items():
    if it: cmds.append(f"setblock {at(*k)} {B[k]}{{Items:[" + ",".join(f'{{Slot:{i["Slot"]}b,' + item(i)[1:] for i in it) + "]} strict")
box = f"x={X-2},y={Y},z={Z-2},dx={SX+3},dy={SY+3},dz={SZ+3}"
area = f"{X-2} {Z-2} {X+SX+1} {Z+SZ+1}"
wait = lambda n: [f"execute unless loaded {X+a} {Y} {Z+b} run return run schedule function {N}:{n} 1s" for a in (-2, 14, SX+1) for b in (-2, 14, SZ+1)]
clear = [f"kill @e[type=!player,{box}]"] + [f"fill {at(-1, y, -1)} {at(SX, min(y+15, SY), SZ)} air strict" for y in range(0, SY+1, 16)] + [f"kill @e[type=item,{box}]"]
cats = [f"summon cat {X+e['Pos'][0]} {Y+e['Pos'][1]} {Z+e['Pos'][2]} {{PersistenceRequired:1b,Sitting:1b,Owner:[I;1,2,3,4],Tags:[\"keep\"]}}" for e in r["Entities"] if e["id"].endswith("cat")]
S = "scoreboard players"; O = "creeper"
count = [f"{S} add #min {O} 1"] + [f"{S} set #{q} {O} 0" for q in ("store", "box", "ground", "way")]
for k in cont:
    count += [f"execute store result score #t {O} run execute if items block {at(*k)} container.* gunpowder", f"{S} operation #store {O} += #t {O}",
              f"execute store result score #t {O} run execute if items block {at(*k)} container.* *[container~{{items:{{contains:[{{items:\"minecraft:gunpowder\"}}],size:27}}}}]", f"{S} operation #box {O} += #t {O}"]
count += [f"execute as @e[type=item,{box}] if items entity @s contents gunpowder store result score @s {O} run data get entity @s Item.count",
          f"{S} operation #ground {O} += @e[type=item,scores={{{O}=1..}}] {O}",
          f"{S} operation #total {O} = #box {O}", f"{S} operation #total {O} *= #full {O}", f"{S} operation #total {O} += #store {O}",
          f"execute if score #min {O} matches 0 run {S} operation #base {O} = #total {O}", f"{S} operation #total {O} -= #base {O}"]
V = ("min", "total", "box", "ground")
count += [f"execute store result storage {N}:c {v} int 1 run {S} get #{v} {O}" for v in V]
for v, sel in dict(creepers="type=creeper", cats="type=cat", mobs="type=!player,type=!item,type=!cat,type=!creeper", top=None).items():
    b = box if sel else f"x={X+9},y={Y+128},z={Z+11},dx=9,dy=6,dz=7"
    count.append(f"execute store result storage {N}:c {v} int 1 run execute if entity @e[{sel or 'type=creeper'},{b}]")
count.append(f"function {N}:say with storage {N}:c")
fn = {"place": [f"forceload add {area}", f"schedule function {N}:build 2s"],
      "build": wait("build") + clear + cmds + cats + [f"forceload remove {area}", "say Creeper farm: placed."],
      "remove": [f"forceload add {area}", f"schedule function {N}:clear 2s"],
      "clear": wait("clear") + clear + [f"forceload remove {area}", "say Creeper farm: removed."],
      "go": [f"tp @s {X-20} {Y+60} {Z-20} -45 0"],
      "count": count, "measure": [f"function {N}:count", f"schedule function {N}:measure 1200t"],
      "start": [f"scoreboard objectives add {O} dummy", f"{S} set #min {O} -1", f"{S} set #full {O} 1728", f"function {N}:measure"],
      "stop": [f"schedule clear {N}:measure"],
      "say": ["$say creeper farm minute $(min): gunpowder $(total) stored, full boxes $(box), on the floor $(ground), creepers $(creepers), at the top $(top), other mobs $(mobs), cats $(cats)"]}
with zipfile.ZipFile(old) as a, zipfile.ZipFile(new, "w", zipfile.ZIP_DEFLATED) as b:
    for i in a.infolist():
        if not i.filename.startswith(f"data/{N}/"): b.writestr(i, a.read(i))
    for k, v in fn.items(): b.writestr(f"data/{N}/function/{k}.mcfunction", "\n".join(v) + "\n")
print(len(cmds), "commands", len(cats), "cats", len(cont), "containers")
