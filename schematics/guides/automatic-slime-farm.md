# Automatic slime farm

1,000 chickens lay eggs, the chicks get Oozing and turn into slimes. The farm brews its own potions, and nobody has to hit anything.

20 x 11 blocks, 16 high, Minecraft 26.3. Positions below are x y z, counted from the lowest north-west corner of the schematic (0 0 0).

| File | For |
|---|---|
| [`automatic-slime-farm-raising-chickens`](../parts/automatic-slime-farm-raising-chickens.litematic) | build this first, it raises the chickens |
| [`automatic-slime-farm_5950-slime-balls-per-hour_hard`](../automatic-slime-farm_5950-slime-balls-per-hour_hard.litematic) | the finished farm |
| [`automatic-slime-farm-no-brewer`](../parts/automatic-slime-farm-no-brewer.litematic) | easier: no brewing part, you put potions into a barrel (17 x 9 blocks) |

## Rate

| File | Slime balls per hour | Slime blocks per hour | Blocks to place |
|---|---|---|---|
| Finished farm | 5,950 | 660 | 315 |
| Without the brewer | 5,860 | 650 | 219 |

Measured on a local copy over 76 minutes of game time. A longer run of 3.3 hours gave 5,350 slime balls per hour, and 20 minutes with 1,000 real chickens and speed mods gave 5,540.

On a real server with speed mods, 31.12.2026, it made 610 slime blocks per hour (about 5,500 slime balls) in 37 minutes.

## Before you build

The walls of the killing pit have to be two blocks thick and the inner layer must not be glass. Small slimes that appear inside the wall die there. With glass they got out.

## Materials

Finished farm: 162 cobblestone, 45 redstone dust, 29 hoppers, 25 glass, 11 repeaters, 9 soul campfires, 7 comparators, 5 cobwebs, 4 dispensers, 4 redstone torches, 3 droppers, 2 chests, 2 sticky pistons, 1 each of crafter, barrel, scaffolding, brewing stand, water bucket, rail, redstone block, hopper minecart. Also 300 of any item for the clock.
Only for raising: 3 droppers, 1 dispenser, 7 redstone dust, 5 cobblestone.

## Raising the chickens

1. Build the raising file. Put a hopper minecart on the rail at 11 12 4 and 300 of one item into the clock hopper at 3 9 8. Leave the brewing part empty for now.
2. Put eggs into the dispenser at 10 14 4, up to 9 stacks. The farm then collects the eggs of its own chickens and throws them back in.
3. From 20 chickens to 1,000 takes about 5 hours by calculation, from 100 about 3.
4. At about 1,000 chickens (F3 shows the entity count) take out the three droppers at 10 11 4 to 10 13 4, the dispenser at 10 14 4 and the redstone dust from 11 10 3 upwards. Close the hole at 10 14 4 with glass right away.
5. Break the hopper at 11 11 4 and place it again so that it points east. Then place the missing hopper at 11 10 4, pointing down. Compare with the finished file.

## Running it

| Item | Where | Use per hour |
|---|---|---|
| Glass bottles, up to 9 stacks | dispenser 16 12 7 | 15 |
| Gunpowder | dropper 15 12 6 | 5 |
| Nether wart | dropper 15 12 8 | 5 |
| Slime blocks | dropper 14 12 7 | 5 |
| Blaze powder | hopper 15 10 6 | under 1 |

In the first 2 hours it uses up to three times as much, because it fills a reserve of about 60 potions. Don't let gunpowder, nether wart or slime blocks run out while bottles are left, or the order of the ingredients gets mixed up. To fix that, empty the brewing stand and the two hoppers above it.

Without the brewer: put Splash Potions of Oozing into the barrel at 11 8 6, 15 per hour. A full barrel lasts almost 2 hours.

The ingredients are 12 blocks up, so put scaffolding or a ladder next to them. A player has to be near the farm. The chest holds 3,456 slime blocks, enough for about 5 hours.

## Not tested

Building it by hand, and changing from raising to running.

## If you built it before 31.12.2026

The older version is [`automatic-slime-farm-older-version`](../parts/automatic-slime-farm-older-version.litematic), 23 x 19 x 17 and 656 blocks, with about the same rate. It keeps working. It takes its slime blocks for the potions from its own output: put 8 into the slime dropper once at the start, and 300 redstone dust into the right hopper of the clock.
