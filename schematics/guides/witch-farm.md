# Witch farm for redstone

The smaller version of the [big witch farm](big-witch-farm.md), with the same parts. Witches spawn on two dark floors in the place of a swamp hut. Every 22 seconds water comes out of a column in the middle of each floor for 5 seconds and pushes them over the edge on all four sides. They fall into one ring trench, which takes them to a cell with 24 minecarts, where they are crushed. You stand 122 blocks above. No clicking.

Size 17 x 134 x 13 blocks, 9 of them below the ground. 954 blocks, 122 of them scaffolding. One player. Building effort: 3 of 5.

New design since 31.12.2026. The first one had three floors, 947 blocks, 21 dispensers with buckets and 35 redstone dust. This one has 4 dispensers, 5 dust and 222 fewer planks, and gives as much or more.

The [big witch farm](big-witch-farm.md) has a third floor and a wider roof: 336 blocks more, about 65% more redstone. If you have the blocks, build that one. You can also start with this one and add the third floor later.

## Rate (26.3, measured locally, in the chests)

Redstone per hour, each number from one hour of skipped time or more, with torches on the dry land. Differences of about 5% are chance.

| Place | New, day | New, night | First design, day | First design, night |
|---|---|---|---|---|
| Hut 1, water on one side, land on the other | 2,410 | 2,340 | 2,200 | 2,470 |
| Hut 3 (turned file), more and higher land | 2,410 | 2,555 | 1,680 | 1,770 |

Per 1,000 redstone you also get about 110 sticks and 40 to 50 each of glowstone dust, sugar, spider eyes, glass bottles and gunpowder. No XP.

## Where to build

Only at a swamp hut that the world made itself. An explorer map to a swamp hut from a cartographer, or `/locate structure minecraft:swamp_hut` if you allow yourself that, leads to one.

Press F3+G to see the chunk borders. The hut's area always starts in the north-west corner of a chunk (smallest x and z).

- Area 7 wide (x) and 9 long (z): use [`witch-farm_2300-to-2550-redstone-per-hour_medium`](../witch-farm_2300-to-2550-redstone-per-hour_medium.litematic). Lowest corner of the file: chunk corner x - 4, z - 2.
- Area 9 wide (x) and 7 long (z): use [`witch-farm-turned`](../parts/witch-farm-turned.litematic). Lowest corner: chunk corner x - 2, z - 6.
- Height of the lowest corner, both files: Y of the hut's floor planks minus 10.

The hut's porch and long side show which one you have. The lowest floor of the farm lies level with the ground, 2 blocks under the hut's floor. If the farm is one block off, you lose witches. Note the chunk corner and the floor's Y before you tear down the hut.

A good hut has mostly water around it. Look at the circle of 50 blocks around the hut: dry land is where other monsters spawn at night, and they take the places of the witches. Land higher than the hut counts more, because you stand far above and it is closer to you:

| Land above the hut's ground | Counts up to this far from your tower |
|---|---|
| 0 blocks | 35 blocks |
| 5 blocks | 49 blocks |
| 10 blocks | 59 blocks |
| 20 blocks | 76 blocks |

A hut with much land works too, it only needs more torches. By day the land makes little difference.


## Building order

Directions are for [`witch-farm_2300-to-2550-redstone-per-hour_medium`](../witch-farm_2300-to-2550-redstone-per-hour_medium.litematic). In the turned file north becomes west, west becomes south, south becomes east and east becomes north.

1. Kill the witch in the hut and tear the hut down completely. Put torches inside while you build and take them out at the end.
2. Dig the ring trench, 1 wide, around the 7 x 9 floor. Depth below the ground, seen from above, north is up:

```
 2  2  2  2  2  2  2  3  3
 2                       3
 2                       3
 2                       3
 2                       3
 2                       3
 2                       4
 3                       4
 3                       4
 3                       4
 3  3  3  3  4  4  4  C
```

The water flows from the north-west corner both ways and drops one block at each step. The steps must be exactly where the file has them, because water reaches only 7 blocks. The bottom is magma (step 5). Line the sides with cobblestone where the ground is missing or wet, the file shows it everywhere.

3. Cell C in the south-east corner: 5 deep, then the hopper under it. The pit for the chests is beside it, 8 deep, with a ladder. Two double chests with a hopper between them that points down, the hopper of the cell points to the top chest. Sneak and put the rail on the cell's hopper.
4. Minecarts, before the water: put a dispenser facing down in the place of the sign, with a stone button on top. Fill it with 9 minecarts, press 9 times, fill again, until 26 are in the cell. Stand in the trench west of it. That spot has cobblestone under it on purpose, magma would kill you while you press. Then remove the dispenser and set the sign. The sign keeps the water out of the cell. With 23 minecarts nothing dies.
5. Magma as the bottom of the trench, as the file shows. Sneak when you walk on it.
6. The two floors with the column in the middle. In each floor, from bottom to top: a dispenser facing east, a dispenser facing west, an observer that looks up (its red dot points down). The three parts repeat twice, and the last observer lies in the roof.
7. Fence gates around both floors, level with your feet, over the trench. Then open every one of them. A closed gate blocks the way.
8. Walls, 5 rows high. The rows at the height of the fence gates (the 1st and 4th from below) are stairs upside down, with the full side outwards: stand inside, look at the wall and click the upper half. The other three rows and the four corners are planks. Then the roof of slabs, as wide as the walls. No light may come in.
9. The clock on the roof. Check the directions of the comparators and the repeater in the file. Don't put items in yet.
10. One water bucket into each of the 4 dispensers, and one bucket of water in the north-west corner of the trench. This single source feeds the whole ring.
11. Only now put 28 items into the hopper next to the first comparator (the western one of the two). The water comes at once, and from then on it is on for about 5 seconds and off for about 17. In this order the water always has the right phase. If one dispenser does the opposite of the others, take its bucket out and put it back while the other dispensers hold theirs.
12. Scaffolding and the glass cell on top.
13. Torches on all dry land around the farm, 12 blocks apart, up to 38 blocks out, and further on higher land. Water needs none. At most 36 torches cover the 38 blocks.
14. A lightning rod on the ground about 8 blocks from the farm, under open sky.

Leave the scaffolding where the file has it. Further to the side, the cell with the minecarts would be more than 128 blocks away from you, and the witches would vanish there.

## Using it

Climb up and stand in the glass cell. Witches appear only while you are there. Close to the ground the farm hardly works, because cave monsters fill the limit.

The two double chests are full after about 2 hours. After that new items are lost, but the farm keeps running and goes on collecting once you empty them.

## Tested and not tested

Tested on a local 26.3 server with Carpet, a fake player and skipped time: at two natural swamp huts by day and by night, one hour each, the night runs with the finished files. In the flat world also a server restart, full chests and emptying them, and placing the 26 minecarts with the dispenser. The player stayed at full health. About 3.5 ms per tick for the whole test server.

On a real server with speed mods, 31.12.2026, this version: 2,310 redstone per hour.

Not tested: building by a real player, digging in wet ground, more than an hour without a break and huts without torches at night.

## Materials

| Item | Count |
|---|---|
| Jungle planks | 282 (4.4 stacks), 63 of them are the floor in the ground |
| Cobblestone | 183 (2.9 stacks), less where the ground is solid |
| Jungle slabs | 138 (2.2 stacks) |
| Scaffolding | 122 |
| Jungle stairs | 80 (1.3 stacks) |
| Jungle fence gates | 64 (they stack to 64) |
| Magma blocks | 33 (cobblestone also works, with about 10% less yield) |
| Minecarts | 26 (24 are needed, 2 spare) |
| Glass | 13 |
| Ladders | 8 |
| Dispensers | 4 |
| Hoppers | 4 |
| Chests | 4 |
| Water buckets | 5 (4 for the dispensers, 1 for the trench) |
| Redstone dust | 5 |
| Torches | 3, plus up to 36 for the dry land around the farm, more if there is higher land |
| Observers | 2 |
| Comparators | 2 |
| Sticky pistons | 2 |
| Repeater | 1 |
| Block of redstone | 1 |
| Rail | 1 |
| Jungle sign | 1 |
| Stone button | 1 (only for placing the minecarts) |
| Any cheap item that stacks to 64 | 28, for the clock |
| Lightning rod | 1 (not in the Litematica file) |

The buckets, minecarts and hoppers take 165 iron.
