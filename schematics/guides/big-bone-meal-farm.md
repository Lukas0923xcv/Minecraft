# Big bone meal farm

Skeletons spawn on stripes of slime blocks with cobblestone ends on the Nether roof above a soul sand valley. Every 3 seconds pistons slide all stripes one block to the side. The skeletons fall at least 24 blocks onto hoppers and die. Each bone makes 3 bone meal. You stand on a scaffolding above the farm and do nothing. No clicking, no mobs to bring, no light or time of day to care about.

Size 42 x 122 x 21 blocks (the farm itself is 59 high, the rest is scaffolding), 2,660 blocks. 8 equal floors. One player, who only has to be there. Building effort: 3 of 5.

| File | What it is |
|---|---|
| [`big-bone-meal-farm_5400-bone-meal-per-hour_medium`](../big-bone-meal-farm_5400-bone-meal-per-hour_medium.litematic) | the whole farm |
| [`big-bone-meal-farm-one-floor`](../parts/big-bone-meal-farm-one-floor.litematic) | one floor, 182 blocks, you need 8, each 4 blocks above the last |
| [`bone-crafter`](../parts/bone-crafter.litematic) | 7 blocks, turns bones into bone meal, stands anywhere |

## Rate (26.3, measured locally, in the chests)

In a run of one full hour the first 55 minutes gave 1,732 bones and 1,886 arrows per hour. After that the lowest chest was full and the next items filled the hopper before the third chest, which the test didn't count. Shorter runs of 5 to 10 minutes in four soul sand valleys gave 1,820 to 2,300 bones per hour. Plan with about 1,800 bones, 5,400 bone meal. You also get about 1,800 arrows and a few ender pearls.

The [oak farm](oak-farm.md) uses about 4,000 bone meal per hour and the [nether tree farm](nether-tree-farm.md) about 2,400. So one hour here feeds the oak farm for about 1 hour 20 minutes, or the stem farm for more than 2 hours. You can't stand at both, so collect first and cut wood later.

| Bone meal from | Per hour | Player | Blocks |
|---|---|---|---|
| this farm | about 5,400 | waits | 2,660 |
| [big mob farm](big-mob-farm.md) | about 7,400, plus gunpowder, string and more | waits, ocean only | 4,783 |
| the [bone meal farm](bone-meal-farm.md) | 1,519 | none | 10, needs 15,573 crops |

If you already have the big mob farm, you don't need this one. The bone crafter alone is enough then.

Plants can't replace it. Bone meal on moss gives back about half of itself when the plants are composted (calculated from the game's chances, not tested). It only pays with the moss blocks too, and somebody has to mine those.

## If you built it before 31.12.2026

Leave it as it is. The two end blocks of every stripe used to be slime. Cobblestone does the same job, so a new farm needs 720 slime blocks instead of 880, which is 1,440 slime balls less. The number of blocks stayed the same.

## Where to build

On the Nether roof (bedrock at Y 127), where F3 shows `soul_sand_valley`. The biome on the roof is the same as below it. The whole slab roof, 40 x 21 blocks, should lie in the valley. What lies around it doesn't matter. The lowest layer of the file goes on the bedrock, at Y 128.

The way onto the roof: ladder to Y 126 under a spot where only the top layer is bedrock, look straight up, throw ender pearls. In a test it took 4 pearls and cost 3 to 5 hearts. Then build a portal on the roof.

## Building order

Layer numbers are those of the Litematica file, layer 1 is Y 128. East and west as in the file: the chests and the clock are in the west.

1. Scaffolding column, 122 high. It is your way to every floor and the waiting spot.
2. Layers 1 to 4: four double chests as steps, a hopper pointing west under each of the first three. Then the hoppers of layer 4: first the row in the middle, all pointing west to the chests, then the 20 lines that point to this middle row. Sneak while you click.
3. First floor, slime in layer 28. Per floor: 29 furnaces in a row one layer above the slime, 10 sticky pistons that face east, redstone and one repeater (on 1) on the furnaces, the two blocks and two torches at the west end, then the stripes, 10 of them, each 11 long: cobblestone at both ends, 9 slime blocks between.
4. The other 7 floors, each 4 layers higher. The block at the west end stands on the torch of the floor below. In the finished tower the torch beside each redstone line is off and the pistons are in.
5. Slab roof in layer 59, bottom slabs only, 5 blocks wider than the farm on all sides. Don't make it smaller. The game picks spawn heights below the highest block of each column, so the wide roof brings about a third more skeletons. It also keeps ghasts out.
6. The clock in the west, layers 26 and 27: 12 blocks, one torch on the side, 2 redstone, 8 repeaters, all on 4. Leave out the repeater right beside the tower.
7. Set that last repeater. The clock starts by itself. To stop the farm, take the same repeater out and wait until the stripes are back.

The row above the slime has to be furnaces, obsidian or something else that slime can't pull. With cobblestone there the pistons jam. The cobblestone at the ends of the stripes is meant to move along. Furnaces don't get fuel, they are just cheap blocks.

Skeletons also spawn while you build, on finished floors more than 24 blocks away from you. Carry a shield. Until the slab roof stands, ghasts can spawn on the top floor.

## Using it

Stand on top of the scaffolding (feet at Y 250). Y 240 to 254 gave the same rate. I didn't test lower spots. By the game's rules the Nether below you then comes into range, and its mobs take the farm's places.

The four double chests hold about 3.5 hours of bones and arrows. The lowest one fills first. When they are full, new items are lost, and the farm goes on when you empty them. One or two endermen may stand on the bedrock below. Don't look at them.

Keep bones as bones, they need a third of the space. For bone meal put them into the bone crafter: upper chest bones, lower double chest bone meal, 3 per bone, about 450 bones per minute. In the crafter's window click 8 of the 9 fields so that they are locked and only the first is open. Not more than 18 stacks of bones at once, then empty the lower chest. If it is full, the crafter throws bone meal on the ground.

## Tested and not tested

The cobblestone ends, 31.12.2026, in one valley with skipped time: 1,600 and 1,840 bones per hour in two runs of 20 minutes. The old version gave 1,670 in 20 minutes and 1,850 and 1,940 in two runs of 10 minutes at the same place, so there is no clear difference. A restart, full chests and emptying them were fine. All 720 slime blocks were still in place afterwards, and every block set singly gave no difference to the file. The other tests below were done with stripes made only of slime.

Tested on a local 26.3 server with Carpet, on Normal, with an idle fake player, natural spawning and skipped time:
- Four soul sand valleys in three generated worlds, one of them small (about 110 blocks wide).
- One run of a full hour.
- Every block set singly with normal block updates in this order: no difference to the file, and it ran.
- A server restart, full chests, then emptying them.
- 6 floors gave 1,356 bones per hour, 12 floors about 2,120, 8 floors about 1,950 to 2,080 in the same place. More than 8 isn't worth it.
- The player at the waiting spot took no damage. 5 to 8 ms per tick for the test server.
- The bone crafter with 18 stacks and a restart.

On a real server with speed mods, 30.12.2026: 331 bones and 361 arrows in 10 minutes, 362 and 348 in the same local test.

On a real server with speed mods, 31.12.2026, this version, flat desert, Easy: 304 bones and 342 arrows in the first 10 minutes, 334 and 320 in the same local test.

Tried on 31.12.2026 and dropped: a faster clock gave no more bones, and 6 floors with a slab roof 8 or 11 blocks wider gave 1,370 to 1,730 per hour, so they save too little.

Not tested: building it by hand as a player, fights while building.

## Materials

[`big-bone-meal-farm_5400-bone-meal-per-hour_medium`](../big-bone-meal-farm_5400-bone-meal-per-hour_medium.litematic):

| Item | Number | Stacks | Per floor |
|---|---|---|---|
| slime block | 720 | 11.3 | 90 |
| cobblestone slab (any stone slab) | 818 | 12.8 | |
| hopper | 233 | 3.6 | |
| furnace | 232 | 3.6 | 29 |
| redstone | 226 | 3.5 | 28 |
| cobblestone | 188 | 2.9 | 22 |
| scaffolding | 122 | 1.9 | |
| sticky piston | 80 | 1.3 | 10 |
| redstone torch | 17 | 0.3 | 2 |
| repeater | 16 | 0.3 | 1 |
| chest | 8 | 0.1 | |

720 slime blocks are 6,480 slime balls. The cobblestone includes the 160 ends of the stripes: there it has to be a block that slime can pull, not obsidian or furnaces. The hoppers and pistons need about 1,250 iron, the furnaces 1,856 cobblestone.

[`bone-crafter`](../parts/bone-crafter.litematic): 3 chests, 2 observers, 1 crafter, 1 hopper.
