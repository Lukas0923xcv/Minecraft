# Load lab: what slows a server down after crowded mobs

Unfinished measuring scripts, kept on this branch. They start a copy of the built pack in a flat world, add a load
step by step and print the time per tick. Nothing here is part of the pack or of CI.

    python3 scripts/build.py                          # Java 25 needed; JAVA_BIN picks another java
    python3 scripts/lab/mkbase.py                     # once: unpacks the pack to $MC_LAB (default /tmp/mc-lab)
    python3 scripts/lab/entities_hoppers.py swords pack 0,1        # job, mode, CPU cores (optional)
    scripts/lab/queue.sh 0,1 entities_hoppers:xp:pack entities_hoppers:xp:vanilla    # several, one after the other

* Jobs in `entities_hoppers.py`: `swords`, `water`, `partial` (stacks that can't merge), `xp`, `hoppers`.
  In `carts_villagers_redstone.py`: `carts`, `villagers`, `redstone`, `sorters`, `overhead` (fixed redstone and hoppers,
  to compare modes). In `farm_players_chunks.py`: `farm`, `farmslow`, `farmfast`, `portals`, `portalblocks`, `players`,
  `spread` (players apart, mob spawning off and on), `explore`, `exploreflat`.
  `lithium_item_merging.py check pack|vanilla|itemmerge` shows that Lithium's experimental option merges other stacks
  together than vanilla does.
* The jobs in `farm_players_chunks.py` need `labtool/`, a server mod for local tests: `python3 scripts/lab/build_labtool.py`.
  Its simulated players come from the `load-tests` branch.
* Modes: `pack`, `vanilla` (all speed mods off), one mod off (`nolith`, `noasync` with mobcrowd, `noc2me`, `novmp`,
  `nocrowd`), one mod alone (`onlylith`, `onlyasync`, `onlyc2me`), `itemmerge` (pack with Lithium's experimental option).
* Time per tick comes from `tick sprint`, after a warm-up; players and chunks are measured at 20 ticks per second.
  With two servers at once, give each its own cores. More than that spoils the numbers.
* Each job writes its log, its numbers as JSON and a `dashboard profile` to `$MC_LAB/out`. `Lab.spark()` also saves a
  spark profile to a file. Never use spark commands that upload.
* Items and XP orbs disappear after 6,000 ticks, which a sprint reaches quickly.
* `explore` with two cores mostly shows that generation takes the cores from the main thread.
