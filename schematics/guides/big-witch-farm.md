# Big witch farm for redstone

Witches spawn on three dark floors in the place of a swamp hut. Every 22 seconds water comes out of a column in the middle of each floor for 5 seconds and pushes them over the edge on all four sides. They fall into one ring trench, which takes them to a cell with 24 minecarts, where they are crushed. You stand 122 blocks above. No clicking.

It gives about 65% more than the [witch farm](witch-farm.md), its small version with two floors. Size 17 x 138 x 17 blocks, 13 of them below the ground, 11 high without the scaffolding. 1,290 blocks (the [witch farm](witch-farm.md): 954), 122 of them scaffolding. One player. Building effort: 3 of 5. Little redstone: 5 dust, 3 observers and one clock.

Changed on 31.12.2026: only 3 of the 8 wall rows are stairs now, the other 5 are planks (120 stairs instead of 320), and the four corners of the roof are gone. The rate stayed at 95% or more.

## Rate (26.3, measured locally, in the chests)

Redstone per hour, each number from one hour of skipped time with torches on the dry land. Differences of about 5% are chance.

| Place | Version | Day | Night |
|---|---|---|---|
| Hut 1, water on one side, land on the other | new | 3,970 | 4,390 |
| Hut 1 | old, 200 stairs more | 4,180 (same day), 3,930 | 4,000 |
| Hut 2, mostly water | old | 4,370 | 4,020 |
| Hut 3 (turned file), more and higher land | new | 3,650 | not measured |
| Hut 3 | old | 3,840 | 3,620 |

The [witch farm](witch-farm.md), the small version with two floors, gives 2,300 to 2,550.

Per 1,000 redstone you also get about 100 sticks and 50 each of glowstone dust, sugar, spider eyes, glass bottles and gunpowder. No XP.

## Why it is faster than the first witch farm

- Witches count as raiders, and the game ages them three times as fast as other monsters. When you are more than 32 blocks away they start to vanish after 10 seconds, other monsters only after 30. The first witch farm flushed every 23 seconds with a long way through the water, so more than half of its witches vanished. Here no witch has more than 5 blocks to the edge.
- Open fence gates at the edges hold the water but let witches through. The water spreads over the whole floor from the middle, and one spot per floor is enough.
- Magma under the trench hurts the witches a little. That resets their age, so fewer vanish on the way. It gives about 10% more.
- The roof is 2 blocks wider than the walls, and the walls have stairs at the height of the witches' feet instead of full blocks. Both give the game more places to start a spawn. The other wall rows make no difference, so they are planks. Measured with a roof 5 blocks wider: 960 instead of 710 witches per hour. 2 blocks give most of that.

The limit is now the hut itself: its area has room for three floors only. By calculation at most about 1,100 witches per hour can spawn there, and this farm delivers 600 to 730 of them.

## Where to build

Only at a swamp hut that the world made itself. An explorer map to a swamp hut from a cartographer, or `/locate structure minecraft:swamp_hut` if you allow yourself that, leads to one.

Press F3+G to see the chunk borders. The hut's area always starts in the north-west corner of a chunk (smallest x and z).

- Area 7 wide (x) and 9 long (z): use [`big-witch-farm_3600-to-4400-redstone-per-hour_medium`](../big-witch-farm_3600-to-4400-redstone-per-hour_medium.litematic). Lowest corner of the file: chunk corner x - 4, z - 4.
- Area 9 wide (x) and 7 long (z): use [`big-witch-farm-turned`](../parts/big-witch-farm-turned.litematic). Lowest corner: chunk corner x - 4, z - 6.
- Height of the lowest corner, both files: Y of the hut's floor planks minus 14.

The hut's porch and long side show which one you have. The lowest floor of the farm then lies level with the ground, 2 blocks under the hut's floor. If the farm is one block off, you lose witches. Note the chunk corner and the floor's Y before you tear down the hut.

A good hut has mostly water around it. Dry land near it is where other monsters spawn at night, and they take the places of the witches. The table with the distances is in the how-to of the [witch farm](witch-farm.md).

If you already built the [witch farm](witch-farm.md) from its new file (since 31.12.2026), it has the same trench, cell, floors and clock, one floor less and no wide roof. Take off the roof and the clock, add the third floor with its walls, then the roof and the clock again. The version of the [witch farm](witch-farm.md) before that is different, tear it down first.

## Building order

Directions are for [`big-witch-farm_3600-to-4400-redstone-per-hour_medium`](../big-witch-farm_3600-to-4400-redstone-per-hour_medium.litematic). In the turned file north becomes west, west becomes south, south becomes east and east becomes north.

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

3. Cell C in the south-east corner: 5 deep, then the hopper under it. The pit for the chests is beside it, 12 deep, with a ladder. Four double chests with a hopper between each, all hoppers between them point down, the hopper of the cell points to the top chest. Sneak and put the rail on the cell's hopper.
4. Minecarts, before the water: put a dispenser facing down in the place of the sign, with a stone button on top. Fill it with 9 minecarts, press 9 times, fill again, until 26 are in the cell. Stand in the trench west of it. That spot has cobblestone under it on purpose, magma would kill you while you press. Then remove the dispenser and set the sign. The sign keeps the water out of the cell. With 23 minecarts nothing dies.
5. Magma as the bottom of the trench, as the file shows. Sneak when you walk on it.
6. The three floors with the column in the middle. In each floor, from bottom to top: a dispenser facing east, a dispenser facing west, an observer that looks up (its red dot points down). The three parts repeat three times, and the last observer lies in the roof.
7. Fence gates around all three floors, level with your feet, over the trench. Then open every one of them. A closed gate blocks the way.
8. Walls, 8 rows high. The rows at the height of the fence gates (the 1st, 4th and 7th from below) are stairs upside down, with the full side outwards: stand inside, look at the wall and click the upper half. The other five rows and the four corners are planks. Then the roof of slabs, 2 blocks wider than the walls, without the four corners. No light may come in.
9. The clock on the roof. Check the directions of the comparators and the repeater in the file. Don't put items in yet.
10. One water bucket into each of the 6 dispensers, and one bucket of water in the north-west corner of the trench. This single source feeds the whole ring.
11. Only now put 28 items into the hopper next to the first comparator (the western one of the two). The water comes at once, and from then on it is on for about 5 seconds and off for about 17. In this order the water always has the right phase. If one dispenser does the opposite of the others, take its bucket out and put it back while the other dispensers hold theirs.
12. Scaffolding and the glass cell on top.
13. Torches on all dry land around the farm, 12 blocks apart, up to 38 blocks out, and further on higher land. Water needs none. At most 36 torches cover the 38 blocks.
14. A lightning rod on the ground about 8 blocks from the farm, under open sky.

Leave the scaffolding where the file has it. Further to the side, the cell with the minecarts would be more than 128 blocks away from you, and the witches would vanish there.

## Using it

Climb up and stand in the glass cell. You can step off the scaffolding onto the roof to reach the clock. Witches appear only while you are there. Close to the ground the farm hardly works, because cave monsters fill the limit.

The four double chests are full after about 2 and a half hours. After that new items are lost, but the farm keeps running and goes on collecting once you empty them.

## Tested and not tested

Tested on a local 26.3 server with Carpet, with a fake player and skipped time: at three natural swamp huts in normal worlds by day and by night, one hour each, and in the flat world. The new files ran at hut 1 by day and night and at hut 3 by day. In the old version also a server restart, full chests and emptying them, placing the minecarts with the dispenser, and starting the clock in the order above. The player stayed at full health. 4 to 5 ms per tick for the whole test server.

In the day runs one more trench block was magma (the one where you stand in step 4), which makes no real difference. The walls and the wider roof were compared by calculation, only a wider roof was also measured.

On a real server with speed mods, 31.12.2026, this version: 3,800 redstone per hour.

Not tested: building by a real player, digging in wet ground, more than an hour without a break and huts without torches at night.

What failed first: water from the middle without fence gates ran to the nearest edge in a thin line and left most of the floor dry (100 redstone per hour). Water from one wall with one trench gave 560, because the way was too long and the witches were pulled back when the water dried.

## Materials

| Item | Count |
|---|---|
| Jungle planks | 436 (6.8 stacks), 63 of them are the floor in the ground |
| Jungle slabs | 231 (3.6 stacks) |
| Jungle stairs | 120 (1.9 stacks) |
| Cobblestone | 187 (2.9 stacks), less where the ground is solid |
| Scaffolding | 122 |
| Jungle fence gates | 96 |
| Magma blocks | 33 (cobblestone also works, with about 10% less yield) |
| Minecarts | 26 (24 are needed, 2 spare) |
| Glass | 13 |
| Ladders | 12 |
| Chests | 8 |
| Dispensers | 6 |
| Hoppers | 6 |
| Water buckets | 7 (6 for the dispensers, 1 for the trench) |
| Redstone dust | 5 |
| Observers | 3 |
| Torches | 3, plus up to 36 for the dry land around the farm, more if there is higher land |
| Comparators | 2 |
| Sticky pistons | 2 |
| Repeater | 1 |
| Block of redstone | 1 |
| Rail | 1 |
| Jungle sign | 1 |
| Stone button | 1 (only for placing the minecarts) |
| Any cheap item that stacks to 64 | 28, for the clock |
| Lightning rod | 1 (not in the Litematica file) |

All the wood is about 1,230 planks: 436 as planks, 180 for the stairs, 116 for the slabs, 384 for the fence gates and 112 for chests and hoppers. That is roughly 310 logs.

The buckets, minecarts and hoppers take 181 iron.
