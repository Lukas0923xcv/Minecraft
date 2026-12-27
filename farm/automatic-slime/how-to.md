# Automatic slime farm

23 x 19 x 17 blocks, schematic `automatic-slime-farm.litematic`. Positions below are x y z on Load Balancing (origin 1440 56 1000).

## What it does

1,000 chickens sit in one scaffolding block and lay eggs. A hopper minecart under the floor collects them. Two dispensers throw the eggs into a small cell, and the chicks sink through five cobwebs, 413 ticks per block. Every 4 minutes one splash potion of Oozing hits all chicks in the cobwebs. They then drop onto soul campfires one after the other. This matters because a mob leaves no slimes when 24 are already near it.

The slimes die on the same campfires. A crafter turns the balls into slime blocks, a bubble column lifts them to the chest. Some go to the brewer, which makes the next potions.

## What you fill in

| Item | Where | Use per hour |
|---|---|---|
| Glass bottles, up to 9 stacks | dispenser 1444 68 1008 | 15 |
| Gunpowder | dropper 1443 68 1007 | 5 |
| Nether wart | dropper 1443 68 1009 | 5 |
| Blaze powder | hopper 1443 66 1007 | under 1 |
| 8 slime blocks, only once at the start | dropper 1442 68 1008 | 0 |

In the first 2 hours it uses up to three times as much, because it fills a reserve of about 70 potions. The slime dropper also keeps up to 9 stacks of slime blocks.

Don't let gunpowder or nether wart run out while bottles are left. The order of the ingredients then gets mixed up. To fix it, empty the brewing stand and the two hoppers above it.

## Building it

1. Paste or build the schematic. Litematica may not place the hopper minecart: put one on the rail at 1434 71 1000.
2. Put 300 redstone dust in the right hopper of the clock (1428 67 1002), then the ingredients.
3. Get the chickens: chicken lever (1429 72 1000) off, egg lever (1434 69 1002) on. Throw in the first eggs through the dispenser at 1433 73 1000. The farm then throws its own eggs back in.
4. At about 1,000 chickens: chicken lever on, egg lever off.

Growing from 100 chickens to 1,000 takes about 3 hours by calculation, from 20 about 5 hours. More than 1,000 is not worth it: 2,000 gave about 20% more slime.

The farm only runs while a player is near it. The chest holds 3,456 blocks, enough for about 5.5 hours.

## Results

Load Balancing, 27.12.2026, 10 potions, 48,062 ticks (40 minutes of game time, fast-forwarded with `tick sprint`): 403 slime blocks, 40 blocks (363 slime balls) per potion, about 604 blocks (5,430 balls) per hour. 5 ms per tick at normal speed.
Local copy, an earlier version: 64 minutes of game time without a stop, no slime got out.

Not tested: building it by hand in survival, and growing all the way to 1,000 chickens.

On the server: `/function autoslime:place`, wait for "ready", then `/function autoslime:chickens` (1,000 test chickens). `/function autoslime:remove` takes it away.
