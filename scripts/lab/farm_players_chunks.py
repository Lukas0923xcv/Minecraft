import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0]); from lab import *
NETHER = {"type": "minecraft:the_nether", "generator": {"type": "minecraft:flat", "settings": {"biome": "minecraft:nether_wastes", "lakes": False, "features": False,
          "layers": [{"block": "minecraft:bedrock", "height": 1}, {"block": "minecraft:netherrack", "height": 3}], "structure_overrides": []}}}
STATS = r"labstats avg ([\d.]+) median ([\d.]+) p95 ([\d.]+) max ([\d.]+) ms, over50 (\d+) of \d+, arrived ([\d.]+) per tick, sent ([\d.]+) MB/s, each moved ([\d.]+)"
KEYS = ("avg", "median", "p95", "max", "over50", "arrived", "mbs", "moved")
def lab(name, mode, cpus, **kw): return Lab(name, mode, "3G", cpus, tool=True, **kw)
def stats(L, label, n, fast=True, **kw):
    """fast: ticks as quickly as possible; otherwise 20 per second, as chunk loading and packets run beside the ticks"""
    mark = len(L.s.lines); L.s.send(f"lab stats {n}")
    if fast: L.s.send(f"tick sprint {n+5}")
    m = L.s.wait_for(STATS, 200, mark)
    if fast: L.s.wait_for("Sprint completed", 30, mark)
    if not m: L.log("NO STATS", label); return float("nan")
    r = dict(zip(KEYS, map(float, m.groups()))); r["ms"] = r["avg"]
    L.rows.append({"load": label, **r, **kw}); L.log(label, r, kw or ""); return r["avg"]
def farm(mode, cpus, rates=(2, 5, 10, 20), times=(600, 1800, 3600)):
    # killed at once by a player with Looting III over an 11x11 hopper floor on barrels; the player stands on the floor
    for rate in rates:
        L = lab(f"farm{rate}", mode, cpus); L.force(-32, 47)
        L.cmd("fill -1 -60 -1 11 -50 11 glass hollow", "filled"); L.cmd("fill 0 -60 0 10 -60 10 barrel", "filled"); L.cmd("fill 0 -59 0 10 -59 10 hopper", "filled")
        L.cmd("execute positioned 5.5 -58 5.5 run lab bots 1 0 0", "labbots"); time.sleep(1)
        L.cmd('item replace entity @p weapon.mainhand with netherite_sword[enchantments={"minecraft:looting":3}]', "(?i)replaced")
        L.cmd(f"execute positioned 0.3 -58.3 0.3 run lab kill {rate} 10", "labkill")
        for t in times:
            L.sprint(t - 100 - (0 if t == 600 else {1800: 600, 3600: 1800}[t]))
            ms = stats(L, f"{rate*20} kills per second, after {t} ticks", 100, items=L.count("@e[type=item]"), orbs=L.count("@e[type=experience_orb]"))
            if ms > 150: break
        L.profile("top", ms); L.stop()
def portals(mode, cpus):
    L = lab("portals", mode, cpus, dims={"the_nether": NETHER}); L.force(-32, 47); L.cmd("execute in the_nether run forceload add -32 -32 47 47", "(?i)force"); time.sleep(3)
    for d, y in (("overworld", -60), ("the_nether", 4)):
        L.cmd(f"execute in {d} run fill -1 {y-1} 0 21 {y+21} 0 obsidian", "filled"); L.cmd(f"execute in {d} run fill 0 {y} 0 20 {y+20} 0 nether_portal[axis=x] strict", "filled")
    L.warm(4); stats(L, "empty", 100)
    for rate in (5, 20, 50, 100):
        L.cmd(f"execute in the_nether positioned 0.5 4 0.5 run lab portal {rate} 20", "labportal"); L.sprint(200)
        ms = stats(L, f"{rate} mobs per tick through a portal", 100, waiting=L.count("@e[type=zombified_piglin]"))
        if ms > 150: break
    L.profile("top", ms); L.cmd("lab portal 0 20", "labportal"); L.stop()
def portalblocks(mode, cpus):
    # random ticks of portal blocks in the overworld, which spawn piglins; removed at once
    L = lab("portalblocks", mode, cpus); L.force(-48, 47); L.cmd("difficulty hard"); L.cmd("gamerule spawn_monsters true"); L.cmd("lab discard true", "labdiscard")
    L.cmd("execute positioned 0 -20 0 run lab bots 1 0 0", "labbots"); L.warm(4); stats(L, "empty", 200)
    for i in range(4):
        L.cmd(f"fill -48 {-59+i*5} -48 47 {-56+i*5} 47 nether_portal[axis=x] strict", "filled")
        L.cmd(f"fill -48 {-55+i*5} -48 47 {-55+i*5} 47 obsidian strict", "filled"); L.sprint(60)
        ms = stats(L, f"{96*96*4*(i+1)} portal blocks", 200)
    L.profile("top", ms); L.stop()
def players(mode, cpus):
    # all in one place, so everyone is sent everyone's movement; at 20 ticks per second because packets are encoded beside the tick
    L = lab("players", mode, cpus); L.cmd("gamerule spawn_mobs false"); stats(L, "empty", 100, False)
    for n in (10, 25, 50, 100, 150, 200):
        L.cmd(f"execute positioned 8 -60 8 run lab bots {n} 24 0.2", "labbots"); time.sleep(12)
        ms = stats(L, f"{n} players together", 200, False, connected=int(L.cmd("lab connected", r"labconnected (\d+)").group(1)))
        if ms > 60: break
    L.profile_live("top"); L.stop()
def spread(mode, cpus):
    # players far apart, without and with mob spawning; every mob is removed at once, so the attempts never stop
    L = lab("spread", mode, cpus); L.cmd("difficulty hard"); L.cmd("time set midnight"); L.cmd("lab discard true", "labdiscard")
    for n in (5, 10, 20, 40):
        L.cmd(f"execute positioned 0 -60 0 run lab bots {n} 1500 0.2", "labbots"); time.sleep(15)
        for on in ("false", "true"):
            L.cmd(f"gamerule spawn_mobs {on}"); time.sleep(3)
            ms = stats(L, f"{n} players apart, spawning {on}", 200, False)
        if ms > 60: break
    L.profile_live("top"); L.stop()
def explore(mode, cpus, land="normal", counts=(1, 3, 6, 12)):
    # normal terrain that was never visited, 1.5 blocks per tick is elytra speed
    for n in counts:
        L = lab(f"explore{land}{n}", mode, cpus, props={"level-type": "minecraft\\\\:"+land}); L.cmd("gamerule spawn_mobs false")
        L.cmd(f"execute positioned 0 200 0 run lab bots {n} 0 1.5", "labbots"); time.sleep(10)
        ms = stats(L, f"{n} players flying over new {land} land", 400, False)
        if n > 1: L.profile_live("top")
        L.stop()
        if ms > 60: break
JOBS = dict(farm=farm, farmslow=lambda m, c: farm(m, c, (2, 5), (600, 1800)), farmfast=lambda m, c: farm(m, c, (20,), (600, 1800)), portals=portals, portalblocks=portalblocks, players=players, spread=spread, explore=explore, explore3=lambda m, c: explore(m, c, counts=(3,)), exploreflat=lambda m, c: explore(m, c, "flat"))
if __name__=="__main__": JOBS[sys.argv[1]](sys.argv[2], sys.argv[3] if len(sys.argv)>3 else None)
