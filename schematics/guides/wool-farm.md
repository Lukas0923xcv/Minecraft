# Wool farm: how to build it

One row, 16 sheep, one per colour. The sheep eats the grass under it, an observer sees that, a dispenser shears it. A hopper minecart below collects the wool. No player has to stand there, but the area must be loaded.

Size: 39 long, 4 wide, 7 high. Three layers are in the ground, four above it. Build it on a flat grass field, so that the third layer of the schematic is the grass you already have.

## Building order

1. Dig the trench for the rails, 1 wide and 2 deep below the grass layer, and the hole for the double chest beside it. Set the 3 redstone blocks, the 2 hoppers and the chest. Leave the two blocks above each half of the chest open, so you can open it from above.
2. Lay the rails from one end to the other. The powered rails go where Litematica shows them.
3. Put the hopper minecart on the last rail at the end away from the chest. It starts by itself. Then close the trench with grass blocks. Where you use dirt, grass grows over it from the sides.
4. Set the 16 observers in the ground, each facing the grass block of its sheep. Set the dirt behind them.
5. Build the layer above: dispensers facing the sheep, dust on the dirt behind each dispenser, glass, torches, and the 3 fences at each end.
6. Build the roof. Dirt works if at least 4 of the 83 blocks are grass, spread over the length. In the test the roof was all grass after 1 hour. Until then the farm is slower.
7. Put a fence with the roof on each glass column, and torches on every second fence. These fences matter: without them the sheep walk around the holes.
8. Put shears in every dispenser.

## Getting the sheep in

1. Dye the sheep first. A sheep keeps its colour when it is sheared.
2. Keep the other sheep in a pen, so that only one follows you.
3. Put one loose block in front of the cell, on the glass side, as a step up to the roof.
4. Stand behind the cell, on the redstone side, 1 or 2 blocks away from the dust, and hold wheat. The sheep climbs the step, walks onto the roof and drops into its hole. In the test this took about 4 seconds per sheep.
5. Move the step to the next cell.

The sheep can't get out again. If one drops into the wrong cell, it still works, only the colours are mixed.

## Lightning

Put a lightning rod on the ground about 8 blocks away, under open sky. A strike kills sheep and destroys the minecart, even under the grass. The rod itself was tested for the [chicken farm](chicken-farm.md) and the [big bamboo farm](big-bamboo-farm.md), not here.

## Rate

About 1,100 wool per hour for the row, about 70 per colour. Measured over 100 minutes of game time in two runs with day and night: 1,136 in 60 minutes and 708 in 40 minutes. The grass growing back sets the speed.

- For more of one colour, give several sheep that colour, or build a second row.
- One pair of shears lasts about 7 hours in a cell, 9 last about 60 hours. Unbreaking makes them last longer.
- The double chest holds 3,456 wool, about 3 hours. When it is full the farm loses wool but doesn't break. It goes on when you empty the chest.

## Tested

Local copy of 26.3 with Fabric and Carpet. The 60 minute run, the full chest, the restart and the far player were tested before I added the fences, which only guide the sheep. The 40 minute run and the hand build used the final version.

- Rate and collection. After an hour 1,136 wool was in the chest and 1 stack lay on the ground.
- Full chest for 15 minutes, then emptied: it went on by itself.
- Server restart: minecart, sheep and dispensers went on.
- Player 90 blocks away: the sheep were sheared as often as with a player at 30 blocks.
- Built block by block from the Litematica file with normal block updates, all 16 sheep led in with wheat, one after the other.
- About 3 ms per tick for the whole test server.

Not tested: servers with speed mods, and building by a real player. In the test a script placed the blocks and a fake player held the wheat.

## Materials

For the whole row with 16 sheep.

| Item | Count | Note |
|---|---|---|
| Grass blocks or dirt for the roof | 83 | Dirt is fine if at least 4 are grass blocks, taken with a Silk Touch shovel |
| Dirt | 49 | You get it from digging the trench |
| Glass | 33 | |
| Rail | 24 | |
| Jungle fence | 23 | |
| Torch | 18 | |
| Observer | 16 | |
| Dispenser | 16 | |
| Shears | 16 to 144 | 1 to 9 per dispenser |
| Redstone dust | 16 | |
| Powered rail | 10 | |
| Redstone block | 3 | |
| Hopper | 2 | |
| Chest | 2 | |
| Minecart with hopper | 1 | |
| Sheep | 16 | One per colour |
| Dye | 15 | One per colour, none for white |
| Wheat | a few | To lead the sheep |

Litematica counts 167 grass blocks. 84 of them are the ground itself, so on a grass field you don't place them.

Also 1 lightning rod (3 copper ingots), it is not in the Litematica file.
