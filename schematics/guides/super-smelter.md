# Super smelter

60 furnaces, 21,600 items per hour with every furnace running. Four hopper minecarts spread the items and the fuel evenly over all of them.

Size 49 x 8 x 8 blocks.

## What changed on 31.12.2026

The first version had 64 furnaces and made 23,080 per hour in the same test. This one makes 94% of that with fewer hoppers. If you already built the first version, keep it.

| Item | Version 1 | Version 2 |
|---|---|---|
| Hopper | 232 | 184 |
| Furnace | 64 | 60 |
| Rail | 136 | 128 |
| Chest | 14 | 10 |

That is about 1,000 iron instead of 1,250. The solid blocks are cobblestone now.

The hoppers under each row run from both ends to the middle and drop into one double chest there. The second hopper line in front of each row is gone.

## Using it

- Go up the stairs and step over the rail to the small floor between the chests.
- Things to smelt go into the two chests above the station at the front (the top one refills the lower one). Fuel goes into the chest next to the furnaces.
- The results land in two double chests on the ground, one under the middle of each row. At full speed they are full after about 19 minutes (version 1: 36), so connect your storage there.
- The lever on the timer stops it. The carts then wait at their stations.

## Building it in survival

- 184 hoppers, 60 furnaces, 128 rails, 36 powered rails, 25 redstone blocks, 10 chests (5 double), 4 hopper minecarts, 13 redstone, 4 repeaters, 2 comparators, 2 sticky pistons, 1 lever, 4 stairs, 87 cobblestone.
- In front of the stations, finish the rails of one lane before you lay the other. Then check that the curves look like in the schematic. With a straight crossing the two carts bump into each other and one can get stuck.
- Put exactly 20 of one item into one hopper of the timer. If it doesn't start, take them out and put them in again.
- Put the carts on the rails under the chests while the lever is on, then switch the lever off.
- Everything should be inside your simulation distance.

## Tests (31.12.2026, local copy without mods, raw iron and coal)

- Full load: 21,628 per hour over the last hour of 80 minutes, all 60 furnaces busy. After that 185,000 more ticks, no cart got stuck.
- Spread: a load of 1,500 gave every furnace 18 or 19.
- 3,456 raw iron in, with half of the smelter unloaded on the way: nothing lost.
- Not tested: servers with speed mods, a build by hand.
