# Simple guardian farm

The easy version of the [big guardian farm](big-guardian-farm.md). Guardians spawn in the natural sea above an ocean monument. Soul sand under the water makes two rows of bubble columns that throw them out of the sea, and they land on soul campfires with hoppers below. You stand 123 blocks above the sea. No clicking, no redstone, nothing to drain, and the monument stays full of water.

Size 29 x 15 blocks, plus the scaffolding. 362 blocks and 128 for the waiting spot. Only the 52 soul sand lie deep in the water, everything else is at the surface or above it. One player. Building effort: 3 of 5, mostly because of the monument (elder guardians, being shot at).

Changed on 31.12.2026: 26 long instead of 30, with 48 fewer blocks and 4 fewer buckets. At two monuments that gave 94% and 102% of the longer one. The double chests in the files were also wrong (they pasted as single ones) and are fixed.

| Farm | Shards per hour | Blocks without scaffolding | Leaves placed under water |
|---|---|---|---|
| This one | about 3,700 | 362 | 0 |
| This one, small | about 2,800 | 290 | 0 |
| An older, small farm | 1,770 to 2,140 | about 630 | 618 |
| The [big guardian farm](big-guardian-farm.md), short | about 6,200 | about 1,010 | 941 |

Build the [big guardian farm](big-guardian-farm.md) only if you need more than about 4,000 shards per hour.

## Rate (26.3, measured locally, in the chests)

New length against the old one, at the same place, 16 minutes each:

| Where and when | 26 long | 30 long | 22 long |
|---|---|---|---|
| Monument 1, day | 3,670 | 3,890 | 3,110 |
| Monument 2, night | 6,110 | 6,000 | not measured |

The next table is from the old length of 30, except the small version.

| Where and when | Shards per hour | Crystals per hour | Raw cod per hour |
|---|---|---|---|
| Monument 1, day, 21 minutes | 3,810 | 1,530 | 1,490 |
| Monument 2, night, after a restart, 8 minutes | 5,920 | 2,400 | 2,300 |
| Monument 2, turned by 90 degrees, day, 8 minutes | 3,810 | 1,425 | 1,510 |
| Monument 3, day, 8 minutes | 3,550 | 1,500 | 1,320 |
| Monument 4, day, 8 minutes | 3,800 | 1,620 | 1,455 |
| Monument 4, turned, after full chests, day, 8 minutes | 3,810 | 1,390 | 1,470 |
| Small version, monument 1, day, 21 minutes | 2,790 | 1,120 | 1,100 |

Single runs of 3 to 4 minutes ranged from 3,060 to 5,940. The one night run gave the most, but I didn't check if the night or the place was the reason. The crystals are enough for about 280 to 300 sea lanterns per hour. There is no XP, because you don't hit the guardians.

## Files

- [`simple-guardian-farm_3700-prismarine-shards-per-hour_medium`](../simple-guardian-farm_3700-prismarine-shards-per-hour_medium.litematic): the farm with the scaffolding.
- [`simple-guardian-farm-water`](../parts/simple-guardian-farm-water.litematic): the 32 spots where you empty a water bucket.
- [`simple-guardian-farm-small`](../parts/simple-guardian-farm-small.litematic) and [`simple-guardian-farm-small-water`](../parts/simple-guardian-farm-small-water.litematic): the same, 20 long.

## Where to build

Above any ocean monument, with the long side along one edge of its square of 58 x 58 blocks. In the tests the farm began 7 blocks in from that edge and was centered along it. Stay at least 5 blocks away from the middle of the monument, its tip is in the way. Both directions work.

The heights are fixed. Check with F3:

| What | Y |
|---|---|
| Soul sand, lowest layer of the farm file | 57 |
| Hoppers and chests, top layer of the sea | 62 |
| Soul campfires, planks and the added water, layer of the water file | 63 |
| Leaves on top of the walls | 64 |
| Your feet while you wait | 185 |

Without rotation the water file goes 1 block further in x than the farm file, the same in z, and 6 higher.

## Building order

Kill the three elder guardians first. Then drink a Potion of Invisibility and wear no armor, see below.

1. Remove kelp and seagrass where the two rows of soul sand go. The water above them must be free up to the surface.
2. Pillar up with dirt from the roof of the monument, just outside one end of the farm. Start both rows of soul sand from it at Y 57. Bubble columns appear above the soul sand at once, and you can breathe in them.
3. Continue the pillar to the surface and place the 6 chests at that end, then the 6 at the other end. Sneak while you place them next to each other. Remove the dirt.
4. Place the three rows of hoppers from the chests towards the middle. Sneak and click the block you come from, so that each hopper points to its chest. Each half of a row runs to its own end.
5. Build the walls: planks at Y 63 and leaves at Y 64 along the sides, leaves only at both ends. Start with the leaves on top of the chests, the rest can be attached to them. The leaves above the chests must stay leaves, a full block there would keep them shut. Add the two short arms of 5 planks at one end.
6. Place the soul campfires on the hoppers. Stand on the hoppers, sneak and walk backwards. They stand above the sea and burn at once. For the last one of each row, climb onto the wall.
7. Build the scaffolding on the plank in the middle of one wall, with 8 glass around you at the top. Scaffolding doesn't stand on leaves.
8. Last step, the water. Empty a bucket at each spot of the water file, clicking the side of the planks from outside. That is every second block along both walls and 3 spots at each arm. The gaps close by themselves, and a sheet of water 4 wide lies on top of the sea along both sides. Don't click the leaves with the bucket, they would take the water in.

Why the extra water: guardians rarely spawn where the sky is fully bright at the sea's surface. One layer of water above the sea dims it just enough, so it does the work of a roof. Without it one lane gave 1,710 shards instead of 3,240.

## Protection while you build

Drink a Potion of Invisibility and take off all armor. Guardians then don't see you unless they shoot at you already. This was the only protection that stopped the damage:

| Builder, on Hard, elder guardians dead | Under water at the soul sand | On the hoppers | On the wall |
|---|---|---|---|
| No armor | 405 | 54 | 45 |
| Full netherite with Protection IV | 64 | 10 | 12 |
| Invisible, no armor | 0 | 0 | 0 |
| Drank the potion only while they were shooting | 18 | 9 | 0 |

The numbers are damage per minute, a player has 20 health points.

- Drink it before you come near, or swim out of sight first.
- Armor makes you easier to see even with the potion (known game rule, not tested here), so wear none.
- With redstone the potion lasts 8 minutes. Take several. Also take Water Breathing for the first rows under water.
- It worked with living elder guardians too, but their Mining Fatigue stays.
- Drink one again when you come down to empty the chests.

## Using it

Climb up and wait with your feet at Y 185. One block more or less costs little:

| Height of your feet | Shards per hour, monument 1 (4 minutes each) |
|---|---|
| 184 | 3,480 |
| 185 | 3,810 (21 minutes) |
| 186 | 3,720 |
| 187 | 2,265 |

The chests hold about 3 hours (calculated). They are at the surface at both ends, open them from the water outside. If they are full, new items are lost, and the farm goes on once you empty them. Guardians near the farm shoot at you when you come down, so come down invisible or wear armor.

## Tested and not tested

Tested on a local 26.3 server with Carpet, a fake player and skipped time, above four natural monuments in two worlds with the old length of 30: day and night, a server restart, full chests and emptying them, the farm turned by 90 degrees, 21 minutes without a break. The farm was placed by commands. The new length ran by day and night, after a restart and after full chests (3,900 in 8 minutes). The water was placed only at the bucket spots and spread by itself. All campfires still burned after every run, and the waiting player stayed at full health. About 5 to 13 ms per tick for the whole test server. A fake player also placed one of each critical part by hand: a water bucket against the planks, a soul campfire on a hopper, soul sand under water next to a bubble column, and it opened a chest below the leaves.

Building under attack: a fake player placed 8 blocks of the farm's length by hand on Hard with about 40 guardians around: 16 soul sand, 24 hoppers, 24 campfires and 8 buckets of water. Invisible it took no damage and every click worked. Without potion and armor it took 189 points of damage, died twice (it was healed between the steps), and was pushed away so that 5 clicks had to be repeated. The walls and the first part of the farm were placed by command.

Not tested: a real player building all of it, killing the elder guardians, thunderstorms, and more than 21 minutes without a break.

Tested with the mods of a real server on 30.12.2026, on a local copy at monument 1, on Easy with simulation distance 6, 20 minutes of skipped time each: 3,672 shards per hour with the mods, 3,549 without. On the server itself it can't be tested, because its flat world has no ocean monument.

## What was tried

Shards per hour at monument 1. The first five ran 21 minutes each:

| Layout | Shards per hour | Blocks |
|---|---|---|
| One row of soul sand, 20 long | 2,020 | 216 |
| One row, 30 long | 2,830 | 306 |
| Two such farms side by side | 3,980 | about 600 |
| Three side by side | 4,420 | about 900 |
| Two rows, 40 long | 4,070 | about 530 |
| Soul sand next to a wall, campfires on one side only (3 minutes) | 340 to 740 | |

- Every row of soul sand needs campfires on both sides. With a wall on one side the guardians bounce up and down and hardly ever die.
- More rows or a longer farm add little, because about 45 of the 70 possible monsters are still swimming around and take time to find a column.

## Materials

| Item | Main farm (26 long) | Small version (20 long) |
|---|---|---|
| Scaffolding | 120 | 120 |
| Hoppers | 78 | 60 |
| Soul campfires | 78 | 60 |
| Jungle leaves (cut with shears) | 79 | 67 |
| Jungle planks | 63 | 51 |
| Soul sand | 52 | 40 |
| Chests | 12 | 12 |
| Glass | 8 | 8 |
| Water buckets | 2, filled again from the sea (32 placements) | 2 (26 placements) |

78 hoppers need 390 iron. 78 soul campfires need 78 soul sand or soul soil, 234 logs and 234 sticks. Take about 10 blocks of dirt for temporary supports, you get them back.

For the work in the water: armor, food, a few potions of water breathing, and a shovel or hoe for kelp and seagrass.
