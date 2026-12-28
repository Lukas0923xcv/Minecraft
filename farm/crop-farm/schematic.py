"""schematic.py OUT.litematic [floors] [nobase] [nocrops]: writes the farm as one Litematica file. nobase leaves out the bottom, floors are then only stackable layers."""
import sys, re, collections, crop
from litemapy import Region, BlockState, Entity
from nbtlib.tag import Compound, String, Int, Byte, Double, List
floors = (sys.argv[2:3] or ["cccccppppp"])[0]; nobase = "nobase" in sys.argv[3:]
B, E = crop.stack("c"+floors if nobase else floors)
if nobase:
    B = {(x, y-8, z): b for (x, y, z), b in B.items() if y >= 8}; E = [(x, y-8, z, *r) for x, y, z, *r in E if y >= 8]
nocrops = "nocrops" in sys.argv[3:]
if nocrops: B = {k: b for k, b in B.items() if not b.startswith(("carrots", "potatoes"))}
mx = [max(k[i] for k in B)+1 for i in range(3)]
r = Region(0, 0, 0, *mx)
for k, b in B.items():
    n, _, p = b.partition("[")
    r[k] = BlockState("minecraft:"+n, **(dict(q.split("=") for q in p.rstrip("]").split(",")) if p else {}))
for x, y, z, t, prof in E:
    c = Compound({"id": String("minecraft:"+t), "Pos": List[Double]([Double(x), Double(y), Double(z)])})
    if prof: c.update({"CanPickUpLoot": Byte(1), "PersistenceRequired": Byte(1), "Xp": Int(prof == "farmer"), "VillagerData": Compound({"profession": String("minecraft:"+prof), "level": Int(1), "type": String("minecraft:plains")})})
    r.entities.append(Entity(c))
q = r.as_schematic(name=f"Crop farm, {len(floors)} "+("layers" if nobase else "floors"), author="", description="No crops planted. Based on the 4-crop villager farm by Digiklone" if nocrops else f"{floors.count('c')} floors carrots, {floors.count('p')} floors potatoes. Based on the 4-crop villager farm by Digiklone"); q.mc_version = 4671; q.save(sys.argv[1])
print(mx, len(E)); print(collections.Counter(b.split("[")[0] for b in B.values()).most_common())
