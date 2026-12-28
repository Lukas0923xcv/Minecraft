"""Stacks Lukas's two schematics (bottom with chests, stackable layer) and writes the datapack functions.
usage: crop.py <datapack folder> X Y Z [floors, bottom first, c = carrots, p = potatoes]"""
import os, re, sys
from litematic import load, blocks, name
HERE = os.path.dirname(os.path.abspath(__file__))
CROP = dict(c="carrots", p="potatoes")

def stack(floors="cccccppppp"):
    B, E = {}, []
    for i, f in enumerate(floors):
        R = next(iter(load(f"{HERE}/{'layer' if i else 'bottom'}.litematic")["Regions"].values()))
        dy = 4*i+4 if i else 0
        for (x, y, z), p in blocks(R)[1].items():
            n = name(p)
            if n == "air": continue
            n = re.sub(r"^(beetroots|carrots|wheat|potatoes)\[age=\d\]", CROP[f]+"[age=7]", n)
            B[x, y+dy, z] = n.replace("oak_fence_gate", "jungle_fence_gate")   # Lukas prefers jungle wood
        for e in R["Entities"]:
            x, y, z = e["Pos"]
            if e["id"].endswith("villager"):
                E.append((x, y+dy, z, "villager", e["VillagerData"]["profession"].split(":")[1]))
            else: E.append((x, y+dy, z, "hopper_minecart", None))
    return B, E

def runs(B):
    out, done = [], set()
    for (x, y, z), s in sorted(B.items(), key=lambda q: (q[0][1], q[0][2], q[0][0])):
        if (x, y, z) in done: continue
        w = x
        while B.get((w+1, y, z)) == s: w += 1
        done |= {(q, y, z) for q in range(x, w+1)}
        out.append((x, y, z, w, y, z, s))
    return out

def functions(X, Y, Z, floors="cccccppppp", N="cropfarm"):
    B, E = stack(floors); top = max(k[1] for k in B)
    a = lambda x, y, z: f"{X+x} {Y+y} {Z+z}"
    box = f"x={X-1},y={Y},z={Z-1},dx=22,dy={top+3},dz=22"
    area = f"{X-1} {Z-1} {X+21} {Z+21}"
    wait = lambda n: [f"execute unless loaded {X+x} {Y} {Z+z} run return run schedule function {N}:{n} 1s" for x in (-1, 21) for z in (-1, 21)]
    clear = [f"kill @e[type=!player,{box}]"]+[f"fill {a(-1, y, -1)} {a(21, min(y+7, top+2), 21)} air strict" for y in range(0, top+3, 8)]+[f"kill @e[type=item,{box}]"]
    solid = {k: s for k, s in B.items() if not re.match("carrots|potatoes", s)}; crops = {k: s for k, s in B.items() if k not in solid}
    fn = {"place": [f"forceload add {area}", f"schedule function {N}:build 1s"],
          "remove": [f"forceload add {area}", f"schedule function {N}:clear 1s"],
          "go": [f"tp @s {X+10.5} {Y+20} {Z+45.5} 180 10"]}
    fn["build"] = wait("build")+clear+[f"fill {a(*r[:3])} {a(*r[3:6])} {r[6]} strict" for r in runs(solid)+runs(crops)]+[f"schedule function {N}:mobs 2s"]
    fn["mobs"] = []   # Xp 1 = traded once. Without it a farmer can turn into a fisherman at the barrel in the middle and stop harvesting
    for x, y, z, t, prof in E:
        nbt = "" if prof is None else f' {{PersistenceRequired:1b,CanPickUpLoot:1b,Xp:{int(prof == "farmer")},VillagerData:{{profession:"minecraft:{prof}",level:1,type:"minecraft:plains"}}}}'
        fn["mobs"].append(f"summon {t} {X+x} {Y+y} {Z+z}{nbt}")
    fn["mobs"].append("say Crop farm: ready.")
    AL = [k for k, b in B.items() if b.split("[")[0] in ("chest", "hopper", "barrel")]; ST = [k for k in AL if B[k].startswith("chest")]
    # count: one line with what reached the chests and what is on the way
    c = ["scoreboard objectives add crop dummy", f"scoreboard players add #day crop 1"]
    for i in ("carrot", "potato"):
        c += [f"scoreboard players set #{q}_{i} crop 0" for q in ("chest", "way")]
        for k in AL: c += [f"execute store result score #t crop run execute if items block {a(*k)} container.* minecraft:{i}", f"scoreboard players operation #{'chest' if k in ST else 'way'}_{i} crop += #t crop"]
        c.append(f"execute as @e[type=hopper_minecart,{box}] store result score @s crop run execute if items entity @s container.* minecraft:{i}")
        c.append(f"scoreboard players operation #way_{i} crop += @e[type=hopper_minecart,{box}] crop")
        c += [f"execute store result storage cropfarm:c {q}_{i} int 1 run scoreboard players get #{q}_{i} crop" for q in ("chest", "way")]
    c += ["execute store result storage cropfarm:c day int 1 run scoreboard players get #day crop",
          f"execute store result storage cropfarm:c villagers int 1 run execute if entity @e[type=villager,{box}]",
          f"execute store result storage cropfarm:c farmers int 1 run execute if entity @e[type=villager,{box},nbt={{VillagerData:{{profession:\"minecraft:farmer\"}}}}]",
          f"function {N}:say with storage cropfarm:c"]
    fn["count"] = c
    fn["say"] = ["$say crop day $(day): chests $(chest_carrot) carrots $(chest_potato) potatoes, on the way $(way_carrot) $(way_potato), villagers $(villagers) farmers $(farmers)"]
    fn["empty"] = [f"data modify block {a(*k)} Items set value []" for k in ST]
    # measure: count and empty the chests every Minecraft day. stop with "schedule clear"
    fn["measure"] = [f"function {N}:count", f"function {N}:empty", f"schedule function {N}:measure 24000t"]
    fn["start"] = ["scoreboard objectives add crop dummy", "scoreboard players set #day crop -1", f"function {N}:measure"]
    fn["stop"] = [f"schedule clear {N}:measure"]
    fn["clear"] = wait("clear")+clear+[f"forceload remove {area}", "say Crop farm: removed."]
    return fn

if __name__ == "__main__":
    out, X, Y, Z = sys.argv[1], *map(int, sys.argv[2:5])
    d = f"{out}/data/cropfarm/function"; os.makedirs(d, exist_ok=True)
    for n, v in functions(X, Y, Z, *sys.argv[5:6]).items(): open(f"{d}/{n}.mcfunction", "w").write("\n".join(v)+"\n")
