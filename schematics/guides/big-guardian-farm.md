# Big guardian farm

Two thin stream layers lie on top of each other under the sea surface, above an ocean monument. Guardians spawn in them, drift into an open slot in the middle and fall on a row of soul campfires. You stand 122 blocks above the sea. No clicking, no redstone, and the monument stays full of water.

Size 32 x 15 blocks, 11 high, plus the scaffolding. 1,598 blocks, 1,381 of them jungle leaves. One player. Building effort: 4 of 5. The shapes are simple (every slice along the slot is the same), but it is a lot of leaves under water.

Changed on 31.12.2026: the walls along both long sides are gone and the floors and the roof are one row shorter on each side. The sea itself is the source of the streams there. That saves 316 leaves (216 in the short version). The double chests in the files were also wrong (they pasted as single ones) and are fixed.

## Rate (26.3, measured locally, in the chests)

Old and new at the same place, 10 to 12 minutes each:

| Where and when | New | Old |
|---|---|---|
| Big, monument 1, day | 8,440 and 8,615 | 8,550 |
| Big, monument 2, night, after a restart and full chests | 7,865 | 8,570 |
| Short, monument 1, day | 5,945 and 6,550 | 6,445 |

The next table is from the old version.

| Farm | Shards per hour | Crystals per hour | Raw cod per hour |
|---|---|---|---|
| Big, monument 1, one side, day | 8,700 | 3,645 | 3,410 |
| Big, monument 1, other side, night | 9,180 | 3,825 | 3,640 |
| Big, monument 2, night, after a restart | 8,385 | 3,615 | 3,340 |
| Big, monument 3, turned by 90 degrees, day | 8,950 | 3,550 | 3,400 |
| Big, monument 3, not turned, 30 minutes, day | 8,910 | 3,620 | 3,500 |
| Big, monument 4, after full chests, day | 9,400 | 3,490 | 3,600 |
| Short, monument 1, night | 6,840 | 2,790 | 2,660 |
| For comparison: the [simple guardian farm](simple-guardian-farm.md), monument 1, older length | 3,810 | 1,530 | 1,490 |

Runs of 8 minutes, except the one of 30. The crystals are enough for about 700 sea lanterns per hour with the big farm and 550 with the short one. Shards are left over for prismarine blocks.

There is no XP, because you don't hit the guardians.

The short version needs 941 leaves. If you want less work, build that one, or the [simple guardian farm](simple-guardian-farm.md), which needs no leaves under water.

## Files

- [`big-guardian-farm_7900-to-8600-prismarine-shards-per-hour_hard`](../big-guardian-farm_7900-to-8600-prismarine-shards-per-hour_hard.litematic): the farm, 30 long, with the scaffolding.
- [`big-guardian-farm-filler`](../parts/big-guardian-farm-filler.litematic): the slime blocks that push the sea water out while you build.
- [`big-guardian-farm-short`](../parts/big-guardian-farm-short.litematic) and [`big-guardian-farm-short-filler`](../parts/big-guardian-farm-short-filler.litematic): the same, 20 long.

## Where to build

Above any ocean monument. The heights are fixed. Check with F3:

| What | Y |
|---|---|
| Lowest corner of the farm file (lowest chest) | 52 |
| Lowest corner of the filler file | 57 |
| Hoppers under the campfires | 56 |
| Soul campfires | 57 |
| Lower and upper stream layer | 59 and 61 |
| Roof, same height as the top layer of the sea | 62 |
| Your feet while you wait | 184 |

- The whole farm must lie above the monument's square of 58 x 58 blocks.
- Stay 5 blocks away from the middle of the monument, its tip is in the way. A place along one edge of the square is best. Both directions work.
- The filler file goes 1 block further in along the slot than the farm file (without rotation), the same across it, and 5 higher. It must fill exactly the inside.

## Building order

Kill the three elder guardians first. Guardians shoot at you while you work. A Potion of Invisibility without any armor stops that (the numbers are in the guide of the [simple guardian farm](simple-guardian-farm.md)). Remove kelp and seagrass where the farm goes.

1. Place the row of hoppers at Y 56 with the chests and hoppers at both ends. Each half of the row points to its own end.
2. Place the leaves around the campfire row (Y 57), the floor (Y 58) and the end walls of the lower layer (Y 59, only at the two short ends). The 6 planks at one end of the slot go in place of leaves, because the ladder needs them. Leaves placed in water fill themselves with water, and that is needed. Leave the campfire row empty.
3. Fill the lower layer with slime as in the filler file, including the slot below it down to the hoppers. The long sides stay open: the sea beside the slime is the source of the stream.
4. Break the slime from the top down. Water falls in from above, that is fine.
5. Do the same for the upper layer: floor (Y 60), end walls (Y 61), slime, break the slime.
6. Place the roof (Y 62). The slot stays open along its whole length. Fill the slot at Y 62 with slime and break it. Now the slot is dry, and the water in both layers runs to it by itself.
7. Drop into the slot from above. At the end with the planks, stand one step back and place the first ladder at Y 58. Don't place ladders before the slot is dry, a ladder placed in water holds a water source.
8. Walk to the other end and place soul campfires on the hoppers (sneak), walking backwards to the ladder. Every campfire must burn.
9. Jump on the ladder, sneak to hold on, look straight down and place the last campfire below you. Then climb and place the other 4 ladders as you go up.
10. Put the plank for the scaffolding in the roof next to the middle of the slot, because scaffolding doesn't stand on leaves. Build it up and put 8 glass around you at the top.

Later you get in and out of the slot over the ladder. The campfires hurt.

## Using it

Climb up and wait with your feet at Y 184. One block higher and most of the farm stops:

| Height of your feet | Shards per hour, big farm at monument 1 (3 minutes each) |
|---|---|
| 185 | 3,400 |
| 184 | 9,000 |
| 183 | 7,800 |
| 182 | 5,660 |

From too low, guardians in the monument take the places. From too high, the campfires are more than 128 blocks away and guardians vanish before they die.

The chests at each end hold about 1.3 hours of the big farm (calculated), or 1.7 hours of the short one. Empty them by diving at both ends. After that new items are lost, and the farm goes on once you empty them. For more room, add double chests and hoppers further down where the monument leaves space.

## Tested and not tested

The new version was tested at two monuments, by day and by night, with a restart and full chests, built in this order by command. The rest was tested with the old one.

Tested on a local 26.3 server with Carpet, a fake player and skipped time, above four natural monuments in two worlds: the building steps in this order (blocks set by command), day and night, a server restart, full chests and emptying them, the farm turned by 90 degrees, 30 minutes without a break. A fake player also did steps 7 to 9 by hand: ladders, the last campfires and climbing out unhurt. The waiting player stayed at full health. About 5 ms per tick for the whole test server.

The runs at monuments 2, 3 and 4 and the short version's rate were measured before the ladder and its planks were added. The two runs of the big farm at monument 1 have them.

On a real server with speed mods, 31.12.2026, this version: 8,210 shards per hour.

Not tested: a real player building all of it, building while guardians attack and more than 30 minutes without a break.

## What was tried

- Campfires directly next to the lower stream: only 4,480 shards. The guardians on the fires blocked the stream. One block deeper doubled it.
- Three layers instead of two: 9,260 shards for 580 more leaves. Not worth it. The likely reason is the limit of 70 monsters, two layers already come close to it.
- A bucket of water to swim out of the slot: the current pushed the player onto the campfires. That is why there is a ladder.

## Materials

| Item | Big farm (30 long) | Short version (20 long) |
|---|---|---|
| Jungle leaves (cut with shears) | 1,381 (21.6 stacks) | 941 (14.7 stacks) |
| Scaffolding | 121 | 121 |
| Hoppers | 34 | 24 |
| Soul campfires | 30 | 20 |
| Chests | 12 | 12 |
| Glass | 8 | 8 |
| Jungle planks | 7 | 7 |
| Ladders | 5 | 5 |
| Slime blocks, only while building, you get them back | 510 (8 stacks), used twice | 340 (5.3 stacks), used twice |

No water buckets, no sponges, no redstone. Any full block works in place of the slime blocks, but slime breaks with one hit, also under water.

For the work under water: potions of water breathing or a conduit, armor, food and a shovel or pickaxe for kelp and seagrass.
