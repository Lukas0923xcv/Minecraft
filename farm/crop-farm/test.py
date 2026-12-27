"""Local test: test.py <server folder> <server.jar> <datapack folder> <days>. The datapack counts and empties the chests every Minecraft day."""
import sys, re, time, os
from srv import S
d, jar, pack, days = sys.argv[1], sys.argv[2], sys.argv[3], int(sys.argv[4])
os.environ["PACK"] = pack
s = S(d, jar); X, Y, Z = 100, 122, 100
s.c("gamerule advance_time true", "time set 0", "function cropfarm:place"); s.wait("Crop farm: ready", 60)
i = len(s.L); s.c("function cropfarm:start")
w = time.time(); s.sprint(24000*days+5); print(f"wall {time.time()-w:.0f}s", s.L[-1][-60:])
for l in s.L[i:]:
    if "crop day" in l: print(l[l.index("crop day"):])
print([l for l in s.L if re.search("Failed to load f", l)])
s.stop()
