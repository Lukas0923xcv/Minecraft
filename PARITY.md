# Does the pack play like vanilla?

Tested on 23.12.2026 with Minecraft 26.3 and the mod versions in `modpack.toml` of that day. Each test builds the same small
worlds with commands on a vanilla server and on the pack, gives both the same random numbers and compares what happens.

| | Result |
|---|---|
| Redstone, pistons, hoppers, item sorters, furnaces, dropped items, XP orbs, water and lava | Identical, with every mod on |
| Mobs, villagers, farms, mob spawning, TNT, crops | Mostly not identical step by step. The averages over 40 runs show no difference |
| Minecarts next to animals | Not identical with Async |
| Mob AI with Lithium | One real difference found: some mobs switched to a new activity one tick late. Switched off since |
| Mobs with Async | Mobs act in a changing order, which vanilla never does |
| World generation | Differs from vanilla about as much as vanilla differs from itself |

So the pack is not bit for bit vanilla. In these tests the differences stay within chance, except for the ones listed under
"What differs".

## What was compared

**Tick by tick.** The records hold every block change in order, the content of all containers and the position, motion, health and
saved data of every entity. Two sides count as identical if all of that is the same until the end. One seed per world, 300 to
6,000 ticks; the mob worlds also ran with a second one while looking for causes. Vanilla against a second run of vanilla was identical in all 37 worlds, so any difference comes from the mods.

| Worlds | Whole pack | Pack without Async, same dice (see below) |
|---|---|---|
| Redstone clocks and dust, pistons and flying machines, hoppers with item sorters, items in a water stream over hoppers, dropped items, XP and mending, water and lava | identical | not run, the whole pack is identical |
| 18 random heaps of redstone parts | identical | not run, the whole pack is identical |
| 2 random heaps that contain TNT | different | identical |
| Trading, villagers with jobs and children, Nether portals | identical | identical |
| TNT, crops and trees, 38 kinds of mobs, breeding, iron farm, natural spawning, zombified piglins, minecarts | different | identical |

The minecart world has a pig and a cow on the rails. Carts tick on the main thread and those two don't, so with Async they probably
meet the carts at another moment. The first difference is a detector rail that switches one tick earlier.

**Without a mod loader.** The helper mod of this test needs Fabric Loader, also on the vanilla side. To check that this is still
vanilla, redstone, pistons, fluids and six heaps also ran on Mojang's own `server.jar`. All blocks at the end were identical on
Mojang's server, the vanilla side and the pack.

**World generation.** 144 chunks per dimension with one seed. All biomes were identical, and so was the End. In the Overworld and
the Nether, blocks differ where trees, ore or basalt of two chunks meet, because the result depends on which chunk is finished
first. That also happens between two runs of vanilla:

| Blocks that differ from the first vanilla run | second vanilla run | third vanilla run | pack |
|---|---|---|---|
| Overworld, first try | 1,955 | 2,268 | 2,716 |
| Overworld, second try | 3,856 | 5,224 | 4,825 |
| Nether, first try | 4,594 | 635 | 2,071 |
| Nether, second try | 7,899 | 474 | 7,922 |

## Averages where chance decides

40 runs per side with the whole pack, Async included. Every run has its own seed and fresh ground. ± is the 95 % range of the
average. The second vanilla column shows how far two sides that are the same can be apart.

| World | At the end | vanilla | vanilla again | pack |
|---|---|---|---|---|
| TNT | blocks left | 2257.4 ± 14.6 | 2256.9 ± 17.7 | 2264.3 ± 16.2 |
|  | items dropped | 697.1 ± 45.0 | 679.3 ± 48.4 | 678.1 ± 44.2 |
| Crops | wheat, carrot, potato and beetroot growth | 278.3 ± 5.3 | 282.2 ± 5.1 | 280.0 ± 4.1 |
|  | pumpkins and melons | 1.05 ± 0.31 | 0.95 ± 0.34 | 1.05 ± 0.28 |
|  | sugar cane | 26.0 ± 0.6 | 26.2 ± 0.6 | 26.2 ± 0.6 |
|  | cactus | 13.5 ± 0.4 | 13.4 ± 0.5 | 13.3 ± 0.4 |
|  | bamboo | 39.1 ± 1.4 | 36.3 ± 1.5 | 39.8 ± 2.3 |
|  | nether wart growth | 62.6 ± 2.1 | 61.4 ± 2.0 | 60.8 ± 1.9 |
|  | kelp | 25.2 ± 1.2 | 25.2 ± 1.0 | 24.1 ± 1.2 |
|  | logs of grown trees | 13.2 ± 2.0 | 11.1 ± 2.0 | 10.9 ± 2.5 |
|  | leaves | 119.4 ± 17.5 | 102.1 ± 17.1 | 103.2 ± 24.5 |
|  | amethyst buds | 1.77 ± 0.37 | 1.50 ± 0.32 | 2.05 ± 0.35 |
| 38 kinds of mobs | mobs alive | 45.0 ± 0.9 | 45.0 ± 0.9 | 45.8 ± 0.9 |
|  | items dropped | 49.3 ± 2.5 | 48.5 ± 1.7 | 48.8 ± 2.4 |
| Breeding | young animals | 12.0 ± 0.0 | 12.0 ± 0.0 | 12.0 ± 0.0 |
| Villagers | villagers | 8.80 ± 0.13 | 8.78 ± 0.13 | 8.80 ± 0.13 |
|  | employed | 6.00 ± 0.00 | 6.00 ± 0.00 | 6.00 ± 0.00 |
|  | ripe wheat growth | 110.8 ± 1.3 | 109.5 ± 1.3 | 109.4 ± 1.7 |
| Iron farm | iron ingots | 40.0 ± 0.7 | 40.3 ± 0.9 | 40.0 ± 0.9 |
|  | poppies | 9.80 ± 0.64 | 9.47 ± 0.78 | 9.85 ± 0.79 |
| Natural spawning | zombie | 14.9 ± 1.3 | 16.3 ± 1.5 | 16.6 ± 1.3 |
|  | skeleton | 18.9 ± 1.5 | 18.5 ± 1.1 | 16.9 ± 1.2 |
|  | creeper | 17.0 ± 1.2 | 18.4 ± 1.4 | 18.1 ± 1.2 |
|  | spider | 18.0 ± 1.8 | 15.9 ± 1.4 | 17.3 ± 1.3 |
|  | enderman | 1.32 ± 0.35 | 1.10 ± 0.38 | 1.10 ± 0.39 |
|  | animals | 11.1 ± 1.0 | 10.1 ± 1.4 | 9.93 ± 1.61 |
| Zombified piglins | zombified piglins killed | 37.9 ± 0.9 | 39.1 ± 0.6 | 38.5 ± 0.7 |
|  | gold nuggets | 67.0 ± 2.9 | 69.4 ± 2.5 | 68.8 ± 2.8 |
|  | gold ingots | 2.23 ± 0.50 | 2.08 ± 0.35 | 2.00 ± 0.47 |
|  | rotten flesh | 66.7 ± 2.9 | 70.3 ± 2.4 | 67.1 ± 2.8 |
|  | golden swords | 4.00 ± 0.75 | 4.10 ± 0.56 | 3.83 ± 0.57 |
|  | player XP | 269.1 ± 7.2 | 276.3 ± 4.8 | 271.3 ± 6.1 |

A permutation test, corrected for the number of comparisons (Holm), finds no difference between vanilla and the pack: p is 1 for
every line. Anything below 0.01 would count as a difference. Minecarts have no averages, because chance plays no part there.

## What differs

**Other dice.** These parts use the random numbers in another order, so the same seed gives another result. For random ticks,
explosions and particles the code gives the same odds as vanilla. For the other two there are only the averages above, which agree.
A player can't notice a different roll of fair dice.

| Mod | Part | What it does |
|---|---|---|
| Lithium | `world.chunk_ticking.random_block_ticking` | Rolls among the blocks that can grow instead of all blocks |
| Lithium | `world.explosions.block_raycast` | Lists the blocks of a crater in another order before they are shuffled |
| Lithium | `entity.sprinting_particles` | Skips the roll for particles a server doesn't show |
| Lithium | `ai.task.run` | Goats and frogs choose their jump with another formula |
| Lithium | `ai.poi` | Finds beds and work places with another search. The exact cause of the difference was not traced |
| C2ME | chunk loading | Chunks are ticked in another order. Vanilla's order depends on how the chunks were loaded, too |

**One tick late (Lithium, `ai.task.launch`).** When a villager panics, vanilla starts the first panic behaviors in the same tick.
With this part of Lithium the villager finished that tick with its old behaviors and panicked in the next one, 0.05 seconds later.
The same code runs for every mob with this kind of AI, such as piglins, axolotls and wardens. Zombified piglins don't use it. The iron farm gave
the same amount of iron. The pack now sets `mixin.ai.task.launch=false` in `config/lithium.properties`, which brings back vanilla's
behavior. Pack 1.14.0 and older still have the late tick. The averages above were measured with it.

**"On the ground" for one tick (VMP).** VMP skips some moves of length zero. In one run an axolotl counted as on the ground for
a moment, in vanilla it did not. Nothing followed from it.

**Order of the mobs (Async).** Mobs tick on several threads at once, so who moves first changes from tick to tick, and two runs
with the same seed differ. Since dropindex 1.3.0, dropped items do the same once there are 1,000 in a dimension, see
[Piles of drops](docs/mods.md#piles-of-drops-dropindex). Since mobcrowd 1.9.1 players always tick before the mobs, so a hit by Carpet's player no longer
lands before or after a mob's move by chance. Async is what makes large mob farms fast. [docs/mods.md](docs/mods.md#crowded-mobs-mobcrowd) says how to switch it off.

**Simulation distance below 10 (C2ME).** With `simulation-distance=6`, vanilla lets mobs spawn in 208 chunks around a player,
C2ME only in the 169 that are ticked. The other 39 are 7 chunks away. With 10, the pack's default and vanilla's, the chunks are the
same. Servers installed with an older version of the pack keep 6 until someone changes it.

## What this doesn't show

* Tick-by-tick results are for one seed and the worlds in `parity/scenarios.py`. Something that isn't built there isn't tested.
* The averages can miss small differences. The ± values show how small: a real difference well below them would not be seen.
* The mod dropindex joined the pack in 1.14.0, after most of these runs. The two checks that run in CI were repeated with it and
  passed. The averages, the world generation and the comparison with Mojang's server were not repeated.
* Not tested: raids, sculk sensors and wardens, fishing, the ender dragon and wither, several players, lag, and long runs.
* The machine had 4 cores, so Async used 3 threads. More threads mix the order of the mobs more.

## Run it yourself

Needs Python 3.11 and JDK 25. The helper mod in `parity/probe` is never part of the pack.

```bash
python scripts/test_parity.py mechanics --strict --sides pack
python scripts/test_parity.py chance --strict --sort-chunks --sides again same-dice
python scripts/test_parity.py --stats 40 --sides again pack
python scripts/test_parity_world.py mojang
python scripts/test_parity_world.py worldgen
```

The first two run in CI for every pull request that changes the pack. "Same dice" is the pack without Async and without the five
Lithium parts in the table above, with chunks ticked in the same order on both sides. If a mod update brings a new difference, that check
fails. The other three take longer and are run by hand.
