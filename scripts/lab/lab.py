"""Measuring harness: starts a local copy of the built pack in a flat world and ramps a load. See README.md."""
import sys, re, os, time, math, shutil, json, tempfile, signal, atexit
from pathlib import Path
R = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(R/"scripts"))
import smoke_test as st
JAVA = os.environ.get("JAVA_BIN", "java")
LAB = Path(os.environ.get("MC_LAB", "/tmp/mc-lab")); BASE = LAB/"base"; OUT = LAB/"out"; OUT.mkdir(parents=True, exist_ok=True)
SPEED = "async,c2me,scalablelux,lithium,ferritecore,vmp,mobcrowd,dropindex"
MODES = {"pack": "", "vanilla": SPEED, "nolith": "lithium", "noasync": "async,mobcrowd", "nodrops": "dropindex", "itemmerge": "",
         "noc2me": "c2me", "novmp": "vmp", "nocrowd": "mobcrowd", "nolux": "scalablelux", "noferrite": "ferritecore", "onlyasync": SPEED.replace("async,", ""),
         "onlylith": SPEED.replace("lithium,", ""), "onlyc2me": SPEED.replace("c2me,", "")}
# the whole experimental group is off by default, so the option alone does nothing; block_caching stays off
ITEMMERGE = "\nmixin.experimental=true\nmixin.experimental.entity.block_caching=false\nmixin.experimental.entity.item_entity_merging=true\n"

def flags(heap):
    return [f for f in st.jvm_flags(heap) if "AlwaysPreTouch" not in f]

# timeout sends SIGTERM to Python only; without this the Java process would keep running
signal.signal(signal.SIGTERM, lambda *a: sys.exit(143))

class Lab:
    def __init__(self, name, mode="pack", heap="4G", cpus=None, funcs=None, props=None, jvm=(), extra=None, tool=False, dims=None):
        self.name, self.mode = name, mode
        self.dir = LAB/"run"/f"{name}-{mode}"
        shutil.rmtree(self.dir, ignore_errors=True)
        shutil.copytree(BASE, self.dir)
        if mode == "itemmerge": (self.dir/"config/lithium.properties").open("a").write(ITEMMERGE)
        for n, t in (extra or {}).items(): (self.dir/n).write_text(t)
        p = self.dir/"server.properties"
        self.port = st.free_port()
        for k, v in {"server-port": str(self.port), "pause-when-empty-seconds": "-1", "level-type": "minecraft\\\\:flat",
                     "level-seed": "42", "max-tick-time": "-1", "online-mode": "false", "white-list": "false",
                     "enforce-secure-profile": "false", "spawn-protection": "0", "max-players": "300", **(props or {})}.items():
            st.set_property(p, k, v)
        d = self.dir/"world/datapacks/lab"; f = d/"data/lab/function"; f.mkdir(parents=True)
        (d/"pack.mcmeta").write_text(json.dumps({"pack": {"description": "lab", "min_format": [121, 0], "max_format": [121, 0]}}))
        for n, t in (funcs or {}).items(): (f/f"{n}.mcfunction").write_text("\n".join(t)+"\n")
        for n, t in (dims or {}).items():
            g = d/"data/minecraft/dimension"; g.mkdir(parents=True, exist_ok=True); (g/f"{n}.json").write_text(json.dumps(t))
        if tool: shutil.copy(LAB/"labtool.jar", self.dir/"mods")
        cmd = (["taskset", "-c", cpus] if cpus else []) + [JAVA] + flags(heap) + list(jvm)
        if MODES[mode]: cmd.append("-Dfabric.debug.disableModIds="+MODES[mode])
        import contextlib, io
        self.s = st.Server(cmd+["-jar", "server.jar", "--nogui"], self.dir, OUT/f"{name}-{mode}.log")
        atexit.register(lambda: self.s.proc.poll() is None and self.s.proc.kill())
        self.s.send = lambda c: (self.s.proc.stdin.write(c+"\n"), self.s.proc.stdin.flush())
        if not self.s.wait_for(r"Done \(", 200): raise SystemExit(f"{name}-{mode} no start")
        for c in ("gamerule spawn_mobs false", "gamerule advance_time false", "gamerule advance_weather false",
                  "gamerule max_command_sequence_length 10000000", "gamerule max_entity_cramming 0", "gamerule max_block_modifications 2000000",
                  "time set noon"): self.s.send(c)
        self.rows = []
    def cmd(self, c, expect=None, t=300):
        if expect is None: self.s.send(c); return None
        m = self.s.command(c, expect, t)
        if not m: self.log(f"NO ANSWER: {c}")
        return m
    def log(self, *a): print(f"[{self.name}/{self.mode}]", *a, flush=True)
    def force(self, a=-48, b=63):
        self.cmd(f"forceload add {a} {a} {b} {b}", r"(?i)force"); time.sleep(3)
    def count(self, sel):
        m = self.cmd(f"execute if entity {sel}", r"Test passed.*?(\d+)|Test (passed|failed)", 60)
        return int(m.group(1)) if m and m.group(1) else (1 if m and m.group(2)=="passed" else 0)
    def sprint(self, n):
        m = self.cmd(f"tick sprint {n}", r"Sprint completed with ([\d.,]+) ticks per second, or ([\d.,]+) ms per tick", 600)
        return float(m.group(2).replace(",", "")) if m else float("nan")
    def warm(self, secs=8):
        t = time.time()
        while time.time()-t < secs: self.sprint(100)
    def measure(self, label, n=100, warm=60, **kw):
        self.sprint(warm); ms = self.sprint(n)
        self.rows.append({"load": label, "ms": ms, **kw}); self.log(label, f"{ms:.1f} ms", kw or ""); return ms
    def profile(self, tag, ms, secs=8):
        mark = len(self.s.lines)
        self.s.send(f"dashboard profile {secs}"); time.sleep(.5)
        self.s.send(f"tick sprint {max(20, int((secs+1)*1000/max(ms,.05)))}")
        ok = self.s.wait_for(r"Profile (written|failed)", 90, mark)
        self.s.wait_for(r"Sprint completed", 200, mark)
        if ok: shutil.copy(self.dir/"config/perfdash-profile.txt", OUT/f"{self.name}-{self.mode}-{tag}.txt")
    def profile_live(self, tag, secs=8):
        mark = len(self.s.lines); self.s.send(f"dashboard profile {secs}")
        if self.s.wait_for(r"Profile (written|failed)", 60, mark): shutil.copy(self.dir/"config/perfdash-profile.txt", OUT/f"{self.name}-{self.mode}-{tag}.txt")
    def spark(self, tag, ms, secs=10):
        self.cmd("spark profiler start --thread *", r"(?i)profiler is now|started|running", 30)
        self.sprint(max(20, int(secs*1000/max(ms,.05))))
        m = self.cmd("spark profiler stop --save-to-file", r"(?i)\S+\.sparkprofile|error|fail", 60); self.log("spark", m and m.group(0))
        for f in self.dir.rglob("*.sparkprofile"): shutil.copy(f, OUT/f"{self.name}-{self.mode}-{tag}.sparkprofile")
    def stop(self):
        self.s.send("tick unfreeze"); self.s.send("stop")
        try: self.s.proc.wait(60)
        except Exception: self.s.proc.kill()
        bad = [l for l in self.s.lines if re.search(r"/(ERROR|FATAL)\]|Exception", l)][:5]
        if bad: self.log("ERRORS", bad)
        (OUT/f"{self.name}-{self.mode}.json").write_text(json.dumps(self.rows))
        shutil.rmtree(self.dir, ignore_errors=True)
