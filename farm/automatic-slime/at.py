import sys,re,os,random,time
import auto
from srv import S
d,N,cyc=sys.argv[1],int(sys.argv[2]),int(sys.argv[3]); X,Y,Z=100,56,100
s=S(d,"server.jar"); auto.build()
a=lambda x,y,z:f"{X+x} {Y+y} {Z+z}"
def inv(p):
    l=s.c(f"data get block {a(*p)} Items")[-1]; r={}
    for i,c in re.findall(r'id: "minecraft:(\w+)", count: (\d+)',l)+[(j,k) for k,j in re.findall(r'count: (\d+), .{0,20}id: "minecraft:(\w+)"',l)]: r[i]=r.get(i,0)+int(c)
    return r
def n(sel):
    m=re.search(r'Count: (\d+)',s.c(f"execute if entity @e[{sel}]")[-1]); return int(m[1]) if m else 0
s.c("gamerule advance_time false","gamerule spawn_mobs false","forceload add 70 80 130 130","time set 6000")
bad=[l for l in s.c("tick freeze",*auto.commands(X,Y,Z),"tick unfreeze") if not re.search("Changed the block|Replaced|Summoned|frozen|normally",l)]
s.sprint(60); s.c(*auto.fill(X,Y,Z)); print("bad",bad[:10],flush=True)
random.seed(1)
for q in range(N//100): s.c(*[f"summon chicken {X-6+.5} {Y+17.05} {Z+.5} {{Tags:[lay],EggLayTime:{random.randint(1,9000)}}}" for _ in range(100)])
s.c("save-all flush")

AL=[q for q,b in list(auto.B.items()) if b.split("[")[0] in ("hopper","dropper","dispenser","crafter","chest","brewing_stand","barrel")]
def rpt(t):
    al={}
    i=len(s.L)
    for l in s.c(*[f"data get block {a(*p)} Items" for p in AL]):
        for m in re.findall(r"\{(?:[^{}]|\{(?:[^{}]|\{[^{}]*\})*\})*\}",l):
            g=re.search(r'id: "minecraft:(\w+)"',m); c=re.search(r"count: (\d+)",m)
            if g: 
                k=(re.search(r'potion: "minecraft:(\w+)"',m) or [0,""])[1]; k=k+("_splash" if "splash" in g[1] else "") if k else g[1]; al[k]=al.get(k,0)+int(c[1])
    print(t,"lay",n("tag=lay"),"chicks",n("type=chicken,tag=!lay"),"slimes",n("type=slime"),"out",n("type=slime")-n(f"type=slime,x={X-2},y={Y+2},z={Z-2},dx=4,dy=3,dz=4"),"items",n("type=item"),"tot",al.get("slime_ball",0)+9*al.get("slime_block",0),al,flush=True)
if __name__=="__main__":
    t0=time.time(); step=int(os.environ.get("STEP",2400)); t=0
    while t<cyc*4800:
        s.sprint(step); t+=step; rpt(t)
        if time.time()-t0>float(os.environ.get("LIM",140)): break
    print("wall",time.time()-t0); s.stop()
