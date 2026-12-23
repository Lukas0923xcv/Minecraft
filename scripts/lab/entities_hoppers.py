import random, sys
sys.path.insert(0, __file__.rsplit("/", 1)[0]); from lab import *
random.seed(1)
def pos(size=11, y=-59.5): return f"{random.uniform(.3,size-.3):.3f} {y+random.random()*.5:.3f} {random.uniform(.3,size-.3):.3f}"
def cage(L, size=11, floor="stone"):
    L.cmd(f"fill -1 -61 -1 {size} -50 {size} minecraft:glass hollow", r"(?i)filled")
    L.cmd(f"fill 0 -61 0 {size-1} -61 {size-1} minecraft:{floor}", r"(?i)filled|No blocks")
V=30
def variants(gen, name="add", n=1000): return {f"{name}{i}": [gen() for _ in range(n)] for i in range(V)}
def ramp(L, fn, levels, chunk, label, sel=None, limit=120, prof=True, n=60, setup_ticks=60, reset=None):
    """levels: cumulative totals; fn is a function that adds `chunk`"""
    have = 0; last = None
    for i, lv in enumerate(levels):
        while have < lv: L.cmd(f"function lab:{fn}{have//chunk%V}", r"(?i)executed|function", 120); have += chunk
        if i == 0: L.warm(8)
        ms = L.measure(f"{label} {lv}", n, setup_ticks, **({"alive": L.count(sel)} if sel else {})); last = ms
        if ms > limit: break
    if prof: L.profile("top", last)
    return last

def item(id, n=1, extra=""): return f'{{Item:{{id:"minecraft:{id}",count:{n}{extra}}},PickupDelay:0s}}'
def swords(mode, cpus):
    L = Lab("swords", mode, "3G", cpus, variants(lambda: f"summon item {pos()} {item('golden_sword')}"))
    L.force(-16, 31); cage(L); L.measure("empty")
    ramp(L, "add", [1000,3000,6000,10000,20000,30000], 1000, "swords 11x11", "@e[type=item]"); L.stop()
def swordsflow(mode, cpus):
    # items pushed by flowing water never come to rest
    L = Lab("swordswater", mode, "3G", cpus, variants(lambda: f"summon item {random.uniform(.3,39):.2f} -58.5 {random.uniform(.3,39):.2f} {item('golden_sword')}"))
    L.force(-16, 63); L.cmd("fill -1 -61 -1 40 -50 40 minecraft:glass hollow", "filled")
    for x in range(0,40,8): L.cmd(f"fill {x} -60 0 {x} -60 39 water", "filled")
    L.sprint(200); L.measure("empty")
    ramp(L, "add", [1000,3000,6000,10000,20000], 1000, "swords in water 40x40", "@e[type=item]"); L.stop()
def partial(mode, cpus):
    # stacks that are too full to merge with each other but not full: every one searches again and again
    L = Lab("partial", mode, "3G", cpus, variants(lambda: f"summon item {pos()} {item('gold_nugget',random.randint(33,63))}"))
    L.force(-16, 31); cage(L); L.measure("empty")
    ramp(L, "add", [1000,3000,6000,10000,20000], 1000, "nugget stacks 33-63 11x11", "@e[type=item]"); L.stop()
def xp(mode, cpus):
    L = Lab("xp", mode, "3G", cpus, {**variants(lambda: f"summon experience_orb {pos()} {{Value:{random.choice([1,1,3])}s}}"), **variants(lambda: f"summon experience_orb {pos()} {{Value:{random.randint(1,2000)}s}}", "addw")})
    L.force(-16, 31); cage(L); L.measure("empty")
    ramp(L, "add", [1000,5000,10000,20000], 1000, "xp orbs value 1/3", "@e[type=experience_orb]", prof=False)
    L.cmd("kill @e[type=experience_orb]", "(?i)killed|no entity")
    ramp(L, "addw", [1000,3000,6000,10000,20000], 1000, "xp orbs all different", "@e[type=experience_orb]"); L.stop()
def hoppers(mode, cpus):
    L = Lab("hoppers", mode, "3G", cpus); L.force(-48, 47); S=96
    L.measure("empty"); L.warm(4)
    def grid(label, build, clear=True, prof=None, per=S*S, layers=(1,2,4)):
        done=0
        for lay in layers:
            while done<lay:
                y=-58+done*3; build(y); done+=1
            if lay==layers[0]: L.warm(5)
            ms=L.measure(f"{label} {per*lay}", 80, 40)
            if ms>120: break
        if prof: L.profile(prof, ms)
        for i in range(done): L.cmd(f"fill -48 {-58+i*3-1} -48 47 {-58+i*3+1} 47 air strict", "(?i)filled|No blocks")
        L.cmd("kill @e[type=item]", "(?i)killed|no entity")
    f=lambda y,b,x0=-48,x1=47: L.cmd(f"fill {x0} {y} -48 {x1} {y} 47 {b}", "(?i)filled")
    grid("empty hoppers", lambda y: f(y,"hopper"), prof="empty")
    def under(y): f(y,"hopper"); f(y+1,"stone")
    grid("empty hoppers, block on top", under)
    def chest(y): f(y,"hopper"); f(y+1,"barrel")
    grid("empty hoppers under empty barrel", chest)
    def loop(y):
        for x in range(-48,48,2):
            L.cmd(f'fill {x} {y} -48 {x} {y} 47 hopper[facing=east]{{Items:[{{Slot:0b,id:"minecraft:gold_nugget",count:32}}]}}', "filled")
            L.cmd(f'fill {x+1} {y} -48 {x+1} {y} 47 hopper[facing=west]{{Items:[{{Slot:0b,id:"minecraft:gold_nugget",count:32}}]}}', "filled")
    grid("hoppers passing items", loop, prof="moving")
    def blocked(y):
        its=",".join(f'{{Slot:{i}b,id:"minecraft:golden_sword",count:1}}' for i in range(5))
        f(y,f"hopper{{Items:[{its}]}}"); f(y-1,"barrel{Items:["+",".join(f'{{Slot:{i}b,id:"minecraft:golden_sword",count:1}}' for i in range(27))+"]}")
    grid("full hoppers on full barrels", blocked, prof="blocked")
    L.stop()
JOBS={"swords":swords,"water":swordsflow,"partial":partial,"xp":xp,"hoppers":hoppers}
if __name__=="__main__": JOBS[sys.argv[1]](sys.argv[2], sys.argv[3] if len(sys.argv)>3 else None)
