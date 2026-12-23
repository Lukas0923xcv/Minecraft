#!/usr/bin/env python3
"""Choose for build.yml which tests of tests.toml still have to run.

    python scripts/plan_tests.py >> "$GITHUB_OUTPUT"
    python scripts/plan_tests.py --list      show the files each test depends on

Prints tests=<JSON list>, the job matrix. A test is left out if it already passed with exactly the same
input: the pull request tests the code, and the run on main after the merge finds those results.

The input of a test is a hash over every file in the repo, its command and the JDK version, except for what
can't change its result:

* documentation and other paths in `ignore` at the top of tests.toml
* what the test itself lists under `ignore`
* scripts in scripts/ that neither the test's command nor build.py uses, directly or through others
* [pack] version in modpack.toml, which only ends up in names

So a forgotten entry leads to a test too many, never to one too few. build.yml stores an (empty) artifact
passed-<test>-<hash> when a test passes, and this script looks for it. Only artifacts of runs from this
repo count, not those of forks. If the lookup fails, the test runs.

Needs the gh CLI with GH_TOKEN and `actions: read`.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import subprocess
import sys
import tomllib
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent


def output(*cmd: str) -> str:
    return subprocess.run(cmd, cwd=ROOT, check=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True).stdout


def used_scripts(command: str) -> set[str]:
    """Scripts whose name appears in the command, in build.py, or in a script found that way."""
    scripts = {p.stem: p.read_text(encoding="utf-8") for p in (ROOT / "scripts").glob("*.py")}
    found: set[str] = set()
    texts = [command, "build"]
    while texts:
        text = texts.pop()
        for name in scripts.keys() - found:
            if re.search(rf"\b{re.escape(name)}\b", text):
                found.add(name)
                texts.append(scripts[name])
    return {f"scripts/{name}.py" for name in found}


def content(path: str, ignore: list[str]) -> bytes:
    data = (ROOT / path).read_bytes()
    if path != "modpack.toml":
        return data
    pack = tomllib.loads(data.decode())
    for key in ["pack.version"] + [i.removeprefix("modpack.toml:") for i in ignore if i.startswith("modpack.toml:")]:
        section, name = key.split(".")
        del pack[section][name]  # a typo in tests.toml has to fail
    return json.dumps(pack, sort_keys=True).encode()


def inputs(test: dict, common: list[str], files: list[str]) -> list[str]:
    ignore = tuple(i for i in common + test.get("ignore", []) if ":" not in i)
    scripts = used_scripts(test["run"])
    return [f for f in files if not any(f.startswith(i) if i.endswith("/") else f == i for i in ignore)
            and (f in scripts or not re.fullmatch(r"scripts/[^/]+\.py", f))]


def key(test: dict, common: list[str], files: list[str], jdk: str) -> str:
    digest = hashlib.sha256(json.dumps([test["run"], jdk]).encode())
    for path in inputs(test, common, files):
        digest.update(f"\n{path} {hashlib.sha256(content(path, test.get('ignore', []))).hexdigest()}".encode())
    return f"passed-{test['name']}-{digest.hexdigest()[:32]}"


def passed_in(repo: str, artifact: str) -> int | None:
    """The run in which this test passed with the same input, or None."""
    try:
        found = json.loads(output("gh", "api", f"repos/{repo}/actions/artifacts?name={artifact}"))["artifacts"]
    except (subprocess.CalledProcessError, ValueError, KeyError) as exc:
        print(f"lookup of {artifact} failed, so the test runs: {exc}", file=sys.stderr)
        return None
    for a in found:
        run = a.get("workflow_run") or {}
        if not a["expired"] and run.get("repository_id") and run["repository_id"] == run.get("head_repository_id"):
            return run["id"]
    return None


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--all", action="store_true", help="also run tests that already passed with the same input")
    ap.add_argument("--list", action="store_true", help="only show which files each test depends on")
    args = ap.parse_args()

    config = tomllib.loads((ROOT / "tests.toml").read_text(encoding="utf-8"))
    tests, common = config["test"], config["ignore"]
    names = [t["name"] for t in tests]
    if not names:
        raise SystemExit("tests.toml has no tests, so nothing would guard a release")
    if len(set(names)) != len(names) or not all(re.fullmatch(r"[a-z0-9-]+", n) for n in names):
        raise SystemExit("tests.toml: test names must be unique and contain only a-z, 0-9 and -")
    for t in tests:
        if unknown := t.keys() - {"name", "run", "ignore", "minutes"}:
            raise SystemExit(f"tests.toml: unknown setting in {t['name']}: {', '.join(sorted(unknown))}")
    files = sorted(output("git", "ls-files").splitlines())
    if args.list:
        for t in tests:
            print(f"{t['name']}: {t['run']}", *inputs(t, common, files), sep="\n  ")
        return 0

    jdk = output("java", "-version")
    repo, server = os.environ["GITHUB_REPOSITORY"], os.environ.get("GITHUB_SERVER_URL", "https://github.com")
    todo, report = [], ["## Tests", "", "| Test | |", "|---|---|"]
    for t in tests:
        artifact = key(t, common, files, jdk)
        run = None if args.all else passed_in(repo, artifact)
        if run is None:
            todo.append({"name": t["name"], "run": t["run"], "minutes": t.get("minutes", 15), "passed": artifact})
        report.append(f"| {t['name']} | " + ("runs now |" if run is None else
                      f"already passed with the same input in [this run]({server}/{repo}/actions/runs/{run}) |"))
    print("\n".join(report), file=sys.stderr)
    if summary := os.environ.get("GITHUB_STEP_SUMMARY"):
        with open(summary, "a", encoding="utf-8") as fh:
            fh.write("\n".join(report) + "\n\n")
    print(f"tests={json.dumps(todo)}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
