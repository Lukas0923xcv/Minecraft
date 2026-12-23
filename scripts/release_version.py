#!/usr/bin/env python3
"""Decide for build.yml whether this run publishes a release, and under which tag.

    python scripts/release_version.py >> "$GITHUB_OUTPUT"

Prints two lines, tag=... and release=true|false:

* push to main, [pack] version in modpack.toml not released yet: v<version>, true
* tag v* pushed or created in the GitHub UI: that tag, true
* everything else (pull requests, main without a new version): ci-<sha>, false

Fails if the version is malformed or older than the newest release, so a typo is
caught in the pull request. Needs the gh CLI with GH_TOKEN set.
"""

from __future__ import annotations

import os
import re
import subprocess
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import modrinth as mr  # noqa: E402

VERSION = re.compile(r"(0|[1-9]\d*)\.(0|[1-9]\d*)\.(0|[1-9]\d*)")


def parse(version: str) -> tuple[int, ...] | None:
    m = VERSION.fullmatch(version)
    return tuple(int(x) for x in m.groups()) if m else None


def decide(version: str, ref: str, sha: str, published: list[str]) -> tuple[str, bool, str]:
    """Returns (tag, release, message). published = tags of all published releases."""
    if ref.startswith("refs/tags/v"):
        tag = ref.removeprefix("refs/tags/")
        return tag, True, f"Tag {tag}: files are attached to its release after the tests."
    wanted = parse(version)
    if wanted is None:
        raise SystemExit(f"[pack] version in modpack.toml must look like 1.6.0, not {version!r}")
    ci_tag = f"ci-{sha[:7]}"
    if f"v{version}" in published:
        return ci_tag, False, f"v{version} is already released, nothing to publish."
    newest = max((v for v in (parse(t.removeprefix("v")) for t in published) if v), default=(0, 0, 0))
    if wanted < newest:
        raise SystemExit(f"[pack] version {version} is older than the newest release v{'.'.join(map(str, newest))}")
    if ref != "refs/heads/main":
        return ci_tag, False, f"v{version} will be published once this is on main and the tests pass."
    return f"v{version}", True, f"v{version} is new and will be published after the tests."


def published_tags(repo: str) -> list[str]:
    # Drafts are left out: one can remain from a run that was cancelled while uploading.
    out = subprocess.run(["gh", "release", "list", "--repo", repo, "--exclude-drafts", "--limit", "1000",
                          "--json", "tagName", "--jq", ".[].tagName"],
                         check=True, stdout=subprocess.PIPE, text=True).stdout
    return out.split()


def main() -> int:
    tag, release, message = decide(mr.load_modpack()["pack"]["version"], os.environ["GITHUB_REF"],
                                   os.environ["GITHUB_SHA"], published_tags(os.environ["GITHUB_REPOSITORY"]))
    print(message, file=sys.stderr)
    print(f"tag={tag}\nrelease={'true' if release else 'false'}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
