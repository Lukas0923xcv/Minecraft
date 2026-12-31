# Sugar cane farm

A flying machine cuts the cane, minecarts collect it, and a box loader packs it into shulker boxes. It needs open sky above it. 3 cane make 3 paper.

42 long, 11 wide, 6 high, or 49 x 14 and 16 high with the box loader. [`sugar-cane-farm-without-box-loader`](../parts/sugar-cane-farm-without-box-loader.litematic) ends in a double chest instead.

## Rate and materials

Without the box loader:

| | Number |
|---|---|
| Sugar cane per hour, measured on a local copy | 525 |
| The same on a real server with speed mods, 9 Minecraft days | 520 |
| Blocks to place, with cane and water | 1,359 |
| Leaves (cut with shears) | 156 |
| Planks | 2 |
| Redstone torches | 8 |
| Powered rails | 26 |
| Rails | 214 |
| Hopper minecarts | 4 |
| Cobblestone | 324 |

Also hoppers (9), slime blocks (9), sticky pistons (2), observers (2), daylight sensors (2) and chests (2).

## How to build it

1. Dig a pit 42 x 11, 2 deep, so the sugar cane stands at ground level. The rails lie straight on the ground, so the bottom of the pit has to be solid blocks. Sand and gravel are fine.
2. One layer deeper you only need a few holes: 9 for the row of hoppers, 2 for the chest and 8 for the redstone torches. Place the torches on the bottom of their holes, then put the cobblestone of the water rows on top. Each torch powers the rails on both sides of that cobblestone.
3. Lay the six lanes of rails. Lanes 2 and 3 lie side by side, and so do lanes 4 and 5. Each of these pairs is joined by a curve at the end away from the chest, and the curve forms by itself. Lanes 1 and 6 stay alone. The order doesn't matter, but look along the lane while you place the rails.
4. Put the 4 hopper minecarts on the first rail at the chest end: lanes 1, 2, 4 and 6. They start by themselves. Then cover the lanes with dirt.
5. Fill the three water rows with buckets and cover the water with leaves.
6. Plant the sugar cane and build the cobblestone wall around it. The long sides are one block lower than the two ends.
7. Build the flying machine: 9 slime blocks, 2 planks, 2 sticky pistons, 2 observers. Check the direction of the pistons and observers in Litematica.
8. Place the two daylight sensors last. They start the machine. Don't switch them to night mode.

Keep leaves on the water and at the two ends, as in the file. Slime drags most other blocks along.

## The box loader

- In the crafter, close six slots so that only the middle column stays open: shulker shell, chest, shulker shell. Then fill one barrel with shells and the other with chests, and never let one run empty.
- Put one empty shulker box into the dispenser and one into the gap in front of it.

## Not tested

Building it by hand. On a local copy it ran 5.5 hours of game time with three restarts and filled a box completely.

## If you built it before 31.12.2026

The older version is [`sugar-cane-farm-older-version`](../parts/sugar-cane-farm-older-version.litematic), with 6 hopper minecarts, 320 leaves and 24 redstone blocks. It makes about 5% more and keeps working.
