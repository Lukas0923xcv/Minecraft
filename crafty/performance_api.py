"""API of the Performance tab (add-on for Crafty Controller 4)."""

import asyncio
import os
import time

from app.classes.models.server_permissions import EnumPermissionsServer
from app.classes.shared import performance_monitor
from app.classes.web.base_api_handler import BaseApiHandler

# hours shown: seconds per point. The mod writes a line every 10 seconds, so
# with less than 20 a late line would look like a gap.
RANGES = {1: 20, 6: 60, 24: 240, 168: 1680}

KEEP_BACKUPS = 14
BACKUP_TIME = "04:00"


def planned_backups(schedules):
    """IDs of the backup jobs that have a schedule."""
    return {
        str(item.action_id)
        for item in schedules
        if item.enabled and item.command == "backup_server"
    }


class PerformanceHandler(BaseApiHandler):
    def fail(self, status, error, text):
        self.finish_json(status, {"status": "error", "error": error, "error_data": text})

    def access(self, server_id):
        """Return (watch, permissions), or None after sending an error."""
        auth_data = self.authenticate_user()
        if not auth_data:
            return None
        permissions = []
        if server_id in [str(server["server_id"]) for server in auth_data[0]]:
            mask = self.controller.server_perms.get_lowest_api_perm_mask(
                self.controller.server_perms.get_user_permissions_mask(
                    auth_data[4]["user_id"], server_id
                ),
                auth_data[5],
            )
            permissions = self.controller.server_perms.get_permissions(mask)
        if EnumPermissionsServer.LOGS not in permissions:
            self.fail(403, "NOT_AUTHORIZED", "You need the Logs permission.")
            return None
        if performance_monitor.monitor is None:
            self.fail(503, "STARTING", "Crafty is still starting. Try again in a moment.")
            return None
        watch = performance_monitor.monitor.watch(server_id)
        if watch is None:
            self.fail(404, "NO_MOD", "This server does not have the dashboard mod.")
            return None
        return watch, permissions


class PerformanceHistory(PerformanceHandler):
    async def get(self, server_id):
        if self.access(server_id) is None:
            return
        hours = self.get_query_argument("hours", "1")
        step = RANGES.get(int(hours)) if hours.isdecimal() else None
        if step is None:
            self.fail(400, "BAD_RANGE", f"hours must be one of {list(RANGES)}.")
            return
        server = self.controller.servers.get_server_instance_by_id(server_id)
        now = time.time()
        # In a thread: a week is 60,000 lines and Crafty should not stand still.
        data = await asyncio.to_thread(
            performance_monitor.series,
            server.settings["path"],
            now - int(hours) * 3600,
            now,
            step,
        )
        data["cores"] = os.cpu_count()
        self.finish_json(200, {"status": "ok", "data": data})


class PerformanceStatus(PerformanceHandler):
    def get(self, server_id):
        found = self.access(server_id)
        if found is None:
            return
        watch, permissions = found
        data = {"warnings": list(watch.state["warnings"]), "backups": None}
        if EnumPermissionsServer.BACKUP in permissions:
            management = self.controller.management
            schedules = management.get_schedules_by_server(server_id)
            planned = planned_backups(schedules)
            jobs = management.get_backups_by_server(server_id, True)
            data["backups"] = [
                {
                    **watch.state["backups"].get(str(job.backup_id), {}),
                    "id": str(job.backup_id),
                    "name": job.backup_name,
                    "default": job.default,
                    "keep": job.max_backups,
                    "scheduled": str(job.backup_id) in planned,
                }
                for job in jobs
            ]
            data["can_schedule"] = EnumPermissionsServer.SCHEDULE in permissions
            data["plan"] = {
                "keep": KEEP_BACKUPS,
                "time": BACKUP_TIME,
                "zone": str(self.tasks_manager.tz),
            }
        self.finish_json(200, {"status": "ok", "data": data})


class PerformanceSeen(PerformanceHandler):
    def post(self, server_id):
        found = self.access(server_id)
        if found is None:
            return
        found[0].mark_seen()
        self.finish_json(200, {"status": "ok"})


class PerformanceDailyBackup(PerformanceHandler):
    async def post(self, server_id):
        found = self.access(server_id)
        if found is None:
            return
        if not {EnumPermissionsServer.BACKUP, EnumPermissionsServer.SCHEDULE} <= set(found[1]):
            self.fail(403, "NOT_AUTHORIZED", "You need the Backup and Schedule permissions.")
            return
        # In a thread, which has its own database connection. Crafty's pages for editing
        # a backup leave a query open on the shared one, and until Python cleans that up,
        # every write on it can fail with "database is locked" (Crafty 4.11.2, Python 3.14).
        problem = await asyncio.to_thread(self.set_up, server_id)
        if problem:
            self.fail(409, "NOT_POSSIBLE", problem)
            return
        self.controller.management.add_to_audit_log(
            self.authenticate_user()[4]["user_id"],
            "Set up daily backups",
            server_id,
            self.get_remote_ip(),
        )
        self.finish_json(200, {"status": "ok"})

    def set_up(self, server_id):
        """Give the default backup job a schedule. Returns what is in the way, or None."""
        management = self.controller.management
        jobs = [
            job
            for job in management.get_backups_by_server(server_id, True)
            if job.default and job.backup_type == "zip_vault"
        ]
        if not jobs:
            return "This server has no default zip backup."
        job_id = str(jobs[0].backup_id)
        if job_id in planned_backups(management.get_schedules_by_server(server_id)):
            return "The default backup already has a schedule."
        management.update_backup_config(
            job_id,
            {
                "max_backups": KEEP_BACKUPS,
                # Without its own saving the server changes no file during the copy.
                "before": "save-off\nsave-all flush",
                "after": "save-on",
            },
        )
        self.tasks_manager.schedule_job(
            {
                "server_id": server_id,
                "name": "Daily backup",
                "enabled": True,
                "action": "backup",
                "action_id": job_id,
                "interval": 1,
                "interval_type": "days",
                "start_time": BACKUP_TIME,
                "command": "backup_server",
                "one_time": False,
                "cron_string": "",
                "parent": None,
                "delay": 0,
            }
        )
        return None


ROUTES = [
    (r"/api/v2/servers/([a-z0-9-]+)/performance/?", PerformanceHistory),
    (r"/api/v2/servers/([a-z0-9-]+)/performance/status/?", PerformanceStatus),
    (r"/api/v2/servers/([a-z0-9-]+)/performance/seen/?", PerformanceSeen),
    (r"/api/v2/servers/([a-z0-9-]+)/performance/daily_backup/?", PerformanceDailyBackup),
]
