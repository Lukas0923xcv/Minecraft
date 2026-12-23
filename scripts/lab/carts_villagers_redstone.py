import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0]); from entities_hoppers import *
def clearall(L, sel=None):
    if sel: L.cmd(f"kill {sel}", "(?i)killed|no entity")
def carts(mode, cpus):
    kinds={"minecart":"minecart","chestcart":"chest_minecart","hopcart":"hopper_minecart"}
    fs={}
    for k,e in kinds.items():
        fs.update({f"{k}{i}":[f"summon {e} {random.randint(0,63)+.5} -59.9375 {random.randint(0,63)+.5}" for _ in range(500)] for i in range(V)})
    fs.update({f"pile{i}":["summon chest_minecart 5.5 -59.9375 -4.5"]*50 for i in range(V)})
    L=Lab("carts",mode,"3G",cpus,fs); L.force(-32,79); L.cmd("fill 0 -60 0 63 -60 63 rail","filled"); L.measure("empty")
    for k,e in kinds.items():
        ramp(L,k,[500,2000,5000],500,f"{e} spread on rails",f"@e[type={e}]",prof=False); 
        if k=="hopcart": L.profile("hopcart",L.rows[-1]["ms"])
        clearall(L,f"@e[type={e}]")
    L.cmd("setblock 5 -60 -5 rail"); L.cmd("fill 3 -60 -7 7 -58 -3 glass outline","filled"); 
    ramp(L,"pile",[50,200,500,1000],50,"chest minecarts in one block","@e[type=chest_minecart]"); L.stop()
def villagers(mode, cpus):
    # trading hall: each villager in its own 1x1 cell with a job block in front, 3x2 blocks per cell
    n=0; fs={}; cells=[(x,z) for x in range(-45,45,3) for z in range(-45,45,2)]
    random.shuffle(cells)
    for i in range(0,1300,100):
        t=[]
        for x,z in cells[i:i+100]:
            t+=[f"fill {x-1} -60 {z-1} {x+1} -58 {z+1} stone keep", f"fill {x} -60 {z} {x} -59 {z} air", f"setblock {x+1} -60 {z} lectern", f"setblock {x+1} -59 {z} air",
                f'summon villager {x+.5} -60 {z+.5} {{VillagerData:{{profession:"minecraft:librarian",level:5,type:"minecraft:plains"}},Xp:250}}']
        fs[f"add{i//100}"]=t
    L=Lab("villagers",mode,"3G",cpus,fs); L.force(-48,63); L.measure("empty")
    ramp(L,"add",[100,300,600,1000,1300],100,"trading hall villagers","@e[type=villager]",setup_ticks=300,n=200); L.stop()
def PAIR(x,z): return [f"setblock {x} -60 {z} observer[facing=east]", f"setblock {x+1} -60 {z} observer[facing=west]"]
def redstone(mode, cpus):
    L=Lab("redstone",mode,"3G",cpus); L.force(-48,47); L.measure("empty")
    def obs(rows):  # pairs of observers watching each other: 2-tick clocks
        for z in rows:
            L.cmd(f"fill -48 -60 {z} 47 -60 {z} observer[facing=east]","filled")
            for x in range(-47,48,2): L.cmd(f"setblock {x} -60 {z} observer[facing=west]","(?i)changed")
    # one unit, then clone
    def clone_up(unit_cmds, w, d, units, label, tag, check=None):
        nx=96//w
        for c in unit_cmds(-48,-48): L.cmd(c)
        time.sleep(.5); 
        total=0
        for lv in units:
            while total<lv:
                x=-48+(total%nx)*w; z=-48+(total//nx)*d
                if total: 
                    for c in unit_cmds(x,z): L.cmd(c)
                total+=1
            time.sleep(1); 
            if lv==units[0]: L.warm(6)
            ms=L.measure(f"{label} {lv}",100,60)
            if ms>120: break
        L.profile(tag,ms)
        L.cmd("fill -48 -61 -48 47 -58 47 air strict","filled"); L.cmd("fill -48 -61 -48 47 -61 47 stone strict","filled"); L.cmd("kill @e[type=item]","(?i)killed|no ent"); L.sprint(20)
    L.cmd("fill -48 -61 -48 47 -61 47 stone strict","filled")
    clone_up(PAIR,4,2,[200,600,1150],"observer clocks","observer")
    # repeater clock: ring of 2 repeaters (delay 1) and 4 dust, started by a pulse
    def rep(x,z): return [f"setblock {x} -60 {z} redstone_wire",f"setblock {x+2} -60 {z} redstone_wire",f"setblock {x} -60 {z+1} redstone_wire",f"setblock {x+2} -60 {z+1} redstone_wire",
        f"setblock {x+1} -60 {z} repeater[facing=west,delay=2]",f"setblock {x+1} -60 {z+1} repeater[facing=east,delay=2,powered=true]"]
    clone_up(rep,4,3,[100,400,768],"repeater clocks (4 dust)","repeater")
    # 1 observer clock driving 12 dust in a line
    def dust(x,z): return [f"setblock {x+i} -60 {z} redstone_wire" for i in range(2,14)]+PAIR(x,z)
    clone_up(dust,16,2,[50,150,288],"clocks with a 12 dust line","dust")
    def pist(x,z): return [f"setblock {x+2} -60 {z} sticky_piston[facing=east]", f"setblock {x+3} -60 {z} stone"]+PAIR(x,z)
    clone_up(pist,6,2,[50,200,700],"clocks with a piston","piston")
    L.stop()
def sorters(mode,cpus):
    def layer(y):
        t=[f"fill -48 {y-2} -48 47 {y-2} 47 barrel",f"fill -48 {y-1} -48 47 {y-1} 47 stone"]
        fl=",".join(f'{{Slot:{i}b,id:"minecraft:stick",count:1,components:{{"minecraft:custom_name":"f"}}}}' for i in range(1,5))
        for z in range(-48,46,3):
            # locked hopper, filter hopper over it, items streaming over the top, comparator reading the filter
            t+=[f"fill -48 {y-1} {z} 47 {y-1} {z} hopper[enabled=false]",f"fill -48 {y-1} {z+1} 47 {y-1} {z+1} redstone_block",
                f'fill -48 {y} {z} 47 {y} {z} hopper[facing=down]{{Items:[{{Slot:0b,id:"minecraft:gold_nugget",count:41}},{fl}]}}',
                f"fill -48 {y} {z+1} 47 {y} {z+1} comparator[facing=north]"]
            t+=[f'setblock {xx} {y+1} {z} hopper[facing={d}]{{Items:[{{Slot:0b,id:"minecraft:rotten_flesh",count:32}}]}}'
                for x in range(-48,48,2) for d,xx in (("east",x),("west",x+1))]
        return t
    L=Lab("sorters",mode,"3G",cpus,{f"layer{i}":layer(-58+i*8) for i in range(3)}); L.force(-48,47); L.measure("empty")
    for i in range(3):
        L.cmd(f"function lab:layer{i}","(?i)executed|function",120)
        if i==0: L.warm(5)
        ms=L.measure(f"sorter slices, items streaming {32*96*(i+1)}",100,60)
    L.profile("top",ms); L.stop()
def overhead(mode, cpus):
    # a fixed amount of redstone and moving hoppers, to compare modes; two readings each
    pairs=[(x,z) for z in range(-48,-10,2) for x in range(-48,46,4)][:400]
    reps=[(x,z) for z in range(0,48,3) for x in range(-48,46,4)][:300]
    def rep(x,z): return [f"setblock {x} -60 {z} redstone_wire",f"setblock {x+2} -60 {z} redstone_wire",f"setblock {x} -60 {z+1} redstone_wire",f"setblock {x+2} -60 {z+1} redstone_wire",
        f"setblock {x+1} -60 {z} repeater[facing=west,delay=2]",f"setblock {x+1} -60 {z+1} repeater[facing=east,delay=2,powered=true]"]
    item='{Items:[{Slot:0b,id:"minecraft:gold_nugget",count:32}]}'
    hop=[f"fill {x+d} -40 -48 {x+d} -40 47 hopper[facing={f}]{item}" for x in range(-48,48,2) for d,f in ((0,"east"),(1,"west"))]
    L=Lab("overhead",mode,"3G",cpus,{"obs":[c for p in pairs for c in PAIR(*p)],"rep":[c for p in reps for c in rep(*p)],"hop":hop}); L.force(-48,47); L.warm(3)
    for f,label,clear in (("rep","300 repeater clocks","-48 -60 0 47 -60 47"),("obs","400 observer clocks","-48 -60 -48 47 -60 -10"),("hop","9216 hoppers passing items","-48 -40 -48 47 -40 47")):
        L.cmd(f"function lab:{f}","(?i)executed|function",60); time.sleep(.5); L.warm(6)
        a=L.sprint(150); b=L.sprint(150); L.rows.append({"load":label,"ms":min(a,b),"other":max(a,b)}); L.log(label,f"{a:.1f} {b:.1f} ms"); L.profile(f,a,5)
        L.cmd(f"fill {clear} air strict","(?i)filled"); L.sprint(20)
    L.stop()
JOBS.update(overhead=overhead,sorters=sorters,carts=carts,villagers=villagers,redstone=redstone)
if __name__=="__main__": JOBS[sys.argv[1]](sys.argv[2], sys.argv[3] if len(sys.argv)>3 else None)
