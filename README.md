# Multi-core Fabric server for Crafty Controller

A ready-to-import **Minecraft Java 26.3** server (Fabric, Java 25) that spreads
work over all CPU cores **by type of workload**, not by world region:

| Workload | Mod | Runs on |
|---|---|---|
| Entity ticking (mobs, villagers, animals, projectiles, ...) | **Async** | Async's worker pool (parallel per entity) |
| Chunk loading, world generation, chunk IO and saving | **C2ME** | C2ME global executor |
| Lighting updates | **ScalableLux** | the **same** C2ME executor (see below) |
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

Farm schematics for Litematica are in [`schematics/`](schematics/).

Pinned versions (Modrinth version IDs and sha512 for each file) are in [`modpack.toml`](modpack.toml).
Each [release](https://github.com/Lukas0923xcv/minecraft/releases) lists them again.

> **Stability.** Async, C2ME, ScalableLux and VMP are only published as **alpha**
> builds on Modrinth (that's normal for these mods). Async calls itself experimental.
> Keep backups, for example with Crafty's backup schedule.

---

## In-game dashboard (perfdash)

Every player can open a live load panel in the sidebar on the right of the screen:

* **Sneak + Swap item with offhand**, i.e. **Shift + F** with default controls, toggles it. While
  sneaking, F opens the dashboard and does not swap your hands. Without sneaking, F swaps hands as usual.
  Pressing both keys at the same moment works too. If you changed the keys in Options > Controls, use
  your own keys; the message on join shows them.
* Or press **G** (Quick Actions) and click **Live panel on/off**. You can change this key in Options > Controls too.
* Or type **`/dashboard`**. In the Crafty console, use **`dashboard print`** to get the same panel as text.

```
⚙ Server load  v1.7.0                 <- installed version of this pack
Cores                     1.1 / 4     <- CPU cores this server process uses / available
█████▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒                  <- the same as a bar
TPS 20.0                MSPT 16.2     <- tick rate, ms per tick (budget 50)

█ █ █ █                               <- one block per CPU core, colored by load (Linux /proc/stat)

Main thread                   0.3     <- load per type, in cores (types below 0.05 are hidden)
Mobs                          0.7

3006 entities · 144 chunks · 0 on
```

(Numbers from the smoke test's load test: 3,000 mobs on 4 cores. The empty lines that keep the
panel height fixed are left out here.)

| Color | Cores, bar | MSPT | TPS |
|---|---|---|---|
| green | below 60% | below 25 | from 19.5 |
| yellow | 60–85% | 25–50 | 15–19.5 |
| red | above 85% | above 50 | below 15 |

A gray block is an idle core (below 5%). The blocks show the whole host, so other programs on the
machine count there but not in the "Cores" line.

The types are:

* **Main thread**: redstone, block entities, game loop
* **Mobs**: Async entity workers
* **World gen + light**: C2ME chunk load/gen/IO and ScalableLux lighting
* **Vanilla workers**: vanilla Worker-Main / IO-Worker pools
* **Network**: Netty IO (VMP)
* **GC / JIT**: JVM-internal garbage collector and JIT compiler
* **Other**: spark, Chunky, misc. threads

### Pages: start page and history

**G** > **Dashboard**, or `/dashboard menu`, opens the start page: one sentence on how the server is doing, the
current numbers, the two busiest types of work and the tick time of the last 10 minutes. From there, **History**
shows graphs of TPS, tick time, CPU, memory, mobs and players over the last 10 minutes, hour or 24 hours. Point
at a column to see its time and values. Empty columns mean that the server was off, or paused because nobody
was online. Times with a load test such as `/mobtest` are gray and left out of the numbers until you click
**Show load tests**.

The pages are vanilla dialogs, so they work without a client mod. They can't update themselves: click Refresh, or
use the live panel. In the Crafty console, `dashboard menu` and `dashboard history 1h` print them as text.

The numbers are saved every 10 seconds to `perfdash/history/<UTC day>.csv` in the server folder, so the graphs
survive a restart. Files older than 14 days are deleted. Columns:
`time,tps,mspt,mspt_max,cpu,cpu_host,heap_used,heap_max,mobs,entities,chunks,players,test`, with `time` in Unix
seconds, `cpu` in percent of one core, `cpu_host` in percent of the whole machine and memory in MiB. `test` is 1
if a load test ran at that time. TPS and tick times are empty while the server is paused.

What it costs with nobody looking, measured with 4,700 mobs on 4 cores: less than 0.1 ms every 10 seconds on the
main thread to count the mobs, and about 1 ms per second on the sampler thread. Opening a page takes less than 1 ms.

### Lag finder

**G** > **Dashboard** > **Lag finder**, or `/dashboard lag`, shows what keeps the server busy:

* **How many**: which kinds of mobs, items and block entities there are, and the chunks with the most of them.
  Block entities that Lithium lets sleep, such as idle hoppers, cost nothing and are left out.
* **How long it takes**: how many milliseconds per tick each kind and chunk needs. An operator starts it with
  **Measure** (`/dashboard lag measure`); it runs for 10 seconds and then opens the result. Async ticks mobs on
  several cores and the times are added up, so they can be longer than the tick itself.

Operators see the chunks with a place to click, which teleports them to the nearest spot above or below where they
can stand. Other players only see the kinds, because places give away bases. Redstone, plant growth and
chunk loading are not in the list.

Without a measurement, the lag finder costs one or two checks of a variable per mob and block entity.

### Settings

**G** > **Dashboard** > **Settings**, or `/dashboard settings`, lists the settings worth changing with their current
value, the pack's default and vanilla's: simulation and view distance, how far mobs are visible, the pause when
nobody is online, what Async runs on several cores, and the settings of the dashboard and `/mobtest`. A star marks
values with which the game plays differently from vanilla. All changes apply at once and are saved.

This is for operators of level 4 only, which is the default for `/op`. In the console:
`dashboard settings simulation-distance 8`, or `reset` instead of a number for the pack's default.

### More about the live panel

`dashboard print` has the same layout, plus the exact percentage per core.

`dashboard profile 20` (operators and console) records the server for 20 seconds and writes which methods took
the time to `config/perfdash-profile.txt`, one list per kind of thread. It is plain text, so it can be read in
Crafty's file list, and nothing is uploaded.

The version in the title is read from `pack/installed.txt` when the server starts, so it is the release
that is really running, also right after an update.

How it works, and why no client mod is needed: vanilla clients can't get new keybinds, but the
server sees the offhand-swap packet and the player's sneak state, so this key combination works for
everyone with an unmodified client. The panel is drawn with ordinary scoreboard-sidebar packets
sent only to that player. The server's real scoreboard is never changed, and a server sidebar
objective comes back when you close the panel. Per-core load is read from `/proc/stat` (Linux, whole
host). The workload split comes from the JVM's per-thread CPU clocks, grouped by thread name. GC/JIT is
the process CPU time minus all Java threads. Sampling runs once a second on its own minimum-priority
thread. The sidebar refreshes every second, and only for players who have it open.

`config/perfdash.properties`: `refreshTicks` (default 20), `joinHint` (default true: tells players about the key
combination when they join), `mobTestTps` (15) and `mobTestMaximum` (20000), which `/mobtest` uses if you leave the
numbers out. They are on the settings page too.

### Mob capacity test (`/mobtest`)

`mobtest` finds how many mobs fit into a small space before the server slows down. It needs operator
rights and works in game and in the Crafty console:

| Command | What it does |
|---|---|
| `mobtest` | zombified piglins until TPS drops below 15 |
| `mobtest 18 minecraft:cow` | other target (2 to 19 TPS), other mob |
| `mobtest 19 8000` | stops at 8,000 mobs (10 to 100,000; 20,000 if left out) |
| `mobtest 19 8000 minecraft:cow` | target, maximum and mob |
| `mobtest stop` | stops and cleans up |

It builds an 11×11 glass cage in the air above you (y=150 or higher), teleports you in, and adds mobs in
steps until one misses the target. Far below the target the steps are short and at most triple the count; closer
to it they get smaller and are measured for 5 seconds. Then it starts over with
new mobs that are already bunched up in the corners, and looks for the count that holds the target for
90 seconds even then. At the end it prints both numbers, removes the mobs and the cage, and puts you back.
A run usually takes 2 to 5 minutes. From the console with several players online, use `execute as <player> run mobtest`.

The second number is the one to plan with. In tests on 4 cores, 1,780 zombified piglins ran at about 33 ms per tick
for three minutes, then bunched up in the corners by themselves and stayed at 130 ms, at the same count.

It also stops and cleans up when you leave the server, when you leave the cage and its chunks unload, or
when the server shuts down. A step whose ticks take more than 3 times the target time is cut short. If the
server crashes during a test, the mobs are not loaded again, and the next start removes the glass cage.
It spawns at most 20,000 mobs unless you give another maximum.

### Other load tests (`/loadtest`)

`loadtest` runs the same search with other things than mobs in a cage, also for operators only and also from the
Crafty console:

| Command | What it adds | Default / highest maximum | What it can't show |
|---|---|---|---|
| `loadtest villagers` | villagers walking freely, each with a bed and a fletching table | 2,000 / 5,000 | trading, breeding and farming; day and night cost differently |
| `loadtest items` | golden swords lying on the floor, which can't stack | 20,000 / 50,000 | items that move or lie in water |
| `loadtest drops` | gold nuggets per second that merge and disappear after 5 seconds | 10,000 / 20,000 | the hoppers or water that collect them in a real farm |
| `loadtest hoppers` | rings of 16 hoppers that pass items on forever | 100,000 / 190,000 | sleeping or blocked hoppers, sorters, chests |
| `loadtest redstone` | clocks of two repeaters and four dust | 5,000 / 15,000 | pistons, observers, lamps, large circuits |
| `loadtest orbs` | XP orbs of different values in an 11x11 room, so none of them merge | 5,000 / 20,000 | orbs that merge or fly to a player |
| `loadtest goldfarm` | zombified piglins killed per second by one simulated player with Looting III, above 11x11 hoppers and barrels | 1,000 / 2,000 | portals, piglins walking or waiting, other floor sizes, pile-ups that take longer than 2 minutes |
| `loadtest players` | simulated players walking around together | 200 / 500 | the real network, encryption, logging in, players spread out or exploring |
| `loadtest stop` | stops and cleans up | | |
| `loadtest results` | shows the last 10 results | | |

Target and maximum can follow the name: `loadtest hoppers 19 60000` looks for the count that holds 19 TPS and stops
at 60,000 hoppers. Without them the target is 15 TPS.

A test builds in 48x48 blocks of free air (3x3 chunks) at y=150 or higher, above you or, from the console, above the
world spawn. For another place, use `execute positioned <x> <y> <z> run loadtest ...`. If blocks or players are in
the way it looks further up, and refuses if there is no room. It loads its chunks itself, and
everything it made is removed at the end, also after `loadtest stop`, a shutdown or a crash. Only one test runs at a time.

Simulated players exist only inside the server. Packets for them are encoded and compressed as usual and then
thrown away. They don't show up in the chat and leave no files. They can make the server generate chunks around
the test, so don't run this one in a place where you want the terrain to stay new.

`/clicker <player> <ticks>` and `/clicker <player> stop` (operators only) are a tool for testing farms: a fake player of
the Carpet mod left-clicks at the moment a real client's click would count. It refuses real players and does nothing
without Carpet, which isn't part of this pack.

Results of both commands are added to `config/perfdash-loadtests.csv` with count, tick time, TPS, pack version,
cores and whether a player was nearby. Compare only runs of the same test with the same target, both with a player nearby or
both without.

---

## Crowded mobs (mobcrowd)

Every tick, every mob looks for the mobs that touch it and pushes them. Vanilla does that by testing the
bounding box of every entity in the 16x16x16 chunk section, so 4,000 mobs in one cage cost 16 million tests
per tick. mobcrowd sorts the entities of a section into half-block columns and tests only the columns around
the mob. The rest of the gain comes from memory, because in a dense crowd each mob reads the data of hundreds
of others, every tick:

* Bounding boxes, positions and "can it be pushed?" lie side by side per column instead of in several objects
  per mob. They are copied whenever vanilla changes the original.
* Pushes are added up in plain numbers, in the same order. Vanilla creates a new vector object per push; here
  that happens once, when something reads the motion.
* Comparing the boxes and calculating the pushes run without branches, so the CPU does several neighbours at
  once.
* "Does this chunk tick?" and "is this mob pushable?" are answered once instead of several times per push, and
  a server-wide lock that Async puts around every team lookup is gone.
* Dead mobs stay in the world for a second and nothing pushes them. They are sorted out by a flag, so the crowd of a farm
  that kills all the time no longer falls back to vanilla's slower way. The same goes for slimes and magma cubes in it.
* Each thread remembers the last chunks and entity sections it looked up, and which chunks tick. Vanilla
  does that for chunks on its main thread; C2ME and Async search again every time.
* Searches take no lock. If another thread moves a mob meanwhile, only that mob is looked at again.

Since 1.8.0 it also takes work off the server thread, which is what a server with many cores waits for in the end:

* With Async and VMP, telling the players what has moved is spread over Async's threads. They have nothing to do at
  that moment, and each entity still gets the same steps in the same order. `-Dmobcrowd.spread=false` turns it off.
* For the mob caps, vanilla goes through all entities every tick. Loose items never count, so they are left out.
* Async ticks everything on the server thread that has just been in a portal. Now that only happens in the tick in
  which it can change dimensions.

Since 1.9.0 it makes looking around cheaper. Piglins, villagers and the other mobs that plan with a brain look at every
mob and item nearby once per second. With 1,000 waiting piglins that was 60% of the tick:

* To sort the mobs nearby by distance, each distance is calculated once. Vanilla works out two for every comparison.
* From one mob, most lines of sight lead through the same empty room. The blocks around its eyes are looked up once, and a
  line that ends in there hits nothing. Every other line is followed block by block with vanilla's steps.
* A mob keeps its health, its flags for sneaking and invisible, and whether something it wears hides it in plain
  fields, because hundreds of others ask for them.
* The behaviors of a brain are in one list. Vanilla walks through a tree of maps of sets twice per tick.

It also fixes two problems of parallel ticking:

* Mobs that die at the same moment near the same sculk catalyst no longer break its list of charges.
* Players tick before the mobs. Async ticks both at the same time, so it was up to chance whether a mob had already
  moved when Carpet's player hit it. In vanilla the older one ticks first. That is the player, unless the mobs were
  loaded before it joined. A real player's hit is handled before the tick starts and was never affected.
  `-Dmobcrowd.playersfirst=false` turns it off.

Nothing is capped or skipped: each mob gets the same neighbours in the same order and pushes all of them.
`scripts/test_crowd.py` (in CI) runs the same crowd with and without mobcrowd and compares position, motion,
rotation and health of every mob bit for bit, in the pack without Async and in plain vanilla. One more scenario asks
vanilla at every single answer and compares. The script also searches on some threads while others move mobs, and checks
that no neighbour is missed, found twice or out of order. With `--async`, a player on a server with Async watches a crowd
with loot. What the client was told has to match what is there, and the player has to tick before the mobs every time.

Measured with Async on 4 cores, zombified piglins in an 11x11 cage, average ms per tick after the first 60 ticks:

| Piglins | without | with |
|---|---|---|
| 2,000 | 58 | 16 |
| 3,700 | 401 | 49 |

With 4,600 piglins that start squeezed into the four corners, as in `/mobtest`, version 1.0.0 took about
205 ms per tick on that machine and 1.1.0 takes about 95 ms. Later versions aren't in these numbers yet.

Above roughly 2,500 piglins in that cage, vanilla physics pulls them into clumps where each mob touches
hundreds of others. Those pushes are part of vanilla behavior, so they stay, and the cost still grows faster
than the number of mobs.

`-Dmobcrowd.enabled=false` in the start command switches it off, for comparing. To use the mod without this
pack, see [crowd/README.md](crowd/README.md); the `crowd/` folder is under the MIT licence.

[PARITY.md](PARITY.md) compares the whole pack with vanilla: what is identical, what isn't and which mod causes it.

**Async itself is not exactly vanilla.** It ticks mobs in parallel, so their order changes from tick to tick,
and two threads that push the same mob at the same moment can lose one of the pushes. `disabled = true` in
`config/async.toml` stops the parallel ticking, but four of its other changes stay active (tested with
0.2.5+alpha-26.3): the same block event queued twice in a tick runs twice, mobs take no fall damage while their feet
are in a climbable block such as a ladder, breeding does nothing if the animal with the higher entity id starts
it, and a random source keeps its stored Gaussian number after it gets a new seed. For strict vanilla behavior, remove
the Async jar; mobcrowd works the same without it.

`exact/` holds a prototype that is not part of the pack: mobs tick in vanilla's order on the main thread, and
other cores calculate their pushes. `scripts/test_exact.py` compares it with vanilla bit for bit. It switches itself off
when Async is installed.

---

## Piles of drops (dropindex)

Dropped items and XP orbs regularly look for others to merge with. Vanilla tests every item or orb of the
16x16x16 chunk section each time, also the ones that can never merge. dropindex keeps them grouped: items by type
and count, orbs by value and by the part of their id that vanilla compares. A search only gets the drops that could
merge, in vanilla's order, and vanilla's own conditions still decide.

Mobs that pick things up and hoppers look for items within a block or two, and vanilla goes through the whole section for
that too. Since 1.4.0 dropindex knows in which block each item lies. A piglin that looks for gold gets the items within 32
blocks from near to far and stops at the first one it wants and sees, instead of sorting all of them first.

`scripts/test_drops.py` (in CI) runs piles of items and orbs with and without dropindex and compares everything the
drops would save to disk, in the pack without Async and in plain vanilla. It includes named items, other stack sizes,
water, hoppers and stacks that change while they lie there.

The mod also closes gaps of Async. Mobs tick on other threads while the server thread ticks players, items and minecarts,
and two of them could change the same thing at once. Then items or XP got lost or existed twice, for example when

- a player killed a mob in the moment it picked something up, turned into another mob or went through a portal,
- two stacks or orbs merged while a mob took one of them, or several mobs died next to the same orb,
- an item was the first in a chunk section that another item just left. No hopper or player found it then, and it
  wasn't saved,
- two mobs broke, took or placed the same block, or an explosion hit it at the same time,
- two copper golems, or one and a hopper minecart, used the same chest.

Now one of the two comes first, as in vanilla. An item that merges or falls into a hopper in the moment it grows older,
vanishes or is picked up is covered too, because in this pack dropped items also tick on the threads of Async.
`scripts/test_drops.py --async` (in CI) lets each of these pairs happen at the same time 1,000 times and counts afterwards.
With `-Ddropindex.guards=false` it shows what gets lost otherwise. Without Async none of this is active. The test then lets water carry about 106,000 items around for 3,000 ticks, past hoppers and
piglins that pick them up, and all of them have to be there afterwards.

**Dropped items on several cores.** Async ticks items on the server thread by default, because they merge. In a farm with
5,000 to 7,000 loose items they took about 40 % of that thread's time. With the guards above they can tick on the other
threads, so this pack takes `minecraft:item` out of `synchronizedEntities`. That starts at 1,000 items in a dimension, fewer
tick on the server thread in vanilla's order (`-Ddropindex.parallelItems=<count>` in the start command changes the number). Hoppers, pressure plates, tripwire and other
blocks that change when an item touches them wait until all entities are done and then get their turn on the server thread,
in the same tick. Items also remember for one tick how high the water is at a place and where it flows, instead of looking
at up to nine blocks again for each item.

What differs from vanilla: from 1,000 items on, they tick in a changing order, as mobs do with Async, so which of two stacks takes in the other
or goes into a hopper first can change from run to run. No item is lost, copied or removed early. To go back, run
`async config synchronizedEntities add minecraft:item`. Servers that were installed before mobs and items shared the
threads keep their own setting and switch it on with `async config synchronizedEntities remove minecraft:item`.

`-Ddropindex.enabled=false` in the start command switches the search off. The fix for Async stays on.

---

## What is not parallel, and why

Some work cannot be safely parallelized with any existing mod. It stays on the
main thread:

* **Redstone, block entities (hoppers, furnaces, pistons...), scheduled block and fluid ticks.**
  Their results depend on a strict update order: redstone timing, hopper
  item order, and piston and observer chains. Running them in parallel would change behavior and break
  contraptions or duplicate/delete items. No maintained Fabric mod does this safely, and
  this pack does not try to.
* **Player actions, commands, chunk tickets, world border, raids, the game loop itself.**
* Inside Async: **TNT, XP orbs** (`synchronizedEntities`), **minecarts** (forced by Async) and fewer than 1,000 dropped
  items tick on the main thread.
* **Random ticks** (crop growth, leaf decay...) and **mob spawning** *can* run in parallel
  through Async, but both are **off by default** (experimental). See "Thread tuning" below.

So a world full of mobs or a burst of chunk generation spreads over all cores.
A huge redstone/hopper build still costs main-thread time. Check it with `/spark profiler`.

---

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

---

### Run saved scripts from Crafty

[crafty/](crafty/README.md) adds two tabs to Crafty: Scripts runs text files with commands, and Performance shows graphs,
warnings and checked backups.

## Thread tuning

Target hosts have 4 to 8 cores. The goal is that **cores go where the load is**:

* Each parallel pool may use up to **about cores − 1** threads, so a single busy workload
  can use almost the whole CPU while one core stays free for the main thread, GC and networking.
* The pools **overlap on purpose** (3 + 3 threads on 4 cores). Entity ticking happens
  every tick, inside the tick, while the main thread waits for it. Chunk and lighting work comes in bursts
  (exploration, `/chunky`). The OS scheduler gives cores to whichever pool has work.
  C2ME's workers also run at reduced priority (`SCHED_BATCH`), so when both pools want the same core,
  the tick (main thread + Async) wins.
* There are only **two** pools to size, not three: with C2ME installed, ScalableLux's
  lighting runs on C2ME's executor (C2ME's `c2me-threading-lighting` module merges the
  pools; the log says "externally managed mode"). `scalablelux.properties` is then ignored.

| Logical CPUs | Async (auto) | C2ME + lighting (shipped expression) | Recommended pin (`worker_threads`) |
|---|---|---|---|
| 4 | 3 | 3 | 3 |
| 6 | 4 | 5 | 5 |
| 8 | 6 | 7 | 7 |
| 8 cores / 16 threads (SMT) | 12 | 15 | 7 to 11 (test with spark) |

### The one place to change it

[`modpack.toml`](modpack.toml) → `[tuning] worker_threads`:

* `0` (default) = auto. C2ME uses `max(1, min(cpus - 1, (mem_gb - 0.5) * 3))`; Async uses its own
  auto value of `floor(cpus / 1.3)`. The same zip then fits any host.
* `N` = both pools get exactly N threads. `build.py` writes N into the two files below.
  You can also build once with `python scripts/build.py --worker-threads 7`.

### Changing it on a running server (per file)

| File | Setting | Notes |
|---|---|---|
| `config/async.toml` | `maxThreads = -1` (auto) or `N` | Then run `async config reload`, or restart. Clamped to the cpu count. |
| `config/c2me.toml` | `globalExecutorParallelism = "default"` (uses the expression) or `N` | A plain number overrides `defaultGlobalExecutorParallelismExpression`. Restart needed. This also sizes **lighting**. |
| `config/scalablelux.properties` | `parallelism` | **Ignored** while C2ME is installed. |
| `config/vmp.properties` | none | Netty event loops size themselves from the cpu count. |

Each file explains the reasoning in its header comments. Async, VMP and Minecraft re-save their
files on start and drop custom comments. That's why the explanations are also here.

### Experimental Async options (off by default)

```
async config setAsyncEntitySpawn true     # parallel mob spawning (not with Carpet's lagFreeSpawning)
async config setAsyncRandomTicks true     # parallel random ticks: experimental, back up first
```

Both commands save to `config/async.toml`. Measure before and after with `spark tps` and `async stats entity 10 200`.

### Lithium

`config/lithium.properties` switches off two parts. `mixin.ai.task.launch=false` keeps villagers, piglins and mobs
with the same kind of AI exactly on vanilla's timing ([PARITY.md](PARITY.md)). Async needs `mixin.alloc.chunk_random=false`, and it
already applies it automatically through its `lithium:options` metadata (the log says
`1 override(s) found`). It's in the file too, so it stays off. No other Lithium option has to be disabled
for these versions of Async, C2ME or ScalableLux: Async ships its own locking for Lithium's
entity-movement trackers, block-change trackers and item lists.

### Expected warnings

On every start, the log shows two `Cancelled mixin com.ishland.c2me...` warnings. Async deliberately cancels
two of C2ME's thread-safety **detectors**, because Async's off-thread entity ticking would trip them.
They are not errors, and the CI smoke test allows exactly these two.

---

## server.properties

Performance-related values, and why:

* `simulation-distance=10` (vanilla default, 6 in older versions of this pack): mobs, crops and redstone run
  as far from a player as in vanilla. That is the expensive per-chunk work and, apart from entities, stays on the
  main thread. A server with many players far apart can lower it on the settings page of the dashboard: 6 gives
  13×13 ticking chunks per player, instead of 21×21. Updates keep the value of an existing server.
* `view-distance=10`: chunks beyond the simulation distance are only loaded, lit and sent.
  That's C2ME and ScalableLux work on worker threads, so it's cheap for the main thread.
* `sync-chunk-writes=true` (vanilla default) is kept for safety on crashes and power loss.
* `difficulty=normal` and the MOTD are cosmetic. `management-server-secret` is not shipped:
  the server generates its own.

## JVM flags

See [`jvm-flags.txt`](jvm-flags.txt): Aikar-style **G1** plus `-XX:+UseCompactObjectHeaders` on Java 25,
with the reasons for choosing it over generational ZGC on 4 to 8 cores, RAM sizing, and the exact Crafty command.

---

## Compatibility notes

Don't add these to this pack:

* **Other entity-threading mods** (for example TickWeave or C3H6N6O6) next to Async: they conflict.
* Mods that Async declares incompatible: **Moonrise**, **Open Parties and Claims**, **Accelerated Recoiling**.
* Mods that C2ME breaks or conflicts with: Tic-Tacs, OptiFabric, DynView, BetterChunkLoading.
  Don't add Starlight or Phosphor either: ScalableLux replaces them.
* Carpet's `lagFreeSpawning` rule together with Async's async spawning.

Extra mods I looked at and left out: none clearly helped without overlapping these or
changing vanilla behavior. ServerCore changes gameplay mechanics, and Krypton overlaps with VMP's
networking changes and is untested with it. Add mods one at a time, watch the log, and run the
smoke test (below).

---

## Repository layout

```
modpack.toml              single source of truth: MC/Java/Fabric versions, mods + pins + sha512, thread knob
server/                   copied into the zip: config/, server.properties, eula.txt (eula=false)
scripts/build.py          modpack.toml -> dist/<zip>, server.jar, SHA256SUMS, release-notes.md (fails on any hash mismatch)
tests.toml                the tests CI runs
scripts/plan_tests.py     picks the tests CI still has to run
scripts/release_version.py decides in CI whether a run publishes a release
scripts/update.py         finds newer compatible builds on Modrinth/Fabric and rewrites modpack.toml
scripts/build_launcher.py builds server.jar: Fabric launcher + all pack files + launcher/
scripts/test_update.py    updates an old server folder through server.jar and checks what is kept (used by CI)
scripts/build_dashboard.py compiles dashboard/ and crowd/ with javac (no Gradle: MC 26.x is unobfuscated)
scripts/smoke_test.py     boots the zip headless and checks it (used by CI)
scripts/test_loadtests.py runs /loadtest and /mobtest, checks that they clean up (used by CI)
scripts/test_crowd.py     compares mob behavior with and without mobcrowd, bit for bit (used by CI)
scripts/test_compat.py    runs mobcrowd together with other mods from Modrinth (by hand)
scripts/build_crowd_release.py builds mobcrowd as its own jar and checks what a release needs
crowd/                    source of the mobcrowd mod; crowd/test is its test helper and never shipped
dashboard/                source of the perfdash in-game dashboard mod
launcher/                 source of PackLauncher, server.jar's main class (unpacks an update)
UPDATING.md               one-button updates in Crafty
schematics/               farm schematics for Litematica with building guides (not part of the pack)
crafty/                   Scripts and Performance tabs for Crafty (installer, not part of the pack)
jvm-flags.txt             JVM flags + Crafty command
.github/workflows/        build.yml (CI + releases), update-check.yml (weekly update PR),
                          release-crowd.yml (mobcrowd as its own download, only starts by hand)
```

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
* **Release:** raise `[pack] version` in [`modpack.toml`](modpack.toml), usually in the pull request with the change.
  Once that is on `main`, CI builds the files, creates the tag and publishes the release. That takes about a
  minute if the pull request was up to date with `main`, because its test results still count. Otherwise the
  affected tests run again first. If a test fails, nothing is published. Without a new version number, nothing
  is released. Several merges in a row are fine: each new version gets its release, and only the highest
  version becomes "latest".

## CI checks

`build.yml` runs on every push, PR and tag:

1. **build**: downloads every file and verifies it against `modpack.toml` (sha512 for mods, sha256
   for the Fabric launcher), builds the zip, and checks `SHA256SUMS`.
2. **The tests in [`tests.toml`](tests.toml)**, each in its own job, all at the same time (Java 25):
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
   * **parity-mechanics, parity-chance**: `test_parity.py` compares the pack with vanilla tick by tick, see [PARITY.md](PARITY.md).
3. **release** (only on `main` with a new `[pack] version`, and only if every test passed): creates the tag, attaches the zip, `server.jar`, `server.jar.sha256` and `SHA256SUMS` and uses the version table as release notes. The release goes public after its files are attached.

A test that already passed with exactly the same input isn't repeated. The input is every file in the repo that
can change its result, plus the JDK version; `python scripts/plan_tests.py --list` shows the files. That way the
run on `main` reuses the results of the pull request, and a change to the README runs no test at all. The job
summary links to the run where a skipped test passed. To repeat all of them, start the **build** workflow by hand
on the Actions page.

**Add a test:** write a script that exits with 0 if it passed and add an entry to `tests.toml`. The workflow
doesn't change, and releases wait for the new test automatically. Keep it under about 4 minutes or split it.
