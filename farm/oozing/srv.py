import subprocess, threading, time, re, os, shutil
J="/usr/lib/jvm/java-25-openjdk-amd64/bin/java"
class S:
    def __init__(s, d, jar, props="", world=True):
        s.d=d; os.makedirs(d,exist_ok=True); open(d+"/eula.txt","w").write("eula=true\n")
        if world: shutil.rmtree(d+"/world",ignore_errors=True)
        shutil.copytree(os.environ.get("PACK","/tmp/w/pack"),d+"/world/datapacks/iron",dirs_exist_ok=True)
        gs='{"biome":"minecraft:desert","lakes":false,"features":false,"structure_overrides":[],"layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:stone","height":3},{"block":"minecraft:sandstone","height":116}]}'
        open(d+"/server.properties","w").write(f"level-type=minecraft\\:flat\ngenerator-settings={gs}\nonline-mode=false\npause-when-empty-seconds=-1\nmax-tick-time=-1\ndifficulty=easy\nserver-port={25600+os.getpid()%500}\nsimulation-distance=8\nview-distance=8\nspawn-protection=0\n"+props)
        s.L=[]; env=dict(os.environ); env.pop("JAVA_TOOL_OPTIONS",None)
        s.p=subprocess.Popen([J,"-Xmx2500M","-jar",jar,"nogui"],cwd=d,stdin=-1,stdout=-1,stderr=-2,text=True,env=env)
        threading.Thread(target=s.rd,daemon=True).start(); s.wait("Done (",240)
    def rd(s):
        for l in s.p.stdout: s.L.append(l.rstrip())
    def wait(s,t,to=60,frm=0):
        e=time.time()+to
        while time.time()<e:
            for l in s.L[frm:]:
                if t in l: return l
            if s.p.poll() is not None: raise SystemExit("\n".join(s.L[-30:]))
            time.sleep(.05)
        raise SystemExit("timeout "+t+"\n"+"\n".join(s.L[-20:]))
    n=0
    def c(s,*cmds):
        i=len(s.L); S.n+=1; m=f"mark{S.n}"
        for x in cmds: s.p.stdin.write(x+"\n")
        s.p.stdin.write(f"say {m}\n"); s.p.stdin.flush(); s.wait(m,120,i)
        return [re.sub(r"^\[.*?\]: ","",l) for l in s.L[i:] if m not in l]
    def sprint(s,t):
        i=len(s.L); s.c(f"tick sprint {t}"); s.wait("Sprint completed",600,i)
    def iron(s,X,Y,Z):
        tot={}
        ps=[f"{X+14} {Y+y} {Z+z}" for y in (20,18,16,14) for z in (12,13)]
        ps+=[f"{X+x} {Y+20} {Z+z}" for x in (6,7,8,20,21,22) for z in (12,13,14)]+[f"{X+x} {Y+20} {Z+13}" for x in (9,10,11,12,13,15,16,17,18,19)]+[f"{X+14} {Y+y} {Z+13}" for y in (19,17,15)]
        for l in s.c(*[f"data get block {p} Items" for p in ps]):
            for k in ("iron_ingot","poppy"):
                for m in re.finditer(r"\{[^{}]*\}",l):
                    if k in m[0]: tot[k]=tot.get(k,0)+int(re.search(r"count: (\d+)",m[0])[1])
        return tot
    def stop(s):
        s.p.stdin.write("stop\n"); s.p.stdin.flush(); s.p.wait(60)
