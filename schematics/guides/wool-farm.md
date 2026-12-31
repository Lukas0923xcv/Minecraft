# Wool farm: how to build it

One row, 16 cells, one per colour, best with 3 sheep in each. The sheep eats the grass under it, an observer sees that, a dispenser shears it. A hopper minecart below collects the wool. No player has to stand there, but the area must be loaded.

Changed on 31.12.2026: 10 torches instead of 18, and up to 3 sheep per cell instead of 1. That gives 95% of an older version with 4 sheep per cell, which needed a second chest. A farm that is already built only needs the extra sheep.

Size: 39 long, 4 wide, 7 high. Three layers are in the ground, four above it. Build it on a flat grass field, so that the third layer of the schematic is the grass you already have.

## Building order

1. Dig the trench for the rails, 1 wide and 2 deep below the grass layer, and the hole for the double chest beside it. Set the 3 redstone blocks, the 2 hoppers and the chest. Leave the two blocks above each half of the chest open, so you can open it from above.
2. Lay the rails from one end to the other. The powered rails go where Litematica shows them.
3. Put the hopper minecart on the last rail at the end away from the chest. It starts by itself. Then close the trench with grass blocks. Where you use dirt, grass grows over it from the sides.
4. Set the 16 observers in the ground, each facing the grass block of its sheep. Set the dirt behind them.
5. Build the layer above: dispensers facing the sheep, dust on the dirt behind each dispenser, glass, torches, and the 3 fences at each end.
6. Build the roof. Dirt works if at least 4 of the 83 blocks are grass, spread over the length. In the test the roof was all grass after 1 hour. Until then the farm is slower.
7. Put a fence with the roof on each glass column, and the 5 upper torches on the fences where Litematica shows them. These fences matter: without them the sheep walk around the holes.
8. Put shears in every dispenser.

## Getting the sheep in

1. Dye the sheep first. A sheep keeps its colour when it is sheared.
2. Keep the other sheep in a pen, so that only one follows you.
3. Put one loose block in front of the cell, on the glass side, as a step up to the roof.
4. Stand behind the cell, on the redstone side, 1 or 2 blocks away from the dust, and hold wheat. The sheep climbs the step, walks onto the roof and drops into its hole. In the test this took about 4 seconds per sheep.
5. For 3 sheep per cell, lead 2 more of the same colour into it, one at a time. It takes about 4 seconds each, also with others inside. With 2 at once most cells end up wrong.
6. Move the step to the next cell.

Breed the sheep outside first. Two sheep of one colour have lambs of that colour. Lead in only grown sheep.

The sheep can't get out again. If one drops into the wrong cell, it still works, only the colours are mixed.

## Lightning

Put a lightning rod on the ground about 8 blocks away, under open sky. A strike kills sheep and destroys the minecart, even under the grass. The rod itself was tested for an older chicken farm and the [big bamboo farm](big-bamboo-farm.md), not here.

## Rate

| Sheep per cell | Wool per hour |
|---|---|
| 1 | 1,140 |
| 2 | 1,470 to 1,610 |
| 3 | 1,650 to 1,660 |
| 4 (older version with a second hopper and chest) | 1,750 |

Measured side by side with day and night, 20 to 40 minutes each. The grass growing back sets the speed, so more than 3 sheep bring little.

- For more of one colour, give several sheep that colour, or build a second row.
- One pair of shears lasts about 7 hours in a cell with 1 sheep and about 4 with 3. 9 pairs last nine times as long. Unbreaking makes them last longer.
- The double chest holds 3,456 wool, about 2 hours with 3 sheep per cell. When it is full the farm loses wool but doesn't break. It goes on when you empty the chest.

## Tested

Local copy of 26.3 with Fabric and Carpet. The version with 10 torches ran on 31.12.2026 beside the old one with the same rate (1,143 and 1,077 wool per hour with 1 sheep, 1,653 and 1,668 with 3). The points below are from the version with 18 torches. The 60 minute run, the full chest, the restart and the far player were tested before I added the fences, which only guide the sheep. The 40 minute run and the hand build used the final version.

- Rate and collection. After an hour 1,136 wool was in the chest and 1 stack lay on the ground.
- Full chest for 15 minutes, then emptied: it went on by itself.
- Server restart: minecart, sheep and dispensers went on.
- Player 90 blocks away: the sheep were sheared as often as with a player at 30 blocks.
- Built block by block from the Litematica file with normal block updates, all 16 sheep led in with wheat, one after the other.
- About 3 ms per tick for the whole test server.

On a real server with speed mods, 30.12.2026: 210 wool in 10 minutes, 203 in the same local test.

On a real server with speed mods, 31.12.2026, this version: 1,660 wool per hour by day and 1,560 with nights.

Not tested: building by a real player. In the test a script placed the blocks and a fake player held the wheat.

## Materials

For the whole row, 371 blocks.

| Item | Count | Note |
|---|---|---|
| Grass blocks or dirt for the roof | 83 | Dirt is fine if at least 4 are grass blocks, taken with a Silk Touch shovel |
| Dirt | 49 | You get it from digging the trench |
| Glass | 33 | |
| Rail | 24 | |
| Jungle fence | 23 | |
| Torch | 10 | |
| Observer | 16 | |
| Dispenser | 16 | |
| Shears | 16 to 144 | 1 to 9 per dispenser |
| Redstone dust | 16 | |
| Powered rail | 10 | |
| Redstone block | 3 | |
| Hopper | 2 | |
| Chest | 2 | |
| Minecart with hopper | 1 | |
| Sheep | 48 | 3 per colour. It also works with 16 or 32 |
| Dye | 30 | 2 per colour, none for white. Two sheep of a colour breed the third |
| Wheat | about 1 stack | To breed and lead the sheep |

Litematica counts 167 grass blocks. 84 of them are the ground itself, so on a grass field you don't place them.

Also 1 lightning rod (3 copper ingots), it is not in the Litematica file.
