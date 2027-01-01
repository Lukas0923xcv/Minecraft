# Threads, settings and compatibility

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

[`modpack.toml`](../modpack.toml) → `[tuning] worker_threads`:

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
with the same kind of AI exactly on vanilla's timing ([PARITY.md](../PARITY.md)). Async needs `mixin.alloc.chunk_random=false`, and it
already applies it automatically through its `lithium:options` metadata (the log says
`1 override(s) found`). It's in the file too, so it stays off. No other Lithium option has to be disabled
for these versions of Async, C2ME or ScalableLux: Async ships its own locking for Lithium's
entity-movement trackers, block-change trackers and item lists.

### Expected warnings

On every start, the log shows two `Cancelled mixin com.ishland.c2me...` warnings. Async deliberately cancels
two of C2ME's thread-safety **detectors**, because Async's off-thread entity ticking would trip them.
They are not errors, and the CI smoke test allows exactly these two.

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

See [`jvm-flags.txt`](../jvm-flags.txt): Aikar-style **G1** plus `-XX:+UseCompactObjectHeaders` on Java 25,
with the reasons for choosing it over generational ZGC on 4 to 8 cores, RAM sizing, and the exact Crafty command.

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
[smoke test](development.md#build-locally).
