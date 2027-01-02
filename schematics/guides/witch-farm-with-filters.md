# Witch farm with 5 item filters

The [big witch farm](big-witch-farm.md) and its small version, the [witch farm](witch-farm.md), with a new storage: five item filters, one double chest each, and a lava burner. You choose which items are kept. Everything else burns. With all five filters set to redstone, redstone fills one chest after the other, and it burns only when all five are full.

Witches spawn on dark floors in the place of a swamp hut, water pushes them off every 22 seconds, and 24 minecarts crush them. You stand 122 blocks above. No clicking. One player. Building effort: 3 to 4 of 5.

| | Big | Small |
|---|---|---|
| Floors | 3 | 2 |
| Blocks (122 are scaffolding) | 1,374 | 1,054 |
| Redstone per hour, in the chests | 3,700 to 4,100 | 2,700 to 3,100 |
| Files | [`big-witch-farm-with-filters_3700-to-4100-redstone-per-hour_medium`](../big-witch-farm-with-filters_3700-to-4100-redstone-per-hour_medium.litematic) | [`witch-farm-with-filters_2700-to-3100-redstone-per-hour_medium`](../witch-farm-with-filters_2700-to-3100-redstone-per-hour_medium.litematic) |
| All five chests full of redstone after | about 4 h 20 min | about 6 h |

Build the big one if you want redstone. Everything in the ground is the same in both.

## Where to build

At a swamp hut that the world made itself. Press F3+G to see the chunk borders. The hut's area starts in the north-west corner of a chunk (smallest x and z).

| Hut area | File | Lowest corner of the file |
|---|---|---|
| 7 wide in x, 9 long in z | [`big-witch-farm-with-filters_3700-to-4100-redstone-per-hour_medium`](../big-witch-farm-with-filters_3700-to-4100-redstone-per-hour_medium.litematic) | chunk corner x - 4, z - 4 |
| 7 wide in x, 9 long in z | [`witch-farm-with-filters_2700-to-3100-redstone-per-hour_medium`](../witch-farm-with-filters_2700-to-3100-redstone-per-hour_medium.litematic) | chunk corner x - 4, z - 2 |
| 9 wide in x, 7 long in z | [`witch-farm-filters-turned`](../parts/witch-farm-filters-turned.litematic) | chunk corner x - 4, z - 8 |
| 9 wide in x, 7 long in z | [`small-witch-farm-filters-turned`](../parts/small-witch-farm-filters-turned.litematic) | chunk corner x - 2, z - 8 |

Height of the lowest corner, all files: Y of the hut's floor planks minus 11. Note the chunk corner and this Y before you tear the hut down. One block off costs witches.

A hut with mostly water around it needs the fewest torches.

## Building order

Directions are for the files that are not turned. In the turned files north becomes west, west becomes south, south becomes east and east becomes north. Depth 1 is the first block below the ground.

1. Kill the witch and tear the hut down. Put torches inside while you build, take them out at the end.
2. Dig the ring trench and the cell C, 1 wide, around the 7 x 9 floor. Depth seen from above, north is up:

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

Cell C is 5 deep, with a hopper under it that faces east. Put the rail on that hopper (sneak). The steps of the trench must be exactly where the file has them. The bottom is magma except where the file shows cobblestone.

3. Build the filter room (next section).
4. Minecarts, before the water: put a dispenser facing down in the place of the sign, a stone button on top. Load 9 minecarts, press 9 times, load again, until 26 are in the cell. Stand in the trench west of it, on the cobblestone. Then replace the dispenser with the sign. With 23 minecarts nothing dies.
5. The floors with the column in the middle. In each floor, from bottom to top: dispenser facing east, dispenser facing west, observer looking up (red dot down).
6. Fence gates around the floors, and open every one.
7. Walls: the rows at the height of the fence gates are stairs upside down with the full side outwards, the other rows are planks. Then the slab roof. No light may come in.
8. The clock on the roof, without items.
9. One water bucket into each dispenser, and one in the north-west corner of the trench.
10. Now 28 items into the hopper next to the western comparator of the clock. The water comes at once: about 5 seconds on, 17 off.
11. Scaffolding and the glass cell on top. Don't move the scaffolding to the side, the cell would be too far away from you.
12. Torches on dry land, 12 blocks apart, up to 38 blocks out, further on higher land. A lightning rod 8 blocks from the farm.

## The filter room

It lies in the ground, east and south of cell C. Five filters stand side by side from west to east, each 1 block wide, starting right beside the cell. Side view of one filter, north is left. The numbers are the depth:

```
depth   z7    z8     z9        z10         z11         z12        z13
  6     -     -      hopper>E  -           -           -          -
  7     -     -      hopper>S  comparator  dust        dust       -
  8     -     -      hopper v  stone       stone       stone      dust
  9     you   chest  chest     r. torch    stone       repeater   stone
 10     -     -      -         -           -           stone      -
```

z9 is the line of cell C. "stone" is cobblestone, "-" above depth 10 is air.

1. Dig the ladder shaft, 1 x 1 and 9 deep: 6 blocks east and 2 north of cell C. From its bottom dig the room, 7 x 7, from the block east of the cell eastwards and from the line of the shaft southwards. It is 3 high (depth 7 to 9). South of the hoppers make it 4 high (depth 6 to 9), and 6 high (depth 4 to 9) in the two eastern columns, for the burner.
2. Close every wet or open spot in the walls and the ceiling with cobblestone right away, also in the shaft. In one test swamp water ran in and washed the redstone away. At the three test huts 0, 9 and 36 blocks were needed.
3. Build the filters from west to east, and each one from south to north. When you can't see the top of a block, put a block under your feet.
4. Chests: stand east of the spot, look west, place the northern half, then sneak and click its side with the second one. Placed from the front, neighbouring chests join the wrong way.
5. Hoppers: the top one faces east into the next one, the one below faces south to the comparator, the lowest one faces down into the chest.
6. Comparators and the redstone torches: the comparator's two torches point to the filter hopper (north). The repeater points north too. The redstone torch hangs on the cobblestone south of it.
7. The burner is behind the fifth filter: a dropper facing down over one lava block, a comparator in subtract mode (click it once, its front torch lights up), a repeater and 5 dust. Keep the cobblestone above the second dust of filter 5, it separates the two circuits. Close the lava on all sides before you pour it. Pour it before the dropper goes on top.
8. Last of all, fill the filters. Do this before any witch dies.

### Setting a filter

Open the middle hopper (depth 7) from the front, above the chest.

- First slot: 41 or more of the item that you want to keep. If you put in 64, the surplus moves into the chest by itself.
- The other four slots: 1 dirt each. Any item works that the farm never drops.

To change a filter, take out the old item and put in the new one. Never leave a filter hopper empty, it would collect everything.

The farm drops redstone, sticks, glowstone dust, sugar, spider eyes, glass bottles and gunpowder. All of them can be filtered. Items that don't stack to 64 can't, they burn.

More storage: put a hopper facing down under the southern half of a chest and another double chest under that, in the same direction. This doubles the time until it is full. It needs 2 more blocks of depth.

## Rate (26.3, measured locally, one hour of skipped time each, all filters set to redstone)

| Farm | Place | Time | Redstone per hour |
|---|---|---|---|
| Big | Hut 1, water on one side | day | 3,910 |
| Big, turned | Hut 3, more and higher land | night | 3,727 |
| Small | Hut 1 | day | 3,066 |
| Small, turned | Hut 3 | day | 2,674 |

With plain chests the big farm gave 3,650 to 4,390 at the same huts, the small one 2,340 to 2,555. So the filters cost no redstone.

## Tested and not tested

Tested on a local 26.3 server with Carpet and a fake player.

- The whole farm from the finished files, as in the table above. When the first chest was full, redstone went on into the second one.
- Five different filters (redstone, glowstone dust, gunpowder, sticks, sugar) at all three huts, a few minutes each: every item in its own chest, nothing mixed.
- The filters alone at 9,000 items per hour, the most that a hopper can carry and about one and a half times what the farm drops: no wrong item in a chest, all redstone kept while there was room. With all chests full everything burned and nothing jammed. After emptying one chest it filled again. It ran on after a server restart. A second row of chests worked.

Not tested: building by hand, the room at a hut with water on all sides, 4 hours without a break, and servers with speed mods.

## Materials

| Item | Big (3 floors) | Small (2 floors) | |
|---|---|---|---|
| Jungle planks | 436 | 282 |  |
| Jungle slab | 226 | 135 |  |
| Cobblestone | 225 | 225 | less where the ground is solid, plus up to about 40 to close wet walls |
| Scaffolding | 122 | 122 |  |
| Jungle stairs | 120 | 80 |  |
| Jungle fence gate | 96 | 64 |  |
| Magma block | 33 | 33 | cobblestone also works, about 10% less yield |
| Minecart | 26 | 26 | 24 are needed, 2 spare, not in the file |
| Redstone dust | 25 | 25 | without the filter items below |
| Hopper | 18 | 18 |  |
| Glass | 13 | 13 |  |
| Chest | 10 | 10 |  |
| Ladder | 9 | 9 |  |
| Comparator | 8 | 8 |  |
| Repeater | 7 | 7 |  |
| Water bucket | 7 | 5 | one per dispenser, one for the trench |
| Dispenser | 6 | 4 |  |
| Redstone torch | 5 | 5 |  |
| Torch | 4 | 4 | plus up to 36 for dry land around the farm |
| Observer | 3 | 2 |  |
| Sticky piston | 2 | 2 |  |
| Jungle sign | 1 | 1 |  |
| Rail | 1 | 1 |  |
| Redstone block | 1 | 1 |  |
| Dropper | 1 | 1 |  |
| Lava bucket | 1 | 1 |  |
| Lightning rod | 1 | 1 | not in the file |
| Stone button | 1 | 1 | only for placing the minecarts |
| Any cheap item that stacks to 64 | 28 | 28 | for the clock on the roof |
| Redstone for the filters | 205 | 205 | 41 per filter, or 41 of whatever you want to keep |
| Dirt | 20 | 20 | 4 per filter, as filler |

The filters with their chests and the burner alone ([`item-filters-only`](../parts/item-filters-only.litematic)):

41 cobblestone, 20 redstone, 16 hopper, 10 chest, 6 comparator, 6 repeater, 5 redstone torch, 1 dropper, 1 lava bucket.
