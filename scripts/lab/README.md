# Load lab: what slows a server down after crowded mobs

Unfinished measuring scripts, kept on this branch. They start a copy of the built pack in a flat world, add a load
step by step and print the time per tick. Nothing here is part of the pack or of CI.

    python3 scripts/build.py                          # Java 25 needed; JAVA_BIN picks another java
    python3 scripts/lab/mkbase.py                     # once: unpacks the pack to $MC_LAB (default /tmp/mc-lab)
    python3 scripts/lab/entities_hoppers.py swords pack 0,1        # job, mode, CPU cores (optional)
    scripts/lab/queue.sh 0,1 entities_hoppers:xp:pack entities_hoppers:xp:vanilla    # several, one after the other

* Jobs in `entities_hoppers.py`: `swords`, `water`, `partial`, `xp`, `hoppers`.
  In `carts_villagers_redstone.py`: `carts`, `villagers`, `redstone`, `sorters`.
* Modes: `pack`, `vanilla` (all speed mods off), `nolith` (without Lithium), `noasync`.
* Time per tick comes from `tick sprint`, after a warm-up. With two servers at once, give each its own cores.
* Each job writes its log, its numbers as JSON and a `dashboard profile` to `$MC_LAB/out`. `Lab.spark()` also saves a
  spark profile to a file. Never use spark commands that upload.
* Items and XP orbs disappear after 6,000 ticks, which a sprint reaches quickly.

State: `swords`, `partial` and `hoppers` ran through. `xp` ran before its values were varied enough, so its high counts
need a new run. In `redstone` the observer and repeater clocks work; dust lines and pistons were changed and not checked.
`sorters` never got past building its blocks. `carts` only got as far as 2,000 plain minecarts. `water` and `villagers`
have not run yet.
