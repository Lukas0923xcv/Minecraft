"""Does Lithium's experimental item merging give the same stacks as vanilla? Four stacks on one spot, merged once.
usage: lithium_item_merging.py check pack|vanilla|itemmerge [cpus]"""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0]); from lab import *
from entities_hoppers import item
cases = {"30,20,30,10": (30,20,30,10), "40,20,10,4": (40,20,10,4), "10,10,10,10": (10,10,10,10)}
fs = {f"c{i}": [f"summon item {i*6+.5} -60 0.5 {item('gold_nugget', n)}" for n in c] for i, c in enumerate(cases.values())}
L = Lab("mergecheck", sys.argv[2], "2G", sys.argv[3] if len(sys.argv) > 3 else None, fs)
L.force(-16, 31); L.cmd("tick freeze", "(?i)frozen|freez")
for i in range(len(cases)): L.cmd(f"function lab:c{i}", "(?i)executed|function")
L.cmd("tick step 200", "(?i)step"); time.sleep(12)
for i, (name, _) in enumerate(cases.items()):
    mark = len(L.s.lines)
    L.s.send(f"execute as @e[type=item,x={i*6+.5},y=-60,z=0.5,distance=..2] run data get entity @s Item.count"); time.sleep(1)
    got = sorted((int(m.group(1)) for l in L.s.lines[mark:] if (m := re.search(r"entity data: (\d+)", l))), reverse=True)
    L.log(name, "->", got)
L.stop()
