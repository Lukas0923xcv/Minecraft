# Building, testing and releasing

## Repository layout

```
modpack.toml        single source of truth: MC/Java/Fabric versions, mods + pins + sha512, thread knob
server/             copied into the zip: config/, server.properties, eula.txt (eula=false)
jvm-flags.txt       JVM flags + Crafty command
crowd/              the mobcrowd mod, also released on its own; crowd/test is its test helper and never shipped
drops/              the dropindex mod; drops/test is its test helper and never shipped
dashboard/          the perfdash in-game dashboard mod
launcher/           PackLauncher, server.jar's main class (unpacks an update)
exact/              prototype of multi-core mobs in vanilla's order, not part of the pack
parity/             worlds and helper mod for the comparison with vanilla, not part of the pack
crafty/             Scripts and Performance tabs for Crafty (installer, not part of the pack)
schematics/         farm schematics for Litematica with building guides, not part of the pack
docs/               these pages
README.md           overview and installation
UPDATING.md         one-button updates in Crafty
PARITY.md           how the pack compares with vanilla
tests.toml          the tests CI runs
.github/workflows/  build.yml (CI + releases), crafty.yml (tests for crafty/), update-check.yml (weekly update PR),
                    release-crowd.yml (mobcrowd as its own download, only starts by hand)
```

The scripts in `scripts/`:

| Script | What it does |
|---|---|
| `build.py` | `modpack.toml` -> `dist/<zip>`, `server.jar`, `SHA256SUMS`, `release-notes.md` (fails on any hash mismatch) |
| `build_launcher.py` | builds `server.jar`: Fabric launcher + all pack files + `launcher/` |
| `build_dashboard.py` | compiles the mods of this repo with javac (no Gradle: MC 26.x is unobfuscated) |
| `build_crowd_release.py` | builds mobcrowd as its own jar and checks what a release needs |
| `update.py` | finds newer compatible builds on Modrinth/Fabric and rewrites `modpack.toml` |
| `modrinth.py` | shared helpers: downloads, version lookups, writing `modpack.toml` |
| `plan_tests.py`, `release_version.py` | decide in CI which tests still have to run and whether to publish a release |
| `smoke_test.py` | boots the zip headless and checks it (CI) |
| `test_update.py` | updates an old server folder through `server.jar` and checks what is kept (CI) |
| `test_loadtests.py`, `test_clicker.py` | `/loadtest`, `/mobtest` and `/clicker` (CI) |
| `test_crowd.py`, `test_drops.py`, `test_exact.py` | the same world with and without one mod, compared bit for bit (CI) |
| `test_parity.py` | the pack against vanilla, tick by tick (CI) |
| `test_crafty.py` | the Crafty tabs (CI, `crafty.yml`) |
| `test_compat.py`, `test_parity_world.py` | other mods next to mobcrowd, world generation (by hand) |
| `bench_builds.py`, `bench_crowd.py` | measure ms per tick of a crowd (by hand) |

## Build locally

Needs Python 3.11+ (standard library only) and a **JDK 25** (`javac`, for the dashboard mod).

```bash
python scripts/build.py --tag dev
```

```bash
python scripts/smoke_test.py dist/minecraft-server-26.3-dev.zip --load-test --mob-test
```

The build is reproducible: same commit, same zip (sorted entries, fixed timestamps, pinned hashes).
Every downloaded file is hash-pinned. The dashboard jar is compiled from source against pinned,
hash-verified jars, so it is identical for the same JDK build. CI always uses Temurin 25.

## Updating

* **Automatic:** `update-check.yml` runs every Monday. If any mod, Fabric Loader or installer has a newer build
  **for the pinned Minecraft version**, it rewrites `modpack.toml`, builds and boot-tests the result, and
  opens a PR (`automation/mod-updates`) that lists every change. Read the mods' changelogs, raise `[pack] version` in the same PR, then merge.
* **Manual:** `python scripts/update.py`, then review `git diff modpack.toml`.
* **New Minecraft version:** never automatic. The weekly PR (or `update.py`) reports when a new
  release is out and which mods still lack a build for it. Once every mod has one, run
  `python scripts/update.py --mc-version <new>`. It refuses to change anything while a mod is
  missing, so there's no silent downgrade and no partial pack. Then check that the config keys still exist,
  and that `server/server.properties` still matches the defaults of the new version.
* **Release:** raise `[pack] version` in [`modpack.toml`](../modpack.toml), usually in the pull request with the change.
  Once that is on `main`, CI builds the files, creates the tag and publishes the release. That takes about a
  minute if the pull request was up to date with `main`, because its test results still count. Otherwise the
  affected tests run again first. If a test fails, nothing is published. Without a new version number, nothing
  is released. Several merges in a row are fine: each new version gets its release, and only the highest
  version becomes "latest".

## CI checks

`build.yml` runs on every push, PR and tag:

1. **build**: downloads every file and verifies it against `modpack.toml` (sha512 for mods, sha256
   for the Fabric launcher), builds the zip, and checks `SHA256SUMS`.
2. **The tests in [`tests.toml`](../tests.toml)**, each in its own job, all at the same time (Java 25):
   * **update**: updates an old server folder through `server.jar` (`test_update.py`).
   * **load**: `smoke_test.py` starts the server headless in a temp dir with `eula=true` and the flags from
     `jvm-flags.txt`, waits for `Done`, runs `async stats` and `spark tps` over stdin, summons 3000 mobs into
     64 force-loaded chunks, then pre-generates about 3700 chunks with Chunky. MSPT and chunks/s go to the job
     summary. It then sends `stop`. The job fails on a crash, a non-zero exit, a missing mod, any ERROR/FATAL
     log line, any incompatibility, mixin-failure or threading-violation warning, or missing pool start-up
     lines. For the dashboard, it checks that the Shift+F hook was applied, renders the panel with
     `dashboard print` (idle and under load, shown in the job summary), and runs `dashboard selftest`, which
     round-trips every sidebar packet through the game's network codecs.
   * **mobtest**: the same start and checks, with a full `/mobtest` instead of the load test.
   * **crowd-pack-1 to 3, crowd-vanilla-1 to 3**: `test_crowd.py` in three parts, with the pack's mods except Async
     and with plain vanilla. **crowd-async** checks what a player gets to see when Async is there.
   * **loadtests-1 and 2, clicker**: `/loadtest` and `/mobtest` run, stop and leave nothing behind; `/clicker` clicks when a
     real client would (`test_loadtests.py`, `test_clicker.py`).
   * **drops-...**: `test_drops.py` does for dropindex what `test_crowd.py` does for mobcrowd. **exact-...** does it for the prototype in `exact/`.
   * **parity-mechanics, parity-chance**: `test_parity.py` compares the pack with vanilla tick by tick, see [PARITY.md](../PARITY.md).
3. **release** (only on `main` with a new `[pack] version`, and only if every test passed): creates the tag, attaches the zip, `server.jar`, `server.jar.sha256` and `SHA256SUMS` and uses the version table as release notes. The release goes public after its files are attached.

A test that already passed with exactly the same input isn't repeated. The input is every file in the repo that
can change its result, plus the JDK version; `python scripts/plan_tests.py --list` shows the files. That way the
run on `main` reuses the results of the pull request, and a change to the README runs no test at all. The job
summary links to the run where a skipped test passed. To repeat all of them, start the **build** workflow by hand
on the Actions page.

**Add a test:** write a script that exits with 0 if it passed and add an entry to `tests.toml`. The workflow
doesn't change, and releases wait for the new test automatically. Keep it under about 4 minutes or split it.
