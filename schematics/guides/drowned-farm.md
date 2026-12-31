# Drowned farm for tridents and nautilus shells

A dark tank of falling water above a river. Drowned spawn in the water. Turtle eggs outside the wall lure them into a bubble column in the tank. It lifts them 130 blocks to a small cell next to you, and you hit their feet through a gap half a block high. No redstone, no animals or villagers to move.

Size 20 x 18 blocks, 134 high. 4,104 blocks, almost all cobblestone. One player, who clicks. Building effort: 3 of 5. The shapes are simple, the height and the four walls take the time.

If your river is at least 16 deep and the land is flat, build the [simple drowned farm](simple-drowned-farm.md) instead: 582 blocks and more drowned. This farm is for shallow rivers and hills.

The double chest in the files was wrong until 31.12.2026 (it pasted as two single ones) and is fixed.

## Rate (26.3, measured locally, sword with Looting III)

About 350 drowned per hour. Per hour that gives:

| Item | Per hour | How it was found |
|---|---|---|
| Tridents | about 2.5 | calculated: 0.72% per kill |
| Nautilus shells | about 10 | calculated: 3% per kill |
| Copper ingots | about 60 | calculated: 17% per kill |
| Rotten flesh | about 850 | measured |
| XP | about 1,750 | calculated: 5 per kill |

The rare drops are calculated from the kills, because an hour is too short to measure them. All real river runs together fit: 1,740 kills gave 11 tridents (0.63%) and 48 nautilus shells (2.8%). In a single hour you can easily get none or five tridents. Most tridents are damaged. Eight shells for a conduit take a bit under an hour.

| Run | Kills per hour |
|---|---|
| Lowest layer at Y 80, river 3 (hills beside it), night, 40 minutes | 352 |
| Lowest layer at Y 80, river 2, day and night, 40 minutes | 322 |
| Lowest layer at Y 62, river 1 (flat banks), day, 20 minutes | 429 |
| Lowest layer at Y 62, river 1, night, 60 minutes | 369 |
| Lowest layer at Y 62, river 2, night, 20 minutes | 330 |
| Lowest layer at Y 62, river 2, day, Hard, 30 minutes | 358 |
| Lowest layer at Y 62, river 3, day and night, 20 minutes | 285 |
| Lowest layer at Y 62, river 3, night, 40 minutes | 104 |
| Tall version, lowest layer at Y 80, river 1, day, 40 minutes | 488 |

Without Looting a trident drops in about 0.53% of the kills, so a quarter fewer.

## Files

- [`drowned-farm_10-nautilus-shells-and-2.5-tridents-per-hour_medium`](../drowned-farm_10-nautilus-shells-and-2.5-tridents-per-hour_medium.litematic): the farm with scaffolding, without water and kelp.
- [`drowned-farm-temporary-floor`](../parts/drowned-farm-temporary-floor.litematic): 256 dirt for step 2. In the farm's own coordinates it lies one layer below the top of the walls.
- [`drowned-farm-tall`](../parts/drowned-farm-tall.litematic): the same with a tank 28 blocks higher, about 40% more drowned for about 40% more blocks. The temporary floor also goes 28 blocks higher.

## Where to build

- Over a river. The 16 x 16 blocks inside the walls must all be river biome. Check the corners with F3. In the three test worlds, 8 of 9 rivers near the start had such a place. An ocean is far worse: there the game picks a drowned about 17 times less often, and then 40 instead of 15 tries are needed for one drowned (read from the game's code).
- The lowest layer of the file goes to Y 80. Your feet are then at Y 208.
- Hills near the farm: monsters on land at night fill the mob cap if they are within 128 blocks of you. With the lowest layer at Y 80, land is out of range up to Y 86 at 40 blocks distance, Y 95 at 60 and Y 108 at 80. If the hills are higher, move the whole farm up by the difference.
- Not over a cave opening or a village.

## Building order

1. Scaffolding from the river up to Y 80. Build the floor and the four walls. In the middle of one wall is the lift. The block under the lift gets cobblestone for now, the soul sand comes in step 6. Place the turtle eggs outside on their single blocks while you build this wall. Don't step on them. They don't hatch on cobblestone.
2. Place the temporary floor of 256 dirt, one layer below the top of the walls. Place water in a diagonal line, 16 times from one corner to the opposite one. The rest fills by itself. Check that all 256 are still water.
3. Dig away all the dirt, also at the edges. The top layer stays, and below it the water falls down to the floor and fills the whole tank. Swim up and out.
4. Close the top with slabs. Around the lift there are three full blocks and the wall, because slabs would leak. One more full block carries the scaffolding.
5. Build the tube of the lift and the room at the top. Leave out the ceiling above the lift for now. Open the fence gate. Put one water source in the top of the lift. It must flow over two blocks towards the gate and stop there.
6. Drink Water Breathing and wear armor, drowned already spawn in the tank. Sink down the lift to its floor. Look straight down, hold jump and the right mouse button, and plant kelp up to the top. Every block of the lift needs kelp. Then sink down again, break the lowest kelp and swap the cobblestone below it for soul sand. The bubbles carry you up.
7. Close the ceiling above the lift.

Why kelp: only full water sources make bubbles, and kelp turns falling water into sources.

## Using it

Climb the scaffolding, step into the room and close the entrance behind you with 2 cobblestones. Look at the gap, slightly down (about 15 degrees), and hit about every 0.65 seconds. The chests in front of you hold about 3.5 hours (calculated). Part of the items goes straight into your inventory.

You don't have to click all the time, but hit for 15 seconds at least every 3 minutes (calculated from the rate). The cell holds 24 drowned, more crush each other and drop no tridents. After 10 minutes without a click only about half were left to hit.

## If something is wrong

- Few drowned at night, normal by day: hills in range, see above.
- Drowned stay at the bottom: an egg is missing, or the gamerule for mob griefing is off. They only go to eggs if it is on.
- Drowned don't go up: a block of the lift has no water source. Plant kelp there again.
- Drowned float at the top: the fence gate is closed.

## Tested and not tested

Tested on a local 26.3 server with Carpet, a fake player and skipped time, over three natural rivers in three worlds:
- The building order with blocks set by command: 16 waters filled the layer, the tank was completely full after digging out the dirt, all 131 blocks of the lift had bubbles.
- A fake player swam up the lift and planted all 131 kelp by hand in about 35 seconds.
- Day, night, Normal and Hard, a restart, 5 minutes with full chests, 10 minutes without a click. It ran on each time.
- The player stayed at full health in all runs. 2 to 4 ms per tick for the test server.

Not tested: a real player building it, building while drowned are in the tank, the farm turned by 90 or 180 degrees (nothing in it depends on the direction), more than an hour without a break, a sword without Looting, and servers with speed mods.

Tried on 31.12.2026 to save the walls: a free curtain of falling water with 803 blocks (1,054 with a roof), above a river 8 deep, 20 minutes with day and night. It gave 195 drowned per hour (231 with the roof), this farm gave 294 at the same place. By day almost nothing spawns without walls, because the light comes in from the sides. So the walls stay.

What failed first: a villager as bait hardly moved the drowned. One egg at the bottom lost about half of them, because they vanish after 30 to 60 seconds without a player near. Eggs every 7 blocks fixed that. With the lowest layer at river level one place gave only 104 per hour at night.

Why no other way: zombies that turn into drowned never carry a trident or a shell. They only get those when they spawn as drowned (read from the code). Tridents need a hit by a player, shells don't.

## Materials

| Item | Normal farm | Tall version |
|---|---|---|
| Cobblestone (or any other full block that lets no light through) | 3,646 (57 stacks) | 5,330 (83.3 stacks) |
| Cobblestone slabs | 320 (5 stacks) | 320 (5 stacks) |
| Scaffolding in the file | 127 | 127 |
| Scaffolding from the river or bank up to the farm | about 20 | about 20 |
| Kelp | 131 | 131 |
| Turtle eggs (Silk Touch) | 6 | 10 |
| Water buckets | 2, filled again at the new water | 2 |
| Chests | 2 | 2 |
| Hopper | 1 | 1 |
| Soul sand | 1 | 1 |
| Jungle fence gate | 1 | 1 |
| Dirt for the temporary floor, you get it back | 256 (4 stacks) | 256 (4 stacks) |

For the work: potions of Water Breathing (at least 2), a good shovel, armor and food. For using it: a sword with Looting III and Sweeping Edge III.
