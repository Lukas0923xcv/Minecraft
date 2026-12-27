"""Schematic: sch2.py OUT.litematic. Reads the dust shapes from a test world where the farm stands."""
import sys, re, collections, auto
from srv import S
from litemapy import Region, BlockState, TileEntity
from nbtlib.tag import Compound, String, Int, Byte, List
out, d = sys.argv[1:3]; X, Y, Z = 100, 56, 100
s = S(d, "server.jar", world=False); auto.build(); s.c("tick freeze")
L = {}
for p, b in auto.late.items():
    if not b.startswith("redstone_wire"): L[p] = b; continue
    r = " ".join(s.c(f"script run p=l({X+p[0]},{Y+p[1]},{Z+p[2]}); str(map(l('north','south','east','west'),block_state(p,_)))"))
    L[p] = "redstone_wire[north=%s,south=%s,east=%s,west=%s,power=0]" % re.search(r"\[(\w+), (\w+), (\w+), (\w+)\]", r).groups()
s.stop()
c = {**auto.B, **L, (-14, 11, 1): "sticky_piston[facing=east]", (-11, 11, 1): "sticky_piston[facing=west]", (-13, 11, 1): "redstone_block"}
mn = [min(k[i] for k in c) for i in range(3)]; mx = [max(k[i] for k in c) for i in range(3)]
r = Region(0, 0, 0, *[q-p+1 for p, q in zip(mn, mx)])
for k, b in c.items():
    n, _, p = b.partition("["); kv = dict(q.split("=") for q in p.rstrip("]").split(",")) if p else {}
    r[tuple(k[i]-mn[i] for i in range(3))] = BlockState("minecraft:"+n, **kv)
def tile(p, id, items):
    h = [a-b for a, b in zip(p, mn)]
    r.tile_entities.append(TileEntity(Compound({"x": Int(h[0]), "y": Int(h[1]), "z": Int(h[2]), "id": String("minecraft:"+id), "Items": List[Compound]([Compound({"Slot": Byte(i), "id": String("minecraft:"+n), "count": Int(q)}) for i, (n, q) in enumerate(items)])})))
tile((-12, 11, 2), "hopper", auto.DATA[0][2])
q = r.as_schematic(name="Automatic slime farm", author="", description="Chickens, oozing potions brewed on site"); q.mc_version = 5023; q.save(out)
print("size", [y-x+1 for x, y in zip(mn, mx)], mn); print(collections.Counter(b.split("[")[0] for b in c.values()).most_common())
