# Multi-core Fabric server for Crafty Controller

A ready-to-import **Minecraft Java 26.3** server (Fabric, Java 25) that spreads
work over all CPU cores **by type of workload**, not by world region:

| Workload | Mod | Runs on |
|---|---|---|
| Entity ticking (mobs, villagers, animals, projectiles, ...) | **Async** | Async's worker pool (parallel per entity) |
| Chunk loading, world generation, chunk IO and saving | **C2ME** | C2ME global executor |
| Lighting updates | **ScalableLux** | the **same** C2ME executor ([why](docs/tuning.md#thread-tuning)) |
| General tick optimizations (single-threaded) | Lithium | main thread (makes it cheaper) |
| Memory | FerriteCore | — |
| Networking, chunk sending, entity tracking for many players | Very Many Players (VMP) | Netty IO threads + off-thread tracking |
| Profiling | spark | — |
| Pre-generation | Chunky | drives C2ME |
| Library | Fabric API | — |
| Crowded mobs pushing each other | **mobcrowd** (built in this repo, `crowd/`) | wherever the mob ticks (makes it cheaper) |
| Piles of dropped items and XP orbs | **dropindex** (built in this repo, `drops/`) | wherever the drop ticks (makes it cheaper) |
| **In-game load dashboard** | **perfdash** (built in this repo, `dashboard/`) | own low-priority sampler thread |

Everything is **server-side only**, so vanilla 26.3 clients can join without installing anything.
Region threading (Folia and similar) is **not** used: a lag spike in one chunk
does not lock a region to a single core; each pool takes work from the whole world.

**New here?**

* To run the server: [Install in Crafty](#install-in-crafty-controller-4).
* To build a farm: [`schematics/`](schematics/) has farms for Litematica, each with a guide.
* To use only the mod for crowded mobs: [`crowd/`](crowd/README.md).

Pinned versions (Modrinth version IDs and sha512 for each file) are in [`modpack.toml`](modpack.toml).
Each [release](https://github.com/Lukas0923xcv/minecraft/releases) lists them again.

> **Stability.** Async, C2ME, ScalableLux and VMP are only published as **alpha**
> builds on Modrinth (that's normal for these mods). Async calls itself experimental.
> Keep backups, for example with Crafty's backup schedule.

## Install in Crafty Controller 4

1. Download `minecraft-server-26.3-<tag>.zip` from the
   [latest release](https://github.com/Lukas0923xcv/minecraft/releases/latest).
   Optionally check it against `SHA256SUMS`:
   `sha256sum -c SHA256SUMS --ignore-missing`.
2. Crafty → **Servers → Create New Server → Minecraft Java** → choose **Import from zip** (the zip-upload import).
   * Upload the zip. The files sit at the **root** of the zip (`server.jar`,
     `mods/`, `config/`, `server.properties`, `eula.txt`). If Crafty asks for a root folder, pick the top level.
   * **Server JAR / executable:** `server.jar`
   * **Min / Max memory:** your heap size (for example 8 GB / 8 GB, see `jvm-flags.txt`)
   * **Port:** the zip has its own `server.properties` with `server-port=25565`, and
     Crafty keeps that file on import. To use another port, change `server-port` in
     Crafty's file editor after the import.
3. Open the new server → **Config** tab → **Server Execution Command**, and replace it with
   the one-line command from [`jvm-flags.txt`](jvm-flags.txt) (change `8G` to your heap size). The
   Crafty Docker image ships Java 25 at `/usr/lib/jvm/java-25-openjdk-amd64/bin/java`.
   A plain `java` there may be an older version, so use the full path. Save.
4. Click **Start**. Crafty asks you to **accept the Minecraft EULA**
   ([aka.ms/MinecraftEULA](https://aka.ms/MinecraftEULA)) and writes `eula=true`.
   * On first start, the Fabric launcher downloads the vanilla 26.3 server jar from Mojang
     (it is not in the zip, because Mojang's EULA forbids redistributing it) and the Fabric libraries,
     then checks them. The host needs internet access for that once.
5. The whitelist is **on** (vanilla default). In the Crafty terminal, run `whitelist add <you>`
   and `op <you>`.
6. Check that everything runs:
   `async stats` (Async pool and thread count), `spark tps`, and in `logs/latest.log`:
   `Initialized Pool with N threads`, `Global Executor Parallelism: N configured`,
   `[ScalableLux] Lighting scaling is enabled in externally managed mode`.
7. Optional: pre-generate the world with `chunky radius 3000` and then `chunky start`.

### Update an existing server with one button

Crafty → server → **Update Center** → **Update Server** installs the newest release: it stops the server, makes
a backup, replaces `server.jar` and starts it again. The new `server.jar` brings the mods and
default configs with it. The world, `server.properties` and configs you edited are kept. A server installed
from v1.0.0 can be updated this way too, no new server needed.

Set it up once: in the Update Center, choose **Advanced**, set the update URL to
`https://github.com/Lukas0923xcv/minecraft/releases/latest/download/server.jar` and click **Submit**.
Details, rollback and what is kept: [`UPDATING.md`](UPDATING.md).

### Run saved scripts from Crafty

[crafty/](crafty/README.md) adds two tabs to Crafty: Scripts runs text files with commands, and Performance shows graphs,
warnings and checked backups.

## Documentation

| Page | What it covers |
|---|---|
| [Dashboard](docs/dashboard.md) | the live panel, history graphs, lag finder and settings in the game |
| [Load tests](docs/load-tests.md) | `/mobtest`, `/loadtest` and `/clicker` |
| [The pack's own mods](docs/mods.md) | how mobcrowd and dropindex work, and what stays on one core |
| [Tuning](docs/tuning.md) | threads, `server.properties`, JVM flags, mods that don't fit |
| [Comparison with vanilla](PARITY.md) | what plays exactly like vanilla and what doesn't |
| [Updating a server](UPDATING.md) | updates with one button, what is kept, going back |
| [Tabs for Crafty](crafty/README.md) | saved scripts and a performance page in Crafty |
| [Development](docs/development.md) | files in this repo, building, tests, releases |

In the game, open the dashboard with **Shift + F** or `/dashboard`.

## Thread tuning

The defaults fit any host. [docs/tuning.md](docs/tuning.md#thread-tuning) says how to change the number of threads.

## server.properties

[docs/tuning.md](docs/tuning.md#serverproperties) has the reasons for the values that differ from vanilla or cost the most.
