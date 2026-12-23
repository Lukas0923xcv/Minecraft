"""Watches the servers for the Performance tab (add-on for Crafty Controller 4).

The dashboard mod writes one CSV line every 10 seconds into perfdash/history in
the server folder. This reads them: a slice for the graphs, and the last minutes
for the warnings. It also checks every new zip backup with check_backup.py, which
runs as its own process with low priority. Servers without the mod are left alone.
"""

import csv
import json
import logging
import os
import re
import shutil
import subprocess
import sys
import tempfile
import threading
import time
from datetime import datetime, timezone
from pathlib import Path

logger = logging.getLogger(__name__)

CHECKER = Path(__file__).with_name("check_backup.py")
HISTORY_FILE = re.compile(r"(\d{4}-\d{2}-\d{2})(?:-(\d+))?\.csv")
DAY = 86400
INTERVAL = 10  # seconds between two looks, and between two lines of the mod

LOW_TPS = 15
TPS_SECONDS = 120
HEAP_SHARE = 0.9
HEAP_SECONDS = 300
MEMORY_SHARE = 0.05
QUIET_SECONDS = 120  # after a load test
REPEAT_SECONDS = 3600
MAX_WARNINGS = 200

AVERAGE = ("tps", "mspt", "cpu", "cpu_host", "heap_used")
HIGHEST = ("mspt_max", "heap_max", "mobs", "entities", "chunks", "players", "test")


# ---------------------------------------------------------------- history file


def has_mod(server_path):
    folder = Path(server_path)
    return (folder / "perfdash" / "history").is_dir() or any(
        folder.glob("mods/perfdash-*.jar")
    )


def start_offset(file, since):
    """Byte position shortly before the first line that is not older than since.

    A day has 8,640 lines, so this looks at a few of them instead of all.
    """
    low, high = 0, file.seek(0, os.SEEK_END)
    while high - low > 4096:
        middle = (low + high) // 2
        file.seek(middle)
        file.readline()
        line = file.readline()
        try:
            older = float(line.split(b",", 1)[0]) < since
        except ValueError:
            older = False  # a line that was cut off: start earlier, never later
        if older:
            low = middle
        else:
            high = middle
    return low


def read_history(server_path, since, until):
    """Yield the lines between two times as dicts; None stands for an empty value."""
    folder = Path(server_path) / "perfdash" / "history"
    files = []
    for path in folder.glob("*.csv"):
        name = HISTORY_FILE.fullmatch(path.name)
        if not name:
            continue
        day = datetime.fromisoformat(name[1]).replace(tzinfo=timezone.utc).timestamp()
        if day + DAY > since and day <= until:
            files.append((day, int(name[2] or 1), path))
    for _, _, path in sorted(files):
        try:
            with open(path, "rb") as file:
                columns = file.readline().decode("utf-8", "replace").strip().split(",")
                if "time" not in columns:
                    continue
                file.seek(start_offset(file, since))
                file.readline()  # the header, or the rest of a line
                lines = (line.decode("utf-8", "replace") for line in file)
                for values in csv.reader(lines):
                    if len(values) != len(columns):
                        continue
                    try:
                        row = {
                            name: float(value) if value else None
                            for name, value in zip(columns, values)
                        }
                    except ValueError:
                        continue
                    if row["time"] is not None and since <= row["time"] <= until:
                        yield row
        except OSError as why:
            logger.warning(f"Performance tab: can't read {path}: {why}")


def series(server_path, since, until, step):
    """The history in steps of some seconds, as one list per column.

    A step without any line is None in every column, so the graphs show a gap.
    """
    first = int(since // step)
    count = int(until // step) - first + 1
    steps = [None] * count
    for row in read_history(server_path, first * step, until):
        slot = int(row["time"] // step) - first
        if steps[slot] is None:
            steps[slot] = []
        steps[slot].append(row)
    result = {name: [] for name in ("time", "tps_min", *AVERAGE, *HIGHEST)}
    for slot, rows in enumerate(steps):
        result["time"].append((first + slot) * step)
        for name in (*AVERAGE, *HIGHEST, "tps_min"):
            column = "tps" if name == "tps_min" else name
            values = [row[column] for row in rows or () if row.get(column) is not None]
            if not values:
                value = None
            elif name in AVERAGE:
                value = round(sum(values) / len(values), 2)
            else:
                value = min(values) if name == "tps_min" else max(values)
            result[name].append(value)
    return result


# ------------------------------------------------------------------- the rules
# Each returns True (bad), False (fine) or None (can't tell, so nothing changes).


def in_load_test(rows, now):
    return any(
        row.get("test") and row["time"] > now - TPS_SECONDS - QUIET_SECONDS for row in rows
    )


def enough(rows, seconds):
    """Are there lines for most of this time? Right after a start there are not."""
    return len(rows) >= seconds / INTERVAL * 0.8


def low_tps(rows, now):
    recent = [row for row in rows if row["time"] > now - TPS_SECONDS]
    if in_load_test(rows, now) or not enough(recent, TPS_SECONDS):
        return None
    values = [row["tps"] for row in recent if row.get("tps") is not None]
    if not values:
        return False  # paused, nobody is online
    if not enough(values, TPS_SECONDS):
        return None
    if all(value < LOW_TPS for value in values):
        return True
    return False if all(value >= LOW_TPS for value in values) else None


def heap_full(rows, now):
    recent = [
        row
        for row in rows
        if row["time"] > now - HEAP_SECONDS and row.get("heap_used") and row.get("heap_max")
    ]
    if in_load_test(rows, now) or not enough(recent, HEAP_SECONDS):
        return None
    # The lowest value counts: just before a garbage collection it is always high.
    return min(row["heap_used"] / row["heap_max"] for row in recent) > HEAP_SHARE


def free_memory():
    """Share of the machine's memory that is still available, None if unknown."""
    try:
        text = Path("/proc/meminfo").read_text("ascii")
        values = dict(re.findall(r"^(\w+):\s+(\d+)", text, re.MULTILINE))
        return int(values["MemAvailable"]) / int(values["MemTotal"])
    except (OSError, KeyError, ValueError):
        return None


# ------------------------------------------------------- warnings of one server


class Watch:
    """Warnings and backup results of one server, kept in a file in app/config."""

    def __init__(self, file, notify):
        self.file = file
        self.notify = notify
        self.lock = threading.Lock()
        self.dead_looks = 0
        self.memory_low_since = None
        self.last_popup = {}
        self.state = {"warnings": [], "seen": 0, "backups": {}}
        try:
            self.state.update(json.loads(file.read_text("utf-8")))
        except FileNotFoundError:
            pass
        except (OSError, ValueError) as why:
            logger.warning(f"Performance tab: starting with an empty {file}: {why}")

    def save(self):
        self.file.parent.mkdir(exist_ok=True)
        write_json(self.file, self.state)

    def active(self, kind):
        for entry in self.state["warnings"]:
            if entry["kind"] == kind and entry["end"] is None:
                return entry
        return None

    def set(self, kind, bad, text, over, now):
        """Start or end a warning. Without a text for its end it ends silently."""
        if bad is None:
            return
        with self.lock:
            entry = self.active(kind)
            message = None
            if bad:
                if entry is None:
                    entry = {"kind": kind, "start": int(now), "end": None, "text": text}
                    self.state["warnings"].insert(0, entry)
                    del self.state["warnings"][MAX_WARNINGS:]
                    self.save()
                if now - self.last_popup.get(kind, 0) >= REPEAT_SECONDS:
                    self.last_popup[kind] = now
                    message = entry["text"]
            elif entry is not None:
                entry["end"] = int(now)
                self.save()
                if over and self.last_popup.get(kind, 0) >= entry["start"]:
                    message = over
        if message:
            self.notify(message)

    def marked(self):
        """Should the tab carry a mark: a warning is on, or nobody has seen it yet?"""
        return any(
            entry["end"] is None or entry["start"] > self.state["seen"]
            for entry in self.state["warnings"]
        )

    def mark_seen(self):
        with self.lock:
            self.state["seen"] = int(time.time())
            self.save()

    def look(self, now, server_path, process, ignored_exits):
        code = process.poll() if process is not None else None
        running = process is not None and code is None
        rows = list(read_history(server_path, now - HEAP_SECONDS, now)) if running else []
        self.look_at_crash(now, server_path, process, code, ignored_exits)
        if not running:
            self.set("tps", False, "", "", now)
            self.set("heap", False, "", "", now)
        else:
            self.set(
                "tps",
                low_tps(rows, now),
                f"TPS below {LOW_TPS} for {TPS_SECONDS // 60} minutes",
                f"TPS is back above {LOW_TPS}",
                now,
            )
            self.set(
                "heap",
                heap_full(rows, now),
                f"Java memory more than {HEAP_SHARE:.0%} full for {HEAP_SECONDS // 60} minutes",
                "Java memory has room again",
                now,
            )
        self.look_at_memory(now, free_memory(), in_load_test(rows, now))

    def look_at_crash(self, now, server_path, process, code, ignored_exits):
        if process is None:
            self.dead_looks = 0
            self.set("crash", False, "", "", now)  # Crafty has cleaned up
        elif code is None:
            self.dead_looks = 0
            self.set("crash", False, "", "The server is running again", now)
        elif str(code) not in [part.strip() for part in str(ignored_exits).split(",")]:
            # Crafty needs a moment to notice a normal stop, so look twice.
            self.dead_looks += 1
            if self.dead_looks >= 2:
                text = f"The server crashed (exit code {code})"
                before = read_history(server_path, now - HEAP_SECONDS, now)
                if any(row.get("test") for row in before):
                    text += " during a load test"
                self.set("crash", True, text, "", now)

    def look_at_memory(self, now, free, testing):
        if free is None or testing:
            self.memory_low_since = None
        elif free >= MEMORY_SHARE:
            self.memory_low_since = None
            self.set("memory", False, "", "The machine has free memory again", now)
        else:
            self.memory_low_since = self.memory_low_since or now
            if now - self.memory_low_since >= TPS_SECONDS:
                text = f"The machine has less than {MEMORY_SHARE:.0%} memory left"
                self.set("memory", True, text, "", now)

    # ---------------------------------------------------------------- backups

    def look_at_backups(self, now, server_path, jobs):
        """jobs: one dict per backup job with id, name, folder, zip, busy and error."""
        with self.lock:
            gone = set(self.state["backups"]) - {job["id"] for job in jobs}
            for job_id in gone:
                del self.state["backups"][job_id]
        for job_id in gone:
            self.set(f"backup {job_id}", False, "", "", now)
        for job in jobs:
            old = self.state["backups"].get(job["id"], {})
            new = {"name": job["name"], "zip": job["zip"], "error": job["error"]}
            check = old.get("check")
            if job["zip"]:
                files = sorted(
                    (path.stat().st_mtime, path.stat().st_size, path)
                    for path in Path(job["folder"]).glob("*.zip")
                )
                new["count"] = len(files)
                new["bytes"] = sum(size for _, size, _ in files)
                if files and not job["busy"]:
                    changed, _, newest = files[-1]
                    if check is None or check["file"] != newest.name:
                        check = check_backup(newest)
                        check["made"] = int(changed)
                if not files:
                    check = None
                new["check"] = check
            try:
                new["free_gib"] = shutil.disk_usage(job["folder"]).free >> 30
            except OSError:
                pass
            if new != old:
                with self.lock:
                    self.state["backups"][job["id"]] = new
                    self.save()
                self.write_report(server_path)
            problem = None
            if job["error"] is not None:
                problem = f"Backup \"{job['name']}\" failed: {job['error'] or 'no reason given'}"
            elif check and not check["ok"]:
                problem = f"Backup {check['file']} has problems: {check['problems'][0]}"
            if not job["busy"]:
                self.set(
                    f"backup {job['id']}",
                    bool(problem),
                    problem,
                    f"Backup \"{job['name']}\" is fine again",
                    now,
                )

    def write_report(self, server_path):
        """A copy in the server folder, for people who only see that folder."""
        try:
            folder = Path(server_path) / "perfdash"
            folder.mkdir(exist_ok=True)
            write_json(
                folder / "backup-check.json", list(self.state["backups"].values())
            )
        except OSError as why:
            logger.warning(f"Performance tab: can't write the backup report: {why}")


def write_json(file, data):
    handle, temp = tempfile.mkstemp(dir=file.parent)
    with os.fdopen(handle, "w", encoding="utf-8") as out:
        json.dump(data, out, indent=1, ensure_ascii=False)
    os.chmod(temp, 0o644)
    os.replace(temp, file)


def check_backup(file):
    command = [sys.executable, str(CHECKER), str(file), "--json"]
    for tool in (["ionice", "-c3"], ["nice", "-n", "19"]):
        if shutil.which(tool[0]):
            command = tool + command
    try:
        done = subprocess.run(
            command, capture_output=True, text=True, timeout=3600, check=False
        )
        return json.loads(done.stdout)
    except (OSError, ValueError, subprocess.TimeoutExpired) as why:
        logger.warning(f"Performance tab: the check of {file} did not finish: {why}")
        return {
            "file": file.name,
            "ok": False,
            "checked": int(time.time()),
            "problem_count": 1,
            "problems": ["the check did not finish"],
        }


# ---------------------------------------------------------- connection to Crafty


class Monitor:
    def __init__(self, controller):
        self.controller = controller
        self.folder = Path(controller.project_root, "app", "config", "performance")
        self.watches = {}
        self.lock = threading.Lock()

    def watch(self, server_id):
        """The Watch of a server, or None if it does not have the mod."""
        server = self.controller.servers.get_server_instance_by_id(server_id)
        if not has_mod(server.settings["path"]):
            return None
        with self.lock:
            if server_id not in self.watches:

                def notify(text):
                    from app.classes.shared.websocket_manager import WebSocketManager

                    WebSocketManager().broadcast_to_server_users(
                        server_id, "notification", f"{server.settings['server_name']}: {text}"
                    )

                self.watches[server_id] = Watch(self.folder / f"{server_id}.json", notify)
            return self.watches[server_id]

    def servers(self):
        for entry in list(self.controller.servers.servers_list):
            server_id = str(entry["server_id"])
            try:
                watch = self.watch(server_id)
                if watch:
                    yield watch, entry["server_obj"]
            except Exception:  # pylint: disable=broad-except
                logger.exception(f"Performance tab: skipping server {server_id}")

    @staticmethod
    def jobs(server):
        from app.classes.models.management import HelpersManagement

        jobs = []
        for job in HelpersManagement.get_backups_by_server(server.server_id, True):
            status = json.loads(job.status)
            jobs.append(
                {
                    "id": str(job.backup_id),
                    "name": job.backup_name,
                    "folder": os.path.join(job.backup_location, str(job.backup_id)),
                    "zip": job.backup_type == "zip_vault",
                    "busy": server.check_backup_by_id(job.backup_id),
                    "error": status["message"] if status["status"] == "Failed" else None,
                }
            )
        return jobs

    def run(self, look, pause):
        while True:
            for watch, server in self.servers():
                try:
                    look(watch, server)
                except Exception:  # pylint: disable=broad-except
                    logger.exception(f"Performance tab: can't watch {server.server_id}")
            time.sleep(pause)

    def look(self, watch, server):
        watch.look(
            time.time(),
            server.settings["path"],
            server.process,
            server.settings["ignored_exits"],
        )

    def look_at_backups(self, watch, server):
        watch.look_at_backups(time.time(), server.settings["path"], self.jobs(server))


monitor = None  # pylint: disable=invalid-name


def start(controller):
    global monitor  # pylint: disable=global-statement
    monitor = Monitor(controller)
    # Two threads: a big backup takes a while to check, warnings must not wait for it.
    for look, pause in ((monitor.look, INTERVAL), (monitor.look_at_backups, 30)):
        threading.Thread(
            target=monitor.run, args=(look, pause), daemon=True, name="performance_monitor"
        ).start()


def tab(server_id):
    """For the tab list: None hides the tab, True puts a mark on it."""
    watch = monitor.watch(str(server_id)) if monitor else None
    return watch.marked() if watch else None
