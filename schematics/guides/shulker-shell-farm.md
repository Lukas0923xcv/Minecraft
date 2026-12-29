# Medium shulker shell farm

You stand in a small cell in the middle and do nothing. Two chambers with 3 shulkers each hang 10 blocks to the west and east. The shulkers see you through low windows and shoot, but the bullets stay in the chambers and hit the shulkers. A shulker that is hit teleports into the scaffolding layers above and often leaves a new one behind. After about 8 hits it dies and drops a shell in half of the cases. Hopper carts under the chambers collect the shells.

Two chambers alone would die out within a few hours. So this farm keeps spare shulkers: six wait under trapdoors on the north and south side, where they can't see you and aren't hit. At dawn and dusk a daylight detector opens these trapdoors for a moment, the six teleport into the layers, and some of them land in empty chambers. The waiting places fill up again by themselves. They are more than 8 blocks from the chambers, because shulkers nearer than that stop new ones from appearing.

Size 25 x 19 blocks, 17 high, 2,418 blocks, 2,250 of them flat layers of slabs and scaffolding. The redstone is one detector, one fence gate and one observer on each side, no dust. No clicking. Building effort: 3 of 5, an estimate.

| Farm | Blocks | Shells per hour | Restarts itself |
|---|---|---|---|
| Older, small design | 2,110 | 30 | no, levers by hand |
| This one | 2,418 | 78 | yes |
| [Big shulker shell farm](big-shulker-shell-farm.md) | 6,372 | 330 | yes |

## Rate (26.3, measured locally)

About 78 shells per hour, enough for 39 shulker boxes: 7,059 shells in three runs of 30 hours each (83, 78 and 74 per hour), counted in the chests. Single hours were between 40 and 110. The player stood still.

The chambers are empty about 29% of the time and wait for the next dawn or dusk, so 5 to 10 quiet minutes are normal. None of the three runs ended. On average 35 shulkers were in the farm, and the six waiting places were nearly always full.

## Where to build

Over water, for example an ocean or a big lake, with one empty block between the water and the chests. Shulkers can sit on solid ground within 8 blocks, and then they are lost to the farm. Keep land, trees and other builds at least 10 blocks away on all sides. The difficulty must not be Peaceful. The two daylight detectors at the north and south edge need open sky above them. Put a lightning rod on a pillar 10 to 20 blocks beside the farm, because lightning destroys minecarts (tested for other farms, not here). It must be in the Overworld, and time must run: with `advance_time` off the farm stops after a while.

## Building order

Directions are as in the file. If you turn it, they turn with it.

1. The 2 chambers. Climb a scaffolding tower beside each one and build from the bottom up: chest, 3 hoppers (the outer two point to the middle one), 3 rails in a row, a top slab at each end of the rails, floor of 3 planks, string on the planks, walls, planks as ceiling. Set the 3 carts on the rails before you close the floor. The slabs at the ends keep the carts in place.
2. The cell in the middle: 2 trapdoors, the ladder between them, stairs and slabs around it. The 6 stairs at head height on the north and south side matter: they hide you from the waiting shulkers.
3. The top slabs that stick out of the chambers, the 4 around the cell and the 4 single ones at the corners. They carry the lowest scaffolding layer.
4. The waiting places, the same on the north and south side. From the middle outwards: trapdoor, plank with a trapdoor on its left and right, observer, fence gate, daylight detector. The face of the observer looks at the fence gate. Leave the detector in day mode. Put top slabs under the plank, the observer and the detector. The cells under the 3 trapdoors stay empty.
5. The layers from the bottom up: scaffolding, one empty layer, slabs. Three times. Start each scaffolding layer on the slabs or planks that Litematica shows under it and work outwards, or it falls. Bottom slabs are placed on a scaffolding block that you take away afterwards.
6. The string in the middle of the top scaffolding layer.
7. A scaffolding tower from the water up to the lower trapdoor of the cell. It may stay.
8. Take away all other towers.

Check the slabs (top or bottom half) and the stairs (all upside down) with Litematica's verifier. A wrong one gives the shulkers a place to sit.

## Getting the shulkers

1. In an End city, place a boat directly beside a shulker. It is pulled in. An Invisibility potion helps, because shulkers shoot at you.
2. Pull the boat with a lead to the End's exit portal and let it fall in. It arrives at the world spawn with the shulker inside. The Minecraft Wiki describes a happy ghast as the cheapest carrier: https://minecraft.wiki/w/Tutorial:Shulker_farming
3. Bring the boat on the water under the farm, 5 to 8 blocks from the middle.
4. Break the boat, then go into your cell. The shulker teleports up into the farm by itself, mostly within some seconds.

Bring 2 shulkers. With two the farm started in 5 of 5 tests. With one it took off in 7 of 8, in the last one a single shulker was left after 40 minutes. The first shulkers often go to a waiting place, then nothing happens until the next dawn or dusk (up to 14 minutes). Stay in the cell for at least two full days (40 minutes) after the start.

## Using it

Open both trapdoors. Climb the tower, jump up to the ladder and stop on it with the sneak key when your head is in the cell. Look almost straight down and close the lower trapdoor, then look at the upper one and close it too. You now stand on it. Both must be closed, or bullets hit you from below.

Stay there. You need no food and no armor. In 90 hours the test player was hit once, for 3 damage (one and a half hearts), and had full health at every hourly check. If you want to leave, open both trapdoors and drop down.

Empty the 2 chests from below. One chest holds 1,728 shells, about 44 hours. When a chest is full, its hoppers and carts fill up too. After that shells are lost, but the farm keeps running.

If nothing new arrives for a full day (20 minutes), wait one more. If it stays empty, bring a new shulker.

## Tested and not tested

Tested in a local copy of Minecraft 26.3 on Easy with a fake player and skipped time:

- Three runs of 30 hours, see above.
- Two runs of 8 hours on Hard with natural monsters, days and nights, and a player who never sleeps: 1,301 shells, about 81 per hour. No damage to the player, all 6 carts stayed, no phantoms. In one run a monster was seen once in a while within the farm's outline (kind not checked), the farm ran on.
- Killing every shulker except the waiting ones, ten times: in nine cases at least two shulkers were shooting again after 80 to 920 seconds. In one case it took more than 40 minutes, but the farm recovered.
- The trapdoors over a full day in sun and in thunder: they opened at dawn and dusk only, and the waiting shulkers never shot.
- Placing every block one by one, supports before scaffolding: nothing fell.
- Server restart, full chests for 40 minutes, 20 minutes of night with monsters around (none got in), the start with shulkers from boats under the farm at six spots, getting in and out of the cell.

A fast model of the shulker rules, which matched the measured rate (80 per hour), showed no end in 600 hours of this layout. That is a calculation, no promise.

Not tested: building by a real player, the trip through an End city (the boat through the portal was tested for the older design), Normal, and servers with speed mods.

## What failed first (in the model)

- The [big shulker shell farm](big-shulker-shell-farm.md) with fewer chambers and its own restart (three shulkers behind a shut trapdoor for half a day): with 2,000 to 2,600 blocks of layers it ended after 1 to 40 hours.
- Waiting places nearer than 9 blocks to the chambers: ended after 4 to 20 hours.
- Opening the trapdoors at every change of the detector, about 28 times a day: about 98 shells per hour, but it ended after about 20 hours.
- Two scaffolding layers instead of three: 1,620 blocks of layers gave 33 shells per hour.
- Layers of 25 x 13 blocks: 300 blocks fewer, but 62 shells per hour.

## Materials

In the Litematica file:

| Item | Number | Stacks |
|---|---|---|
| jungle slab | 1,204 | 18.8 |
| scaffolding | 1,084 | 16.9 |
| jungle stairs | 56 | 0.9 |
| jungle planks | 38 | 0.6 |
| jungle trapdoor | 8 | |
| string | 7 | |
| hopper | 6 | |
| minecart with hopper | 6 | |
| rail | 6 | |
| chest | 2 | |
| observer | 2 | |
| jungle fence gate | 2 | |
| daylight detector | 2 | |
| ladder | 1 | |

All wooden parts, with the chests for the hoppers, take about 210 jungle logs. The scaffolding takes about 1,090 bamboo and 181 string. The hoppers, carts and rails take about 96 iron ingots. The detectors and observers take 8 nether quartz, 6 glass, 4 redstone dust and 12 cobblestone.

Not in the file:

| Item | Number | For |
|---|---|---|
| shulker | 2 | the start |
| boat | 1 per shulker | bringing it |
| lead | 1 or 2 | pulling the boat |
| scaffolding | about 128 | towers while building and the way in |

Also 1 lightning rod (3 copper ingots), it is not in the Litematica file.
