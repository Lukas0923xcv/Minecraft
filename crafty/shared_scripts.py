"""API for scripts that show up on several servers (Scripts tab add-on).

A shared script is one file in app/config/shared_scripts, which Crafty updates
leave alone. Scripts for a single server stay in that server's own folder and
use Crafty's file API.
"""

import json
import os
import re
import tempfile
from pathlib import Path

from jsonschema import ValidationError, validate

from app.classes.models.server_permissions import EnumPermissionsServer
from app.classes.web.base_api_handler import BaseApiHandler

NAME = re.compile(r"[A-Za-z0-9_][A-Za-z0-9_ .-]{0,99}")

SCHEMA = {
    "type": "object",
    "properties": {
        "contents": {"type": "string", "maxLength": 256 * 1024},
        "all": {"type": "boolean"},
        "servers": {"type": "array", "items": {"type": "string"}},
        "overwrite": {"type": "boolean"},
    },
    "required": ["contents", "all", "servers"],
    "additionalProperties": False,
}


class SharedScripts(BaseApiHandler):
    def fail(self, status, error, text):
        self.finish_json(status, {"status": "error", "error": error, "error_data": text})

    @property
    def folder(self):
        return Path(self.controller.project_root, "app", "config", "shared_scripts")

    def load(self, name):
        try:
            return json.loads((self.folder / f"{name}.json").read_text("utf-8"))
        except FileNotFoundError:
            return None

    def usable_servers(self, auth_data):
        """Servers where the user may both store files and send commands."""
        usable = []
        for server in auth_data[0]:
            server_id = str(server["server_id"])
            mask = self.controller.server_perms.get_lowest_api_perm_mask(
                self.controller.server_perms.get_user_permissions_mask(
                    auth_data[4]["user_id"], server_id
                ),
                auth_data[5],
            )
            permissions = self.controller.server_perms.get_permissions(mask)
            if (
                EnumPermissionsServer.FILES in permissions
                and EnumPermissionsServer.COMMANDS in permissions
            ):
                usable.append(server_id)
        return usable

    def access(self, server_id):
        """Return (superuser, usable servers), or None after sending an error."""
        auth_data = self.authenticate_user()
        if not auth_data:
            return None
        usable = self.usable_servers(auth_data)
        if server_id not in usable:
            self.fail(403, "NOT_AUTHORIZED", "You need the Files and Commands permissions.")
            return None
        return auth_data[3], usable

    def may_change(self, script, superuser, usable):
        """Someone else may run this script later, with more rights than its
        author. Changing it therefore needs access to every server it is on.
        """
        if superuser:
            return True
        return not script["all"] and set(script["servers"]) <= set(usable)

    @staticmethod
    def is_on(script, server_id):
        return script["all"] or server_id in script["servers"]


class SharedScriptList(SharedScripts):
    def get(self, server_id):
        access = self.access(server_id)
        if access is None:
            return
        superuser, usable = access
        scripts = []
        for path in sorted(self.folder.glob("*.json"), key=lambda p: p.name.casefold()):
            script = json.loads(path.read_text("utf-8"))
            if not self.is_on(script, server_id):
                continue
            can_edit = self.may_change(script, superuser, usable)
            scripts.append(
                {
                    "name": path.name.removesuffix(".json"),
                    "all": script["all"],
                    "servers": (
                        [s for s in script["servers"] if s in usable] if can_edit else []
                    ),
                    "can_edit": can_edit,
                }
            )
        names = self.controller.servers.get_server_friendly_name
        self.finish_json(
            200,
            {
                "status": "ok",
                "data": {
                    "scripts": scripts,
                    "servers": [{"id": s, "name": names(s)} for s in usable],
                    "can_share_all": superuser,
                },
            },
        )


class SharedScript(SharedScripts):
    def prepare_script(self, server_id, name):
        access = self.access(server_id)
        if access is None:
            return None
        if not NAME.fullmatch(name):
            self.fail(400, "BAD_NAME", "This name is not allowed.")
            return None
        return (*access, self.load(name))

    def get(self, server_id, name):
        found = self.prepare_script(server_id, name)
        if found is None:
            return
        script = found[2]
        if script is None or not self.is_on(script, server_id):
            self.fail(404, "NOT_FOUND", f"{name} does not exist.")
            return
        self.finish_json(200, {"status": "ok", "data": {"content": script["contents"]}})

    def put(self, server_id, name):
        found = self.prepare_script(server_id, name)
        if found is None:
            return
        superuser, usable, old = found
        try:
            data = json.loads(self.request.body)
            validate(data, SCHEMA)
        except (ValueError, ValidationError) as why:
            self.fail(400, "INVALID_JSON", str(why).splitlines()[0])
            return
        new = {
            "contents": data["contents"],
            "all": data["all"],
            "servers": [] if data["all"] else sorted(set(data["servers"])),
        }
        if not new["all"] and not new["servers"]:
            self.fail(400, "NO_SERVER", "Select at least one server.")
            return
        if not set(new["servers"]) <= set(usable) or not self.may_change(
            new, superuser, usable
        ):
            self.fail(403, "NOT_AUTHORIZED", "You can't share scripts with these servers.")
            return
        if old is not None:
            if not self.may_change(old, superuser, usable):
                self.fail(
                    403,
                    "NOT_AUTHORIZED",
                    f"{name} is already used on servers you have no access to. Pick another name.",
                )
                return
            if not data.get("overwrite"):
                self.fail(409, "EXISTS", f"A shared script {name} already exists.")
                return
        self.folder.mkdir(exist_ok=True)
        handle, temp = tempfile.mkstemp(dir=self.folder)
        with os.fdopen(handle, "w", encoding="utf-8") as file:
            json.dump(new, file, indent=1, ensure_ascii=False)
        os.replace(temp, self.folder / f"{name}.json")
        self.log(server_id, f"Saved shared script {name}")
        self.finish_json(200, {"status": "ok"})

    def delete(self, server_id, name):
        found = self.prepare_script(server_id, name)
        if found is None:
            return
        superuser, usable, old = found
        if old is None:
            self.fail(404, "NOT_FOUND", f"{name} does not exist.")
            return
        if not self.may_change(old, superuser, usable):
            self.fail(403, "NOT_AUTHORIZED", f"You can't delete {name}.")
            return
        (self.folder / f"{name}.json").unlink()
        self.log(server_id, f"Deleted shared script {name}")
        self.finish_json(200, {"status": "ok"})

    def log(self, server_id, text):
        user_id = self.authenticate_user()[4]["user_id"]
        self.controller.management.add_to_audit_log(
            user_id, text, server_id, self.get_remote_ip()
        )


ROUTES = [
    (r"/api/v2/servers/([a-z0-9-]+)/shared_scripts/?", SharedScriptList),
    (r"/api/v2/servers/([a-z0-9-]+)/shared_scripts/([^/]+)", SharedScript),
]
