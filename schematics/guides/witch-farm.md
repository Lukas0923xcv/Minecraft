# Witch farm for redstone

Witches spawn on three dark floors in the place of a swamp hut. Every 23 seconds dispensers pour water over the floors. It pushes the witches into a trench and on into a cell with 24 minecarts, where they are crushed. You stand 123 blocks above, so that caves below don't take the places of the witches. No clicking.

Size 26 x 133 x 13 blocks, 10 high without the scaffolding. 947 blocks, 123 of them scaffolding. One player. Building effort: 3 of 5. The hard part is finding a swamp hut. The redstone is small and all in one spot.

## Rate (26.3, measured locally, in the chests)

About 1,700 to 2,450 redstone per hour at three real swamp huts, that is 280 to 410 witches, day and night. At night this needs torches on the dry land around the farm.

| Place | Day | Night, no torches | Night, with torches |
|---|---|---|---|
| Hut 1, water on one side, land on the other | 2,200 | 1,150 | 2,470 |
| Hut 2, mostly water | 2,030 | 2,250 | 2,050 |
| Hut 3 (turned file), more and higher land | 1,680 | 830 | 1,770 |

Each number comes from 1 to 2 hours of skipped time, so differences of about 10% are chance. In the flat world both files give the same: 1,860 per hour (normal) and 1,920 (turned), 2 hours each. An earlier version of this page had runs of 5 to 14 minutes, which were too short to compare huts.

Per 1,000 redstone you also get about 200 sticks and 50 to 70 each of glowstone dust, sugar, spider eyes, glass bottles and gunpowder.

## Where to build

Only at a swamp hut that the world made itself. An explorer map to a swamp hut from a cartographer, or `/locate structure minecraft:swamp_hut` if you allow yourself that, leads to one.

Press F3+G to see the chunk borders. The hut's area always starts in the north-west corner of a chunk (smallest x and z). Its height starts 1 block below the hut's floor and it is 7 high.

- Area 7 wide (x) and 9 long (z): use [`witch-farm_1700-to-2450-redstone-per-hour_medium`](../witch-farm_1700-to-2450-redstone-per-hour_medium.litematic). Lowest corner of the file: chunk corner x - 4, z - 3.
- Area 9 wide (x) and 7 long (z): use [`witch-farm-turned`](../parts/witch-farm-turned.litematic). Lowest corner: chunk corner x - 3, z - 15.
- Height of the lowest corner, both files: Y of the hut's floor planks minus 8.

The hut's porch and long side show which one you have. Check before building: the inside of the farm must lie on the hut's area. If it is one block off, you lose witches.

A good hut has mostly water around it. Look at the circle of 50 blocks around the hut: dry land is where other monsters spawn at night, and they take the places of the witches. Land higher than the hut counts more, because you stand far above and it is closer to you:

| Land above the hut's ground | Counts up to this far from your tower |
|---|---|
| 0 blocks | 35 blocks |
| 5 blocks | 49 blocks |
| 10 blocks | 59 blocks |
| 20 blocks | 76 blocks |

A hut with much land works too, it only needs more torches. By day the land makes little difference.

Note the chunk corner and the floor's Y before you tear down the hut.

## Building order

Directions are for [`witch-farm_1700-to-2450-redstone-per-hour_medium`](../witch-farm_1700-to-2450-redstone-per-hour_medium.litematic). In the turned file north becomes west, and east becomes north.

1. Kill the witch in the hut and tear the hut down completely. Put torches inside while you build and take them out at the end.
2. Dig: the trench (7 long, 1 wide, 2 deep), the minecart cell at its east end (2 deeper) and the pit for the chests beside it (6 deep). The file shows the cobblestone lining, leave it out where the ground is solid. In a swamp water may come in, so do the lining first there.
3. Floor in the ground. Full ground blocks can stay, planks are only needed where the ground is missing.
4. Chests, slabs over them and hoppers in the pit. The hopper of the cell points to the upper chest, the one between the chests points down. Sneak and put the rail on the cell's hopper.
5. Minecarts: put a dispenser facing down in the place of the sign, with a stone button on top. Fill it with 9 minecarts, press 9 times, fill again, until 26 are in the cell. Then remove the dispenser and set the sign. The sign keeps the water out of the cell. With 23 minecarts nothing dies.
6. The three floors with the dispensers. They face into the farm: stand on the floor and look north. Then the dust on top of them and the zigzag of glass and dust in the north-east corner. It only works with glass there.
7. Walls and roof. No light may come in.
8. The clock on the ground. Check the directions of the comparators and the observer in the file. Put 30 items into the hopper next to the first comparator (the western one). The redstone block starts to move back and forth.
9. One water bucket into each dispenser, and one bucket of water at the west end of the trench.
10. Look at the water. It must be on for about 6 seconds and off for about 17. If it is the other way round, press the button on the wall by the clock once.
11. Scaffolding and the glass cell on top.
12. Torches on all dry land around the farm, 12 blocks apart, up to 38 blocks out, and further on higher land (see the table above). Water needs none. At most 36 torches cover the 38 blocks. Without them the farm loses about half at night at huts with land around them. If the rate is low at night, look for dark land first.

Leave the scaffolding where the file has it. A tower 24 blocks to the side, over the water, gave nothing at all: the crushing cell was then more than 128 blocks away from the player, and the witches vanished there.

Put a lightning rod on the ground about 8 blocks from the farm, under open sky. Lightning destroys minecarts, and it can hit you on the tower. The cart cell lies deep, so the risk is small. The rod itself was tested for the [chicken farm](chicken-farm.md) and the [big bamboo farm](big-bamboo-farm.md), not here.

## Using it

Climb up and stand in the glass cell. Witches appear only while you are there or nearby. Close to the ground the farm hardly works, because cave monsters fill the limit.

The two double chests are full after about 2 hours. After that new items are lost, but the farm keeps running, and it goes on collecting once you empty them.

A player's kill isn't needed, so there is no XP.

## Tested and not tested

Tested on a local 26.3 server with Carpet, with a fake player and skipped time, at natural swamp huts in three normal worlds and three in a flat world: the finished files by day and night, a server restart, full chests and emptying them, placing the minecarts with the dispenser, the button. The player stayed at full health. 1.5 to 5 ms per tick for the whole test server.

In the tests the ground was levelled up to 24 blocks around the farm. A calculation from the game's spawn rules gives only about 3% less if you leave it as it is.

Not tested: building by a real player, digging in wet ground, more than 2 hours without a break, and servers with speed mods.

What failed first: the same farm with the player beside it gave 5,800 per hour in the flat world and nothing at a real hut. A 31 block drop instead of the minecarts worked by day but poorly at night, because the player had to stand lower.

## Materials

| Item | Count |
|---|---|
| Jungle planks | 504 (7.9 stacks), 63 of them are the floor in the ground |
| Scaffolding | 123 |
| Jungle slabs | 111 |
| Cobblestone | 106, less where the ground is solid |
| Redstone dust | 35 |
| Dispensers | 21 |
| Water buckets | 22 (21 for the dispensers, 1 for the trench) |
| Minecarts | 26 (24 are needed, 2 spare) |
| Glass | 20 |
| Ladders | 6 |
| Hoppers | 4 |
| Chests | 4 |
| Repeaters | 2 |
| Comparators | 2 |
| Sticky pistons | 2 |
| Observer | 1 |
| Block of redstone | 1 |
| Rail | 1 |
| Jungle sign | 1 |
| Stone buttons | 2 (1 only for placing the minecarts) |
| Torches | 2, plus up to 36 for the dry land around the farm, more if there is higher land |
| Any cheap item that stacks to 64 | 30, for the clock |

The buckets, minecarts and hoppers take 216 iron. The dispensers take 63 string.

Also 1 lightning rod (3 copper ingots), it is not in the Litematica file.
