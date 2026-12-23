#!/usr/bin/env python3
"""Tests for the Crafty add-on in crafty/, without a Minecraft server.

    python scripts/test_crafty.py [--crafty CHECKOUT]

CHECKOUT is a clean clone of Crafty Controller. Without it the installer is not tested.
"""

import json
import random
import struct
import subprocess
import sys
import tempfile
import time
import unittest
import zipfile
import zlib
from datetime import datetime, timezone
from pathlib import Path
from unittest import mock

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "crafty"))
import apply_scripts_tab as installer  # noqa: E402
import check_backup  # noqa: E402
import performance_monitor as perf  # noqa: E402

CRAFTY = None
REGION = "world/dimensions/minecraft/overworld/region/r.0.0.mca"
NBT = b"\x0a\x00\x00"


def region(chunks=6):
    """A region file with chunks 0..n-1, two sectors each."""
    header = bytearray(8192)
    body = b""
    noise = random.Random(1)
    for slot in range(chunks):
        struct.pack_into(">I", header, slot * 4, (2 + slot * 2) << 8 | 2)
        nbt = NBT + check_backup.X_POS + struct.pack(">i", slot) + check_backup.Z_POS + struct.pack(">i", 0)
        data = zlib.compress(nbt + noise.randbytes(5000))
        body += (struct.pack(">IB", len(data) + 1, 2) + data).ljust(8192, b"\0")
    return bytes(header) + body


class BackupTest(unittest.TestCase):
    def check(self, change=None, damage=None):
        files = {"server.properties": b"level-name=world\n", "world/level.dat": NBT, REGION: region()}
        if change:
            change(files)
        with tempfile.TemporaryDirectory() as folder:
            file = Path(folder, "backup.zip")
            with zipfile.ZipFile(file, "w") as archive:
                for name, data in files.items():
                    archive.writestr(name, data)
            if damage:
                file.write_bytes(damage(file.read_bytes()))
            return check_backup.check(file)

    def test_good(self):
        result = self.check()
        self.assertTrue(result["ok"], result)
        self.assertEqual(result["chunks"], 6)

    def test_damage(self):
        def patch(offset, data):
            def change(files):
                old = files[REGION]
                files[REGION] = old[:offset] + data + old[offset + len(data):]
            return change

        def cut(name, size):
            return lambda files: files.update({name: files[name][:size]})

        first = 2 * 4096
        cases = {
            "overwritten chunk": (patch(first + 1000, b"x" * 300), "can't be decompressed"),
            "chunk without its end": (patch(first + 4096, bytes(4096)), "can't be decompressed"),
            "cut region file": (cut(REGION, 5 * 4096), "outside the file"),
            "region without chunks": (cut(REGION, 5000), "is cut off"),
            "swapped chunks": (patch(0, region()[4:8] + region()[0:4]), "holds another chunk"),
            "overlapping chunks": (patch(4, region()[0:4]), "holds another chunk"),
            "missing level.dat": (lambda files: files.pop("world/level.dat"), "there is no world"),
            "empty level.dat": (cut("world/level.dat", 0), "can't be read"),
            "missing settings": (lambda files: files.pop("server.properties"), "server.properties is missing"),
            "world without chunks": (lambda files: files.pop(REGION), "no chunks"),
        }
        for title, (change, expected) in cases.items():
            with self.subTest(title):
                result = self.check(change)
                self.assertFalse(result["ok"])
                self.assertIn(expected, " ".join(result["problems"]))

    def test_damaged_zip(self):
        self.assertIn("can't be opened", self.check(damage=lambda data: data[: len(data) // 2])["problems"][0])
        flipped = lambda data: data[:20000] + bytes([data[20000] ^ 1]) + data[20001:]
        self.assertIn("damaged in the zip", " ".join(self.check(damage=flipped)["problems"]))


class HistoryTest(unittest.TestCase):
    HEADER = "time,tps,mspt,mspt_max,cpu,cpu_host,heap_used,heap_max,mobs,entities,chunks,players,test"

    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.server = Path(self.temp.name)
        self.history = self.server / "perfdash" / "history"
        self.history.mkdir(parents=True)

    def write(self, start, end, tps="20.00", suffix="", header=HEADER, extra=""):
        for at in range(start, end, 10):
            day = datetime.fromtimestamp(at, timezone.utc).strftime("%Y-%m-%d")
            file = self.history / f"{day}{suffix}.csv"
            if not file.exists():
                file.write_text(header + "\n")
            with open(file, "a") as out:
                out.write(f"{at},{tps},5,9,50,10,1000,6144,80,90,900,1,0{extra}\n")

    def test_reads_exactly_the_range(self):
        midnight = 1_798_070_400  # 2026-12-24 00:00 UTC
        self.write(midnight - 9000, midnight + 9000)
        for since, until in ((midnight - 50, midnight + 50), (midnight + 4000, midnight + 5000), (0, 2 * midnight)):
            times = [row["time"] for row in perf.read_history(self.server, since, until)]
            expected = [t for t in range(midnight - 9000, midnight + 9000, 10) if since <= t <= until]
            self.assertEqual(times, expected)

    def test_new_columns_and_broken_lines(self):
        noon = 1_798_113_600
        self.write(noon, noon + 100)
        self.write(noon + 100, noon + 200, suffix="-2", header=self.HEADER + ",new", extra=",7")
        with open(next(self.history.glob("*-24.csv")), "a") as out:
            out.write("1798113")
        rows = list(perf.read_history(self.server, noon, noon + 500))
        self.assertEqual(len(rows), 20)
        self.assertEqual(rows[-1]["new"], 7)

    def test_series_shows_gaps(self):
        noon = 1_798_113_600
        self.write(noon, noon + 100)
        self.write(noon + 200, noon + 300, tps="")
        data = perf.series(self.server, noon, noon + 299, 20)
        self.assertEqual(data["tps"], [20.0] * 5 + [None] * 10)
        self.assertEqual(data["mobs"], [80] * 5 + [None] * 5 + [80] * 5)


def rows(now, seconds, **values):
    values = {"tps": 20, "heap_used": 1000, "heap_max": 6000, "test": 0, **values}
    return [{"time": now - age, **values} for age in range(seconds - 10, -1, -10)]


class RuleTest(unittest.TestCase):
    NOW = 1_800_000_000

    def test_tps(self):
        now = self.NOW
        self.assertTrue(perf.low_tps(rows(now, 300, tps=9), now))
        self.assertIs(perf.low_tps(rows(now, 300), now), False)
        self.assertIs(perf.low_tps(rows(now, 300, tps=None), now), False)
        self.assertIsNone(perf.low_tps(rows(now, 60, tps=9), now))  # just started
        self.assertIsNone(perf.low_tps(rows(now, 300, tps=9, test=1), now))
        after_test = rows(now - 200, 100, test=1) + rows(now, 200, tps=9)
        self.assertIsNone(perf.low_tps(after_test, now))

    def test_heap(self):
        now = self.NOW
        full = rows(now, 300, heap_used=5900)
        self.assertTrue(perf.heap_full(full, now))
        full[10]["heap_used"] = 2000  # a garbage collection freed memory
        self.assertIs(perf.heap_full(full, now), False)


class WatchTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.file = Path(self.temp.name, "performance", "server.json")
        self.popups = []
        self.watch = perf.Watch(self.file, self.popups.append)

    def test_popups_pause_between_repeats(self):
        for now in (10_000, 10_010, 10_020):
            self.watch.set("tps", True, "low", "fine", now)
        self.assertEqual(self.popups, ["low"])
        self.watch.set("tps", None, "low", "fine", 10_030)
        self.assertIsNone(self.watch.active("tps")["end"])
        self.watch.set("tps", False, "low", "fine", 10_040)
        self.watch.set("tps", True, "low", "fine", 10_050)  # again, within the hour
        self.watch.set("tps", False, "low", "fine", 10_060)
        self.assertEqual(self.popups, ["low", "fine"])
        self.watch.set("tps", True, "low", "fine", 13_600)
        self.assertEqual(self.popups, ["low", "fine", "low"])
        self.assertEqual(len(self.watch.state["warnings"]), 3)

    def test_mark_and_reload(self):
        self.assertFalse(self.watch.marked())
        self.watch.set("crash", True, "crashed", "", time.time())
        self.watch.set("crash", False, "", "", time.time())
        self.assertTrue(perf.Watch(self.file, print).marked())
        self.watch.mark_seen()
        self.assertFalse(perf.Watch(self.file, print).marked())

    def test_crash(self):
        def look(code):
            process = mock.Mock(poll=lambda: code)
            self.watch.look(time.time(), self.temp.name, process, "0, 143")

        for code in (0, 0, 143, 143, 1):
            look(code)
        self.assertEqual(self.popups, [])  # normal ends, and a single look
        look(1)
        self.assertEqual(self.popups, ["The server crashed (exit code 1)"])
        look(None)
        self.assertEqual(self.popups[1:], ["The server is running again"])

    def test_backups(self):
        folder = Path(self.temp.name, "backups")
        folder.mkdir()
        job = {"id": "1", "name": "Daily", "folder": str(folder), "zip": True, "busy": False, "error": None}

        def look(**change):
            self.watch.look_at_backups(time.time(), self.temp.name, [{**job, **change}])
            return self.watch.state["backups"]["1"]

        self.assertIsNone(look()["check"])
        (folder / "a.zip").write_bytes(b"not a zip")
        self.assertIsNone(look(busy=True)["check"])
        self.assertFalse(look()["check"]["ok"])
        self.assertIn("a.zip has problems", self.popups[-1])
        report = json.loads(Path(self.temp.name, "perfdash", "backup-check.json").read_text())
        self.assertEqual(report[0]["check"]["file"], "a.zip")
        look(error="disk full")
        self.assertTrue(self.watch.marked())


class InstallerTest(unittest.TestCase):
    def setUp(self):
        if CRAFTY is None:
            self.skipTest("no --crafty")
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.crafty = Path(self.temp.name, "crafty")
        self.git("clone", "-q", "--shared", str(CRAFTY), str(self.crafty), cwd=None)

    def git(self, *args, cwd=""):
        done = subprocess.run(
            ["git", *args], cwd=self.crafty if cwd == "" else cwd,
            capture_output=True, text=True, check=True,
        )
        return done.stdout

    def snapshot(self):
        return {
            str(path.relative_to(self.crafty)): path.read_bytes()
            for path in self.crafty.rglob("*")
            if path.is_file() and ".git" not in path.relative_to(self.crafty).parts
        }

    def test_install_again_and_remove(self):
        self.assertEqual(set(installer.apply(self.crafty).values()), {None})
        first = self.snapshot()
        for name, data in first.items():
            if name.endswith(".py"):
                compile(data, name, "exec")
        installer.apply(self.crafty)
        self.assertEqual(self.snapshot(), first)
        installer.apply(self.crafty, remove=True)
        self.assertEqual(self.git("status", "--porcelain"), "")

    def test_each_tab_survives_without_the_other(self):
        # one file that only this tab changes, or an anchor only it uses
        broken = {
            "Performance tab": ("app/classes/shared/tasks.py", "Launching realtime thread"),
            "Scripts tab": (installer.PANEL, '    "files": EnumPermissionsServer.FILES,'),
        }
        for title, (name, text) in broken.items():
            with self.subTest(title):
                self.git("checkout", "-q", ".")
                self.git("clean", "-qfd")
                path = self.crafty / name
                changed = path.read_text().replace(text, text.upper())
                path.write_text(changed)
                result = installer.apply(self.crafty)
                self.assertIsInstance(result.pop(title), ValueError)
                self.assertEqual(set(result.values()), {None})
                for target in installer.FEATURES[title]["files"].values():
                    self.assertFalse((self.crafty / target).exists())


if __name__ == "__main__":
    if "--crafty" in sys.argv:
        at = sys.argv.index("--crafty")
        CRAFTY = Path(sys.argv[at + 1]).resolve()
        del sys.argv[at : at + 2]
    unittest.main()
