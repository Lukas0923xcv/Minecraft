# Wool farm with 4 sheep per cell

A new, bigger layout is not worth building. Put more sheep into the cells of the [wool farm](wool-farm.md) instead: 4 per cell give about 1,700 wool per hour instead of 1,130, with one more hopper and one more double chest. For more than that, build a second row.

## Which version

| Version | Blocks | Wool per hour | Wool per hour and block |
|---|---|---|---|
| The [wool farm](wool-farm.md), 1 sheep per cell | 379 | 1,130 | 3.0 |
| The [wool farm](wool-farm.md), 2 sheep per cell, nothing rebuilt | 379 | 1,530 | 4.0 |
| This file, 4 sheep per cell | 380 | 1,710 | 4.5 |
| Two rows of the [wool farm](wool-farm.md) | 758 | 2,260 (calculated) | 3.0 |
| Two rows of this file | 760 | 3,420 (calculated) | 4.5 |
| Two rows of the [wool farm](wool-farm.md) sharing their glass front | 667 | 2,260 (calculated) | 3.4 |

The block counts include 83 or 84 grass blocks per row that are already there on a grass field.

## Change a finished small wool farm

1. For 2 sheep per cell, only lead in a second sheep of the same colour. Skip the other steps.
2. For 4 sheep per cell, go to the end of the rails without a chest. Set a hopper under the last rail, pointing to the side where the observers are. If the minecart stands there, let it drive away first.
3. Set a double chest at that hopper, like the one at the first end. Remove the grass block and the dirt above both halves, or the chest won't open.
4. Lead in 3 more sheep per cell.

For a new farm, use the Litematica file here and the building order in the how-to of the [wool farm](wool-farm.md). Both ends now have a hopper and a double chest.

## Getting the sheep in

Do it as in the [wool farm](wool-farm.md): one loose block as a step in front of the cell, stand behind it with wheat. Each sheep takes about 4 seconds, also when others are already in the cell, so all 64 need about 4 minutes plus your walking.

Lead one sheep at a time and keep the others fenced in out of sight. With 2 at once it took four times as long, with 4 at once nearly every cell ended up wrong: one sheep walks past the hole and stands on the roof next to you, and some fall into the wrong cell. If that happens, put the wheat away, go back to the front with that sheep and start again.

Dye the sheep and breed them outside first. Two sheep of one colour have lambs of that colour. Lead in only grown sheep, lambs weren't tested. Breeding inside a cell failed in the test: the sheep stand in the same spot and the wheat always reached the same one.

## Use

- One pair of shears lasts about 4 hours per cell, 9 last about 40 hours.
- The first chest gets about two thirds of the wool and is full after about 3 hours.
- Put one lightning rod about 8 blocks beside the farm, under open sky.

## Why not bigger

- A sheep eats about once every 50 seconds if there is grass under it. Then the grass needs about as long to grow back. More sheep in a cell shorten the first wait only.
- Grass grows back faster with more grass blocks close by. The [wool farm](wool-farm.md) has 15 in range of each cell. At most 17 fit, because a grass block dies under another solid block.
- Each cell still needs its own observer and dispenser, however big the farm is. Two rows that share their front save 12% of the blocks and are harder to load, because you lose the free side with the step.
- More than 4 sheep per cell bring little: 8 gave 978 shears per hour instead of 838.
- With one chest the row stops at about 1,660 wool per hour. The minecart passes the hoppers too fast to unload more. That is why this file has a second one.

## Tested

Local copy of 26.3 with Fabric and Carpet, flat world, day and night running, roof all grass from the start.

- 1, 2, 3, 4, 6 and 8 sheep per cell in the [wool farm](wool-farm.md), 30 minutes of game time each, after 5 minutes of warm-up: 1,130, 1,532, 1,656, 1,656, 1,656 and 1,656 wool per hour in the chest.
- This file with 4 sheep per cell, 60 minutes of game time in three parts: 1,696, 1,719 and 1,752 wool per hour. The last part was after a server restart. All 64 sheep stayed in their cells, at most 3 wool lay on the ground.
- Leading 4 sheep into each of 6 cells with a fake player: 24 of 24 worked.
- All 64 sheep led in one after the other, one at a time: 64 of 64 in the right cell, 224 seconds of leading. The farm then ran for 10 minutes with 64 sheep in place. The fake player was moved from cell to cell by teleport, and each sheep started 4 blocks in front of its cell.
- The same with 2 sheep at once: 11 of 16 cells had 4 sheep at the end, and it took four times as long. With 4 at once: 1 of 16.
- Both double chests full for 40 minutes: all sheep stayed, nothing jammed, about 37 stacks of wool lay on the ground and the rest vanished. After emptying the chests it went on by itself, at full rate.
- About 3 ms per tick for the whole test server.

Not tested: two rows side by side, servers with speed mods, and building by a real player.

## Materials

To change a finished small wool farm: 1 hopper, 2 chests, 48 more sheep (or only 16 more sheep for 2 per cell, without hopper and chests).

For a whole new row:

| Item | Count | Note |
|---|---|---|
| Grass blocks or dirt for the roof | 83 | At least 4 of them grass blocks |
| Dirt | 48 | You get it from digging |
| Glass | 33 | |
| Rail | 24 | |
| Jungle fence | 23 | |
| Torch | 18 | |
| Observer | 16 | |
| Dispenser | 16 | |
| Shears | 16 to 144 | 1 to 9 per dispenser |
| Redstone dust | 16 | |
| Powered rail | 10 | |
| Chest | 4 | |
| Hopper | 3 | |
| Redstone block | 3 | |
| Minecart with hopper | 1 | |
| Sheep | 64 | 4 per colour, breed them after dyeing |
| Dye | 30 | 2 per colour, none for white, lambs keep the colour |
| Wheat | about 1 stack | To breed and lead the sheep |
| Lightning rod | 1 | Not in the Litematica file |

Litematica counts 166 grass blocks. 83 of them are the ground itself.
