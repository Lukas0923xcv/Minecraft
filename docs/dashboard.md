# In-game dashboard (perfdash)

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

## Pages: start page and history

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

## Lag finder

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

## Settings

**G** > **Dashboard** > **Settings**, or `/dashboard settings`, lists the settings worth changing with their current
value, the pack's default and vanilla's: simulation and view distance, how far mobs are visible, the pause when
nobody is online, what Async runs on several cores, and the settings of the dashboard and `/mobtest`. A star marks
values with which the game plays differently from vanilla. All changes apply at once and are saved.

This is for operators of level 4 only, which is the default for `/op`. In the console:
`dashboard settings simulation-distance 8`, or `reset` instead of a number for the pack's default.

## More about the live panel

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
