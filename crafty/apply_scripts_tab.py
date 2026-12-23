#!/usr/bin/env python3
"""Add the Scripts tab to a Crafty Controller 4 checkout, or remove it.

Runs before every start of crafty.service, because a Crafty update resets the
checkout and drops the tab. Either every file is changed or none.
"""

import argparse
import os
import sys
import tempfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
# file next to this script: where it goes in Crafty
NEW_FILES = {
    "server_scripts.html": "app/frontend/templates/panel/server_scripts.html",
    "shared_scripts.py": "app/classes/web/routes/api/servers/server/shared_scripts.py",
}

LINK = (
    "/panel/server_detail?id={{ data['server_stats']['server_id']['server_id'] }}"
    "&subpage=scripts"
)
ALLOWED = (
    "{% if data['permissions']['Commands'] in data['user_permissions'] "
    "and data['permissions']['Files'] in data['user_permissions'] %}"
)
ACTIVE = "{% if data['active_link'] == 'scripts' %}active{% end %}"
ICON = '<i class="ph-bold ph-scroll"></i>'
LOGS_COMMENT = "<!--Bedrock servers don't have logs"

DESKTOP_TAB = f"""{ALLOWED}
    <li class="nav-item term-nav-item">
        <a class="nav-link {ACTIVE}" href="{LINK}" role="tab" aria-selected="false">
            {ICON}Scripts</a>
    </li>
    {{% end %}}
    """
MOBILE_TAB = f"""{ALLOWED}
            <a class="dropdown-item {ACTIVE}" href="{LINK}" role="tab" aria-selected="false">{ICON} Scripts</a>
            {{% end %}}
            """

# Guarded: a failed import would keep all of Crafty from starting.
API_IMPORT = """try:
    from app.classes.web.routes.api.servers.server.shared_scripts import (
        ROUTES as SHARED_SCRIPT_ROUTES,
    )
except Exception:  # pylint: disable=broad-except
    SHARED_SCRIPT_ROUTES = []
"""
API_ROUTES = """        *[(path, handler, handler_args) for path, handler in SHARED_SCRIPT_ROUTES],
"""

FILES_PERM = '    "files": EnumPermissionsServer.FILES,\n'

# file: pairs of (text to insert, text it goes in front of)
INSERTS = {
    "app/classes/web/panel_handler.py": [
        ('    "scripts": EnumPermissionsServer.COMMANDS,\n', FILES_PERM),
    ],
    "app/classes/web/routes/api/api_handlers.py": [
        (
            API_IMPORT,
            "from app.classes.web.routes.api.servers.server.stdin import",
        ),
        (
            API_ROUTES,
            '        (\n            r"/api/v2/servers/([a-z0-9-]+)/stdin/?",\n',
        ),
    ],
    "app/frontend/templates/panel/parts/server_controls_list.html": [
        (DESKTOP_TAB, LOGS_COMMENT),
    ],
    "app/frontend/templates/panel/parts/m_server_controls_list.html": [
        (MOBILE_TAB, LOGS_COMMENT),
    ],
}


def write(path, text):
    """Replace a file in one step and keep its mode and owner."""
    handle, temp = tempfile.mkstemp(dir=path.parent)
    try:
        with os.fdopen(handle, "w", encoding="utf-8", newline="") as file:
            file.write(text)
        old = path if path.exists() else path.parent
        os.chmod(temp, path.stat().st_mode & 0o777 if path.exists() else 0o644)
        if os.geteuid() == 0:
            os.chown(temp, old.stat().st_uid, old.stat().st_gid)
        os.replace(temp, path)
    except BaseException:
        os.unlink(temp)
        raise


def plan(crafty, remove):
    changes = {}
    for name, inserts in INSERTS.items():
        path = crafty / name
        with open(path, encoding="utf-8", newline="") as file:
            text = file.read()
        new = text
        for insert, anchor in inserts:
            new = new.replace(insert, "")
            if remove:
                continue
            if new.count(anchor) != 1:
                raise ValueError(
                    f"{name} has changed, this Crafty version is not supported"
                )
            new = new.replace(anchor, insert + anchor)
        if path.suffix == ".py":
            compile(new, name, "exec")
        if new != text:
            changes[path] = new
    return changes


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("crafty", type=Path, help="the crafty-4 folder")
    parser.add_argument("--remove", action="store_true", help="take the tab out again")
    args = parser.parse_args()

    try:
        changes = plan(args.crafty, args.remove)
        if not args.remove:
            for source, target in NEW_FILES.items():
                content = (HERE / source).read_text(encoding="utf-8")
                path = args.crafty / target
                if not path.exists() or path.read_text(encoding="utf-8") != content:
                    write(path, content)
        for path, text in changes.items():
            write(path, text)
        if args.remove:
            for target in NEW_FILES.values():
                (args.crafty / target).unlink(missing_ok=True)
    except (OSError, ValueError, SyntaxError) as why:
        sys.exit(f"Scripts tab: nothing installed, Crafty runs without it: {why}")
    print("Scripts tab: removed" if args.remove else "Scripts tab: in place")


if __name__ == "__main__":
    main()
