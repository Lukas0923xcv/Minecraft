import zipfile, shutil, sys
sys.path.insert(0, str(__import__("pathlib").Path(__file__).resolve().parent)); from lab import *
shutil.rmtree(BASE, ignore_errors=True)
zipfile.ZipFile(R/"dist/minecraft-server-26.3-dev.zip").extractall(BASE)
(BASE/"eula.txt").write_text("eula=true\n")
v = BASE/".fabric/server/26.3-server.jar"; v.parent.mkdir(parents=True); shutil.copy(R/".cache/minecraft-server-26.3.jar", v)
s = st.Server([JAVA]+flags("3G")+["-jar","server.jar","--nogui"], BASE, OUT/"base.log")
print(bool(s.wait_for(r"Done \(", 280))); s.command("spark profiler info", r"⚡|spark", 10); s.send("stop"); s.proc.wait(60)
shutil.rmtree(BASE/"world", ignore_errors=True); shutil.rmtree(BASE/"logs", ignore_errors=True)
