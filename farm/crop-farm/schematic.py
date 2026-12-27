"""schematic.py OUT.litematic: writes the combined farm as one Litematica file."""
import sys, re, collections, crop
from litemapy import Region, BlockState, Entity
from nbtlib.tag import Compound, String, Int, Byte, Double, List
B, E = crop.stack(); mx = [max(k[i] for k in B)+1 for i in range(3)]
r = Region(0, 0, 0, *mx)
for k, b in B.items():
    n, _, p = b.partition("[")
    r[k] = BlockState("minecraft:"+n, **(dict(q.split("=") for q in p.rstrip("]").split(",")) if p else {}))
for x, y, z, t, prof in E:
    c = Compound({"id": String("minecraft:"+t), "Pos": List[Double]([Double(x), Double(y), Double(z)])})
    if prof: c.update({"CanPickUpLoot": Byte(1), "PersistenceRequired": Byte(1), "Xp": Int(prof == "farmer"), "VillagerData": Compound({"profession": String("minecraft:"+prof), "level": Int(1), "type": String("minecraft:plains")})})
    r.entities.append(Entity(c))
q = r.as_schematic(name="Crop farm, 10 floors", author="", description="5 floors carrots, 5 floors potatoes. Based on the 4-crop villager farm by Digiklone"); q.mc_version = 4671; q.save(sys.argv[1])
print(mx, len(E)); print(collections.Counter(b.split("[")[0] for b in B.values()).most_common())
