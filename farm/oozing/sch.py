"""Schematic: sch.py OUT.litematic (reads the dust shapes from a server where the farm stands)"""
import sys, re, os, collections
out = sys.argv[1]; sys.argv = [sys.argv[0], "/tmp/w/r3", "0"]
from run import *
from litemapy import Region, BlockState, TileEntity
from nbtlib.tag import Compound, String, Int, Byte, List
s.c("tick freeze", "forceload add 80 80 130 130", "function oozefarm:place"); s.c("tick unfreeze"); s.wait("Slime farm: ready", 60); s.c("forceload add 80 80 130 130")
L = {}
for p, b in ooze.LATE.items():
    if not b.startswith("redstone_wire"): L[p] = b; continue
    r = " ".join(s.c(f"script run p=l({a(*p).replace(' ', ',')}); str(map(l('north','south','east','west'),block_state(p,_)))"))
    m = re.search(r"\[(\w+), (\w+), (\w+), (\w+)\]", r); L[p] = "redstone_wire[north=%s,south=%s,east=%s,west=%s,power=0]" % m.groups()
s.stop()
c = {k: v for k, v in {**ooze.B, **L}.items() if v != "air"}
mn = [min(k[i] for k in c) for i in range(3)]; mx = [max(k[i] for k in c) for i in range(3)]
r = Region(0, 0, 0, *[q-p+1 for p, q in zip(mn, mx)])
for k, b in c.items():
    n, _, p = b.partition("["); kv = dict(q.split("=") for q in p.rstrip("]").split(",")) if p else {}
    r[tuple(k[i]-mn[i] for i in range(3))] = BlockState("minecraft:"+n, **kv)
h = [p-q for p, q in zip((1, ooze.C, -10), mn)]
items = [Compound({"Slot": Byte(i), "id": String("minecraft:cobblestone"), "count": Int(n)}) for i, n in ((0, 64), (1, ooze.ITEMS-64))]
r.tile_entities.append(TileEntity(Compound({"x": Int(h[0]), "y": Int(h[1]), "z": Int(h[2]), "id": String("minecraft:hopper"), "Items": List[Compound](items)})))
q = r.as_schematic(name="Oozing slime farm", author="", description="Splash potion of Oozing, iron golem, timer with 90 items"); q.mc_version = 5023; q.save(out)
print("size", [y-x+1 for x, y in zip(mn, mx)], mn, mx); print(collections.Counter(b.split("[")[0] for b in c.values()).most_common())
