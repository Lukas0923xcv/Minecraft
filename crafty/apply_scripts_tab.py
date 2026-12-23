#!/usr/bin/env python3
"""Add the Scripts and Performance tabs to a Crafty Controller 4 checkout, or
remove them.

Runs before every start of crafty.service, because a Crafty update resets the
checkout and drops the tabs. Each tab is planned by itself: if one no longer fits
a new Crafty version, the other one still gets installed.
"""

import argparse
import os
import sys
import tempfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
SCRIPTS_LINK = (
    "/panel/server_detail?id={{ data['server_stats']['server_id']['server_id'] }}"
    "&subpage=scripts"
)
ALLOWED = (
    "{% if data['permissions']['Commands'] in data['user_permissions'] "
    "and data['permissions']['Files'] in data['user_permissions'] %}"
)
SCRIPTS_ACTIVE = "{% if data['active_link'] == 'scripts' %}active{% end %}"
SCRIPTS_ICON = '<i class="ph-bold ph-scroll"></i>'
LOGS_COMMENT = "<!--Bedrock servers don't have logs"

SCRIPTS_DESKTOP = f"""{ALLOWED}
    <li class="nav-item term-nav-item">
        <a class="nav-link {SCRIPTS_ACTIVE}" href="{SCRIPTS_LINK}" role="tab" aria-selected="false">
            {SCRIPTS_ICON}Scripts</a>
    </li>
    {{% end %}}
    """
SCRIPTS_MOBILE = f"""{ALLOWED}
            <a class="dropdown-item {SCRIPTS_ACTIVE}" href="{SCRIPTS_LINK}" role="tab" aria-selected="false">{SCRIPTS_ICON} Scripts</a>
            {{% end %}}
            """

# Guarded: a failed import would keep all of Crafty from starting.
SCRIPTS_IMPORT = """try:
    from app.classes.web.routes.api.servers.server.shared_scripts import (
        ROUTES as SHARED_SCRIPT_ROUTES,
    )
except Exception:  # pylint: disable=broad-except
    SHARED_SCRIPT_ROUTES = []
"""
SCRIPTS_ROUTES = """        *[(path, handler, handler_args) for path, handler in SHARED_SCRIPT_ROUTES],
"""


# monitor.tab() gives None if the server lacks the dashboard mod. Guarded, because
# these lines are on every page of a server.
PERFORMANCE_IF = (
    "{% if data['permissions']['Logs'] in data['user_permissions'] %}{% try %}"
    "{% from app.classes.shared import performance_monitor %}"
    "{% set performance_mark = performance_monitor.tab("
    "data['server_stats']['server_id']['server_id']) %}"
    "{% except Exception %}{% set performance_mark = None %}{% end %}"
    "{% if performance_mark is not None %}"
)
PERFORMANCE_LINK = SCRIPTS_LINK.replace("subpage=scripts", "subpage=performance")
PERFORMANCE_CLASS = (
    "{% if performance_mark %}text-danger {% end %}"
    "{% if data['active_link'] == 'performance' %}active{% end %}"
)
PERFORMANCE_TEXT = (
    '<i class="ph-bold ph-gauge"></i> Performance'
    '{% if performance_mark %}&nbsp; <i class="ph-bold ph-warning" title="Warnings"></i>{% end %}'
)
PERFORMANCE_DESKTOP = f"""    {PERFORMANCE_IF}
    <li class="nav-item term-nav-item">
        <a class="nav-link {PERFORMANCE_CLASS}" href="{PERFORMANCE_LINK}" role="tab" aria-selected="false">
            {PERFORMANCE_TEXT}</a>
    </li>
    {{% end %}}{{% end %}}
"""
PERFORMANCE_MOBILE = f"""            {PERFORMANCE_IF}
            <a class="dropdown-item {PERFORMANCE_CLASS}" href="{PERFORMANCE_LINK}" role="tab" aria-selected="false">{PERFORMANCE_TEXT}</a>
            {{% end %}}{{% end %}}
"""
PERFORMANCE_IMPORT = """try:
    from app.classes.web.routes.api.servers.server.performance_api import (
        ROUTES as PERFORMANCE_ROUTES,
    )
except Exception:  # pylint: disable=broad-except
    PERFORMANCE_ROUTES = []
"""
PERFORMANCE_ROUTES = SCRIPTS_ROUTES.replace("SHARED_SCRIPT_ROUTES", "PERFORMANCE_ROUTES")
PERFORMANCE_START = """        try:
            from app.classes.shared.performance_monitor import start

            start(self.controller)
        except Exception:  # pylint: disable=broad-except
            logger.exception("The Performance tab could not be started")
"""

STDIN_IMPORT = "from app.classes.web.routes.api.servers.server.stdin import"
STDIN_ROUTE = '        (\n            r"/api/v2/servers/([a-z0-9-]+)/stdin/?",\n'
PANEL = "app/classes/web/panel_handler.py"
ROUTES = "app/classes/web/routes/api/api_handlers.py"
DESKTOP = "app/frontend/templates/panel/parts/server_controls_list.html"
MOBILE = "app/frontend/templates/panel/parts/m_server_controls_list.html"

# files: file next to this script: where it goes in Crafty
# inserts: file in Crafty: pairs of (text to insert, text it goes in front of)
FEATURES = {
    "Scripts tab": {
        "files": {
            "server_scripts.html": "app/frontend/templates/panel/server_scripts.html",
            "shared_scripts.py": "app/classes/web/routes/api/servers/server/shared_scripts.py",
        },
        "inserts": {
            PANEL: [
                (
                    '    "scripts": EnumPermissionsServer.COMMANDS,\n',
                    '    "files": EnumPermissionsServer.FILES,\n',
                ),
            ],
            ROUTES: [(SCRIPTS_IMPORT, STDIN_IMPORT), (SCRIPTS_ROUTES, STDIN_ROUTE)],
            DESKTOP: [(SCRIPTS_DESKTOP, LOGS_COMMENT)],
            MOBILE: [(SCRIPTS_MOBILE, LOGS_COMMENT)],
        },
    },
    "Performance tab": {
        "files": {
            "server_performance.html": "app/frontend/templates/panel/server_performance.html",
            "performance_api.py": "app/classes/web/routes/api/servers/server/performance_api.py",
            "performance_monitor.py": "app/classes/shared/performance_monitor.py",
            "check_backup.py": "app/classes/shared/check_backup.py",
        },
        "inserts": {
            PANEL: [
                (
                    '    "performance": EnumPermissionsServer.LOGS,\n',
                    '    "metrics": EnumPermissionsServer.LOGS,\n',
                ),
            ],
            ROUTES: [
                (PERFORMANCE_IMPORT, STDIN_IMPORT),
                (PERFORMANCE_ROUTES, STDIN_ROUTE),
            ],
            "app/classes/shared/tasks.py": [
                (
                    PERFORMANCE_START,
                    '        logger.info("Launching realtime thread...")\n',
                ),
            ],
            DESKTOP: [
                (
                    PERFORMANCE_DESKTOP,
                    '    <li class="nav-item term-nav-item">\n'
                    "        <a class=\"nav-link {% if data['active_link'] == 'metrics' %}",
                ),
            ],
            MOBILE: [
                (
                    PERFORMANCE_MOBILE,
                    "            <a class=\"dropdown-item {% if data['active_link'] == 'metrics' %}",
                ),
            ],
        },
    },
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


def read(path):
    with open(path, encoding="utf-8", newline="") as file:
        return file.read()


def take_out(inserts, texts):
    """Remove the inserts of one tab from the texts that are there."""
    for name, pairs in inserts.items():
        for insert, _ in pairs:
            if name in texts:
                texts[name] = texts[name].replace(insert, "")


def put_in(inserts, texts):
    """Return the changed texts of one tab, or raise ValueError if one has no place."""
    changed = {}
    for name, pairs in inserts.items():
        text = texts.get(name, "")
        for insert, anchor in pairs:
            if text.count(anchor) != 1:
                raise ValueError(
                    f"{name} has changed, this Crafty version is not supported"
                )
            text = text.replace(anchor, insert + anchor)
        if name.endswith(".py"):
            compile(text, name, "exec")
        changed[name] = text
    return changed


def apply(crafty, remove=False):
    """Install or remove the tabs. Returns {tab: None or why it was left out}."""
    names = {name for tab in FEATURES.values() for name in tab["inserts"]}
    before = {name: read(crafty / name) for name in names if (crafty / name).exists()}
    after = dict(before)
    for tab in FEATURES.values():
        take_out(tab["inserts"], after)
    result = {}
    for title, tab in FEATURES.items():
        result[title] = None
        if remove:
            continue
        try:
            after.update(put_in(tab["inserts"], after))
            # New files first: the changed ones refer to them.
            for source, target in tab["files"].items():
                content = read(HERE / source)
                path = crafty / target
                if not path.exists() or read(path) != content:
                    write(path, content)
        except (OSError, ValueError, SyntaxError) as why:
            take_out(tab["inserts"], after)
            result[title] = why
    for name, text in after.items():
        if text != before[name]:
            write(crafty / name, text)
    if remove:
        for tab in FEATURES.values():
            for target in tab["files"].values():
                (crafty / target).unlink(missing_ok=True)
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("crafty", type=Path, help="the crafty-4 folder")
    parser.add_argument("--remove", action="store_true", help="take the tabs out again")
    args = parser.parse_args()

    try:
        result = apply(args.crafty, args.remove)
    except OSError as why:
        sys.exit(f"Scripts tab, Performance tab: not installed: {why}")
    for title, why in result.items():
        if why is not None:
            print(f"{title}: not installed, Crafty runs without it: {why}")
        else:
            print(f"{title}: removed" if args.remove else f"{title}: in place")
    if all(result.values()):
        sys.exit(1)


if __name__ == "__main__":
    main()
