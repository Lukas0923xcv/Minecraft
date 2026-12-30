# Simple drowned farm for tridents and nautilus shells

The river itself is the farm. Drowned spawn in deep river water, two turtle eggs in a dry shaft lure them into a bubble column beside it, and the column lifts them to a small cell 100 blocks higher. You hit their feet through a gap half a block high. No tank, no redstone, no mobs to move.

674 blocks, 569 of them cobblestone, plus torches on the land around. The [drowned farm](drowned-farm.md) has 4,104 blocks and gave about 350 drowned per hour. One player, who clicks. Building effort: 3 of 5, because about 120 of the blocks go under water.

## Rate (26.3, measured locally, sword with Looting III)

All runs in this table lasted 40 minutes, two whole days and nights.

| River | Torches on land | Drowned per hour | With the roof too |
|---|---|---|---|
| World 1, wide and deep, flat land | 33 | 614 | 801 |
| World 4, deep, flat land | 48 | 537 | 670 (on Hard) |
| World 3, deep, flat land | 111 | 399 | 540 |
| World 6, 15 deep, flat land | 8 | 309 | not measured |
| World 4, between hills | 99 | 228 | not measured |
| World 6, in the mountains | 125 | 81 | not measured |

Without torches: 282 in world 1 and 176 in world 3.

Most drowned come at night. Short runs gave 160 to 180 per hour by day and 780 to 1,300 at night with torches. The roof only helps by day (350 to 410).

For 465 drowned per hour, the average of the four flat rivers with torches:

| Item | Per hour | How it was found |
|---|---|---|
| Tridents | about 3.3 | calculated: 0.72% per kill |
| Nautilus shells | about 14 | calculated: 3% per kill |
| Copper ingots | about 77 | measured |
| Rotten flesh | about 1,180 | measured |
| XP | about 2,300 | calculated: 5 per kill |

The eleven long runs together had about 3,090 kills and gave 23 tridents (0.74%) and 104 shells (3.4%), which fits the calculation. Most tridents are damaged. Without Looting expect a quarter fewer tridents (calculated).

## Files

- [`simple-drowned-farm_14-nautilus-shells-and-3-tridents-per-hour_medium`](../simple-drowned-farm_14-nautilus-shells-and-3-tridents-per-hour_medium.litematic): the farm with scaffolding. 10 x 4 blocks, 119 high. Without water and kelp.
- [`simple-drowned-farm-deeper-section`](../parts/simple-drowned-farm-deeper-section.litematic): optional, 7 more layers for a river that is 23 or more deep. It goes directly under the farm, and the soul sand moves down with it.
- [`simple-drowned-farm-roof`](../parts/simple-drowned-farm-roof.litematic): optional, 780 slabs on the water around the farm.

## Where to build

1. Find a river at least 16 blocks deep. Swim to the bottom and press F3: your feet should be at Y 46 or 47 or lower, and the biome must say river there. Of 18 rivers in 6 worlds, about 12 had places 14 or more deep. Avoid places where the river is narrower than about 20 blocks.
2. Choose flat land around it. Hills and caves within 128 blocks of the player hold monsters that take the places of the drowned.
3. Lay the file so that its lowest layer is at Y 46. The layer with the small bridge is then at Y 63, just above the water, and your feet will be at Y 159.
4. The bottom of the lift must stand in open water, with the two open sides of the lift (away from the egg shaft) free for at least 3 blocks.

A river 8 deep also works if you leave out the lower layers and the lower egg: 380 per hour at night with torches in a 6 minute run.

## Building order

Work by day. Bring Water Breathing and armor, because drowned already spawn in the river.

1. Egg shaft: build the seven columns of cobblestone around the 1 x 1 shaft from Y 46 up to Y 63. The eighth corner stays open, it is the lift. All seven are needed: with open corners the drowned stop beside the shaft and never enter the lift. Put a cobblestone at the bottom of the lift for now.
2. Drop 16 sand into the shaft from above, that pushes the water out. Dig the sand out from the top and place ladders as you go down. Close the bottom of the shaft with cobblestone. Leave the eggs out for now.
3. Build the bridge, its torch and the scaffolding, then the tube and the room at the top. Leave out the ceiling above the lift. Open the fence gate.
4. Put one water source into the top of the lift. It must flow over two blocks towards the gate and stop there. Wait until the water has reached the river.
5. Sink down the lift to its bottom. Look straight down, hold jump and the right mouse button, and plant kelp up to the top. Every block of the lift needs kelp (116). Then sink down again, break the lowest kelp and swap the cobblestone below it for soul sand. The bubbles carry you up.
6. Close the ceiling above the lift.
7. Eggs: stand on a ladder 3 blocks above the place of the lower egg and put cobblestone and egg below you. Climb up and do the same for the upper egg. The 2 blocks above each egg must be empty, so no ladder there. Don't stand on an egg. Close the shaft on top.
8. Torches: light all land within about 90 blocks of the farm, one torch every 12 blocks. That was 8 to 111 torches at the flat rivers. This doubles the rate or more, so don't skip it.
9. If you want the roof: put slabs on the water, only where there is water, as far as the file goes.

## Using it

Climb the scaffolding, step into the room and close the entrance behind you with 2 cobblestones. Look at the gap, slightly down (about 15 degrees), and hit about every 0.65 seconds. The chests hold about 2.5 hours (calculated). Part of the items goes straight into your inventory.

At night keep clicking. After 5 minutes without a click 25 drowned stood in the cell, and more than 24 crush each other and drop no tridents.

## If something is wrong

- Few drowned by day: normal, see the rates. The roof helps.
- Few drowned at night: dark places on land or in caves, or hills around.
- Drowned swim around the shaft and don't go up: a corner of the shaft is open, an egg is missing, or the gamerule for mob griefing is off. They only go to eggs if it is on.
- No bubbles: a block of the lift has no water source, plant kelp there again. Or the soul sand is covered by sand or gravel.
- Drowned float at the top: the fence gate is closed.

## Tested and not tested

Tested on a local 26.3 server with Carpet, a fake player and skipped time, in 6 natural rivers for the long runs:
- The building order with blocks set by command and without monsters: the shaft was dry after the sand was gone, a fake player planted all 116 kelp in about 35 seconds, all 116 blocks of the lift had bubbles.
- Day, night, whole days, Normal and Hard, a restart, 5 minutes with full chests, 5 minutes without a click. It ran on each time.
- The player stayed at full health in the runs.
- The deeper section in world 3: 320 per hour by day instead of 160, and 860 at night instead of 780 (6 minutes each).

Not tested: a real player building it, building while drowned attack, placing the eggs from a ladder by hand, the farm turned by 90 or 180 degrees, a sword without Looting, and servers with speed mods.

What failed first: the lift straight beside the egg with open corners gave almost no kills, because the drowned stopped at the corners of the shaft. The player 112 or more blocks above the river lost the drowned near the bottom, because everything over 128 blocks away disappears. With only the lower egg about half of the kills or fewer were left. One test at a place just outside the river, with sand over the soul sand, gave nothing.

In the mountains or above a shallow river, the [drowned farm](drowned-farm.md) is the other choice. It hangs at Y 80 and brings its own water. The two were not compared at the same place.

## Materials

| Item | Farm | Each deeper section (7 layers) |
|---|---|---|
| Cobblestone (or any other full block) | 569 (8.9 stacks) | 51 |
| Cobblestone slabs | 2 | 0 |
| Scaffolding | 95 (1.5 stacks) | 0 |
| Kelp | 116 (1.8 stacks) | 7 |
| Turtle eggs (Silk Touch) | 2 | 1 |
| Chests | 2 | 0 |
| Hopper | 1 | 0 |
| Soul sand | 1 | 0, use the same one |
| Jungle fence gate | 1 | 0 |
| Torch on the bridge | 1 | 0 |
| Torches for the land around | 8 to 111 at flat rivers, take 2 stacks | 0 |
| Water bucket | 1 | 0 |
| Sand, you get it back | 16 | 7 |
| Ladders, you get most back | about 16 | 7 |

Optional roof: 780 cobblestone slabs (12.2 stacks, 390 cobblestone in a stonecutter).

For the work: potions of Water Breathing (at least 2), a shovel, armor and food. For using it: a sword with Looting III and Sweeping Edge III.
