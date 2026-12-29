# Big shulker shell farm

You stand in a small cell in the middle and do nothing. Around you hang 24 places for shulkers, in 8 chambers of 3. The shulkers see you through low windows and shoot, but the bullets stay in the chambers and hit the shulkers. A shulker that is hit teleports into the scaffolding layers above and often leaves a new one behind. From the layers it falls back into a free place sooner or later. After about 8 hits it dies and drops a shell in half of the cases. Hopper carts under the chambers collect the shells.

Now and then all shulkers die by bad luck. The farm then starts again by itself: a trapdoor on the east side is shut by day and one on the west side by night, each switched by a daylight detector. The three shulkers behind a shut trapdoor don't see you, so they neither shoot nor get hit. When it opens, at the latest half a day later (10 minutes), they fill the farm again.

Size 31 x 31 blocks, 17 high, 6,372 blocks. About 5,500 of them are flat layers of slabs and scaffolding. The only redstone is two lines of dust with one repeater each. No clicking. Building effort: 4 of 5, because of the amount and the building over water. It is less fiddly than an older, small design.

## Rate (26.3, measured locally)

About 330 shells per hour: 29,688 shells in three runs of 30 hours each (338, 319 and 333 per hour), counted in the chests. Single hours were between about 290 and 360. The player stood still, no Looting involved.

In these 90 hours all shooting shulkers died three times. The farm came back by itself each time within about 2 to 5 minutes.

One case remains: the three waiting shulkers keep the health they had when the trapdoor shut, so a restart can fail if all three are weak. A calculation gives 95 of 100 restarts that work. With one restart in about 30 hours, the farm would end for good about once in 600 hours of standing there. That is an estimate, it never happened in the tests with this version. The spare shulker is for that.

The older, small design gives about 30 per hour and died out in two of three runs.

## Where to build

Over water, for example an ocean or a big lake, with one empty block between the water and the chests. Shulkers can sit on solid ground within 8 blocks, and then they are lost to the farm. Keep land, trees and other builds at least 10 blocks away on all sides. The difficulty must not be Peaceful. The two daylight detectors at the edges need open sky above them, so don't roof the farm. It must be in the Overworld.

Put a lightning rod on a pillar 10 to 20 blocks beside the farm, under open sky, because lightning destroys minecarts. The rod itself was tested for the [chicken farm](chicken-farm.md) and the [big bamboo farm](big-bamboo-farm.md), not here.

## Building order

1. The 8 chambers. All are the same, four of them are turned. Climb a scaffolding tower beside each one and build from the bottom up: chest, 3 hoppers (the outer two point to the middle one), 3 rails in a row, a top slab at each end of the rails, floor of 3 planks, string on the planks, walls, planks as ceiling. Set the 3 carts on the rails before you close the floor. The slabs at the ends keep the carts in place, without them they push each other away and the shells stay on the floor.
2. The cell in the middle: 2 trapdoors, the ladder between them, stairs and slabs around it.
3. The rows of top slabs that stick out of the chambers and the 4 around the cell. They carry the lowest scaffolding layer.
4. The two redstone lines in the lowest scaffolding layer: daylight detector at the edge, 6 dust, repeater pointing to the middle, 8 dust, trapdoor. Put a bottom slab one block above every dust and repeater, otherwise shulkers settle there and the farm stalls. Right-click the detector on the west side once, so that it turns to night mode (its top turns blue).
5. The layers from the bottom up: scaffolding, one empty layer, slabs. Three times. Start each scaffolding layer on the slabs or planks that Litematica shows under it and work outwards, or it falls. Bottom slabs are placed on a scaffolding block that you take away afterwards.
6. The string in the middle of the top scaffolding layer.
7. A scaffolding tower from the water up to the lower trapdoor of the cell. It may stay.
8. Take away all other towers. Leave the column above each detector free.

Check the slabs (top or bottom half) and the stairs (all upside down) with Litematica's verifier. A wrong one gives the shulkers a place to sit.

## Getting the shulkers

1. In an End city, place a boat directly beside a shulker. It is pulled in. An Invisibility potion helps, because shulkers shoot at you.
2. Pull the boat with a lead to the End's exit portal and let it fall in. It arrives at the world spawn with the shulker inside. The Minecraft Wiki describes a happy ghast as the cheapest carrier: https://minecraft.wiki/w/Tutorial:Shulker_farming
3. Bring the boat on the water under the farm, about halfway between the middle and a corner chamber.
4. Break the boat, then go into your cell. The shulker teleports up into the farm by itself within some seconds.

One shulker is enough: in the test a single one had become 7 half a minute later. Bring a second one if you can, and leave it in its boat at least 20 blocks away as a spare. Stay in the cell for at least a full day (20 minutes) after the start, so that the waiting places fill up.

## Using it

Open both trapdoors. Climb the tower, jump up to the ladder and stop on it with the sneak key when your head is in the cell. Look almost straight down and close the lower trapdoor, then look at the upper one and close it too. You now stand on it. Both must be closed, or bullets hit you from below.

Stay there. You need no food and no armor: the test player had neither and was never hit. If you want to leave, open both trapdoors and drop down.

Empty the 8 chests from below. One chest holds 1,728 shells, about 40 hours. When a chest is full, its hoppers and carts fill up too. After that shells are lost, but the farm keeps running.

If it stays empty for more than a full day, break the boat with the spare shulker under the farm.

## Tested and not tested

Tested in a local copy of Minecraft 26.3 on Easy with a fake player and skipped time:

- Three runs of 30 hours, see above.
- Killing every shulker except the waiting ones, twice by day and twice by night: the farm restarted all four times.
- The switching times of both trapdoors over a full day in sun, rain and thunder.
- Placing every block one by one, in the order of this how-to as far as it matters (supports before scaffolding): nothing fell.
- Server restart, full chests for 40 minutes, a night with monsters around (none got in), the start with shulkers from boats under the farm, getting in and out of the cell.

Not tested: building by a real player, the trip through an End city (the boat through the portal was tested for the older design), Normal and Hard, and servers with speed mods.

## What failed first

- Killing the extra shulkers with fire or campfires: they are immune. 24 minecarts in one block do kill them, but every version with them died out faster, because too few shulkers came back.
- Two shooting places as in the older design, with more shulkers per place or more layers: all died out within an hour once the extra shulkers were removed.
- Players closer than 8 blocks: the shulkers keep looking at the player and close for some seconds. That is why the chambers are 9 blocks away. It is also a reason why the older design is slow.
- The same farm with layers of 27 x 27 blocks died out once in 45 hours, after 11 hours. With 31 x 31 blocks, but without the two waiting groups, it still died out once, after 16 hours.
- Dust without a slab above it: shulkers sat down over the redstone lines and the rate fell to about 100 per hour.
- Night mode with the repeater directly at the detector: rain by day kept that trapdoor shut.

## Materials

In the Litematica file:

| Item | Number | Stacks |
|---|---|---|
| jungle slab | 3,232 | 50.5 |
| scaffolding | 2,748 | 42.9 |
| jungle stairs | 176 | 2.8 |
| jungle planks | 98 | 1.5 |
| string | 25 | 0.4 |
| hopper | 24 | 0.4 |
| minecart with hopper | 24 | |
| rail | 24 | 0.4 |
| chest | 8 | |
| jungle trapdoor | 4 | |
| redstone dust | 28 | 0.4 |
| repeater | 2 | |
| daylight detector | 2 | |
| ladder | 1 | |

All wooden parts, with the chests for the hoppers, take about 600 jungle logs. The scaffolding takes about 2,750 bamboo and 458 string. The hoppers, carts and rails take about 370 iron ingots. The two daylight detectors need 6 glass and 6 nether quartz, the repeaters 6 stone.

Not in the file:

| Item | Number | For |
|---|---|---|
| shulker | 1 or 2 | the start, one was enough in the test |
| boat | 1 per shulker | bringing it |
| lead | 1 or 2 | pulling the boat |
| scaffolding | about 128 | towers while building and the way in |

Also 1 lightning rod (3 copper ingots), it is not in the Litematica file.
