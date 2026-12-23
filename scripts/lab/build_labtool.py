"""Builds labtool.jar into $MC_LAB. Needs scripts/build.py run once."""
import sys; sys.path.insert(0, __file__.rsplit("/", 1)[0]); from lab import *
import tomllib, build_dashboard as bd
pack = tomllib.loads((R/"modpack.toml").read_text()); pack["scripts"] = {"version": "0"}
print(bd.build(pack, R/".cache", LAB/"labtool.jar", "scripts/lab/labtool"))
