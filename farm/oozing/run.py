"""run.py DIR MINUTES [items] : whole farm on a local copy"""
import sys, os, shutil, re, time
import ooze
from srv import S
d, mins = sys.argv[1], float(sys.argv[2]); items = int(sys.argv[3]) if len(sys.argv) > 3 else 64
X, Y, Z = 100, 55, 100
os.environ["PACK"] = d+"-pack"; shutil.rmtree(d+"-pack", ignore_errors=True); ooze.write(d+"-pack", X, Y, Z, items=items, potions=27)
shutil.copytree("/tmp/w/fab", d, dirs_exist_ok=True)
os.makedirs(d+"/mods", exist_ok=True); shutil.copy("/tmp/w/carpet.jar", d+"/mods/")
s = S(d, "server.jar", "gamemode=survival\n")
a = lambda x, y, z: f"{X+x} {Y+y} {Z+z}"
def count(ps, what):
    n = 0
    for l in s.c(*[f"data get block {a(*p)} Items" for p in ps]):
        n += sum(int(c) for c in re.findall(r'id: "minecraft:%s", count: (\d+)' % what, l))
    return n
PX=float(os.environ.get('PX',3.5)); PZ=float(os.environ.get('PZ',10.3)); PP=float(os.environ.get('PP',24))
BAR = [(4, 0, 12), (5, 0, 12)] + [h[:3] for h in ooze.hoppers()]
POT = [(ooze.BX, ooze.H+3, 3)]+[(x, ooze.H+2, 3) for x in range(ooze.BX,-1)]+[(-1, ooze.H+2, 3)]
if __name__ == "__main__":
    s.c("gamerule advance_time false", "gamerule advance_weather false", "time set 6000")
    s.c("forceload add 80 80 130 130", f"player bot spawn at {a(3.5,.5,10.5)} facing 180 33 in minecraft:overworld in survival")
    time.sleep(2)
    print(s.c("function oozefarm:place")); s.wait("Slime farm: ready", 60)
    for l in s.c("list", "item replace entity bot weapon.mainhand with netherite_sword[enchantments={looting:3,sweeping_edge:3,sharpness:5,unbreaking:3}]",
        "item replace entity bot armor.chest with netherite_chestplate[enchantments={protection:4}]", "item replace entity bot armor.legs with netherite_leggings[enchantments={protection:4}]",
        "item replace entity bot armor.head with netherite_helmet[enchantments={protection:4}]", "item replace entity bot armor.feet with netherite_boots[enchantments={protection:4}]",
        "player bot attack interval 13", "gamerule spawn_mobs", "forceload remove all", f"tp bot {a(PX,.5,PZ)} 180 {PP}"): print(l)
    step = 200
    p0 = count(POT, "splash_potion"); last = p0; t = 0; balls0 = 0
    hold = f"x={X-1},y={Y+ooze.H},z={Z-1},dx=6,dy=3,dz=9"; ar = f"x={X-1},y={Y+1},z={Z-1},dx=6,dy=20,dz=9"
    ent = lambda sel: next((re.search(r"count: (\d+)|Count: (\d+)", l)[0] for l in s.c(f"execute if entity @e[{sel}]") if "ount" in l), "0")
    while t < mins*1200:
        s.sprint(step); t += step
        p = count(POT, "splash_potion"); b = count(BAR, "slime_ball")
        hist=globals().setdefault("hist",[]); hist.append(b)
        if os.environ.get("STALL") and len(hist)>8 and b-hist[-8]<75 and t>3000:
            print("STALL at",t); i=len(s.L)
            s.c("execute as @e[type=iron_golem] at @s run tp @s ~ ~ ~","execute as bot at @s run tp @s ~ ~ ~",f"execute as @e[type=slime,x={X},y={Y},z={Z+7},dx=5,dy=3,dz=5] at @s run tp @s ~ ~ ~","data get entity bot Rotation","data get entity bot SelectedItem.components","execute as bot run data get entity @e[type=iron_golem,limit=1] Health")
            print("\n".join(re.sub(r".*System chat: ","",l)[:200] for l in s.L[i:] if "say" not in l)); break
        if any('bot died' in l for l in s.L): print('BOT DIED', [l for l in s.L if 'bot was' in l]); break
        print(t, "potions", p0-p, "balls", b, "| hold", ent(f"type=!item,{hold}"), "| golem", ent("type=iron_golem"), "| slimes", ent("type=slime"), "| arena others", ent(f"type=!slime,type=!experience_orb,type=!item,type=!player,{ar}"), "| all", ent("type=!item,type=!player,type=!experience_orb"), "| items", ent("type=item"),
              "inv", sum(int(c) for c in re.findall(r'slime_ball", count: (\d+)', s.c("data get entity bot Inventory")[-1])), s.c("data get entity bot Health")[-1][-6:], flush=True)
    ex=lambda q,k: [re.sub(r"System chat: ","",l) for l in s.c(f"execute as @e[{q},{ar}] run data get entity @s {k}") if "data" in l]
    from collections import Counter
    if os.environ.get("DUMP"):
        i=len(s.L); s.c(f"execute as @e[type=!item,type=!player,{ar}] at @s run tp @s ~ ~ ~", f"execute as @e[type=!player,type=!slime,{ar}] run data get entity @s Health"); L=s.L[i:]
        P=[re.search(r"Teleported (.+?) to ([-\d.]+), ([-\d.]+), ([-\d.]+)",l) for l in L]
        print(sorted((m[1],round(float(m[2])-X,1),round(float(m[3])-Y,1),round(float(m[4])-Z,1)) for m in P if m)); print(Counter(l.split("System chat: ")[-1] for l in L if "entity data" in l))
    print("per potion", b/max(1, p0-p), "per hour", b*72000/t)
    s.stop()
