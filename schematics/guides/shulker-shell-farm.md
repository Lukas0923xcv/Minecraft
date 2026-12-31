# Medium shulker shell farm

You stand in a small cell in the middle and do nothing. Two chambers with 3 shulkers each hang 10 blocks to the west and east. The shulkers see you through low windows and shoot, but the bullets stay in the chambers and hit the shulkers. A shulker that is hit teleports into the scaffolding layers above and often leaves a new one behind. After about 8 hits it dies and drops a shell in half of the cases. Hopper carts under the chambers collect the shells.

Two of the three layer pairs cover the whole farm. The third is only a strip 5 blocks wide above your cell. Shulkers in the middle of the strip are too far from the chambers to go back, so about 35 of them collect there as a store. Below the strip, one shulker waits under a trapdoor on the north side and one on the south side. Each time the daylight detector changes its level (about 30 times a day), an observer opens the trapdoor for a moment. The waiting shulker teleports away, often to a chamber that needs one, and the next one from the store takes its place.

Size 27 x 17 blocks, 17 high, 1,934 blocks, 1,770 of them flat layers of slabs and scaffolding. The redstone is one detector and one observer on each side, no dust. No clicking. Building effort: 3 of 5, an estimate.

| Farm | Blocks | Shells per hour | Restarts itself |
|---|---|---|---|
| Older, simple design | 1,694 | 60 | yes |
| This one, since 31.12.2026 | 1,934 | 80 | yes |
| This one, version of 29.12.2026 | 2,418 | 78 | yes |
| [Big shulker shell farm](big-shulker-shell-farm.md) | 3,599 | 299 | yes |

If you have already built the old version, leave it as it is.

## Rate (26.3, measured locally)

About 80 shells per hour: 3,182 shells in two runs of 20 hours each (78 and 81 per hour), counted in the chests. The old version gave 78, measured in the same way. Single hours were between 57 and 107. The player stood still.

Neither run ended. The chambers are empty about 27% of the time and wait for the next opening. At night the detector doesn't change for about 8 minutes, so 10 to 15 quiet minutes are normal.

## Where to build

Over water, for example an ocean or a big lake, with one empty block between the water and the chests. Shulkers can sit on solid ground within 8 blocks, and then they are lost to the farm. Keep land, trees and other builds at least 10 blocks away on all sides. The difficulty must not be Peaceful. The two daylight detectors at the north and south edge need open sky above them. Put a lightning rod on a pillar 10 to 20 blocks beside the farm, because lightning destroys minecarts (tested for other farms, not here). It must be in the Overworld, and time must run: with `advance_time` off the farm stops after a while.

## Building order

Directions are as in the file. If you turn it, they turn with it.

1. The 2 chambers. Climb a scaffolding tower beside each one and build from the bottom up: chest, 3 hoppers (the outer two point to the middle one), 3 rails in a row, a top slab at each end of the rails, floor of 3 planks, string on the planks, walls, planks as ceiling. Set the 3 carts on the rails before you close the floor. The slabs at the ends keep the carts in place.
2. The cell in the middle: 2 trapdoors, the ladder between them, stairs and slabs around it. The stairs at head height on the north and south side matter: they hide you from the waiting shulkers.
3. The top slabs that stick out of the chambers, the 4 around the cell and the 4 single ones near the corners. They carry the lowest scaffolding layer.
4. The waiting places, the same on the north and south side. From the middle outwards: trapdoor, observer, daylight detector. The face of the observer looks at the detector. Leave the detector in day mode. Put top slabs under the observer and the detector. The cell under the trapdoor stays empty.
5. The layers from the bottom up: scaffolding, one empty layer, slabs. The first two pairs are 27 x 15, the third only 5 x 15. Start each scaffolding layer on the slabs or planks that Litematica shows under it and work outwards, or it falls. Bottom slabs are placed on a scaffolding block that you take away afterwards.
6. The string in the middle of the top scaffolding layer.
7. A scaffolding tower from the water up to the lower trapdoor of the cell. It may stay.
8. Take away all other towers.

Check the slabs (top or bottom half) and the stairs (all upside down) with Litematica's verifier. A wrong one gives the shulkers a place to sit.

## Getting the shulkers

1. In an End city, place a boat directly beside a shulker. It is pulled in. An Invisibility potion helps, because shulkers shoot at you.
2. Pull the boat with a lead to the End's exit portal and let it fall in. It arrives at the world spawn with the shulker inside. The Minecraft Wiki describes a happy ghast as the cheapest carrier: https://minecraft.wiki/w/Tutorial:Shulker_farming
3. Bring the boat on the water under the farm, 5 to 8 blocks from the middle.
4. When all boats are there, break them and go into your cell. The shulkers teleport up into the farm by themselves.

Bring 2 shulkers. In 8 test starts with 2 boats one died out and one still had only 5 or 6 shulkers after 40 minutes. The other 6 grew to more than 20. A third shulker makes the start safer. Stay in the cell for at least two full days (40 minutes) after the start.

## Using it

Open both trapdoors. Climb the tower, jump up to the ladder and stop on it with the sneak key when your head is in the cell. Look almost straight down and close the lower trapdoor, then look at the upper one and close it too. You now stand on it. Both must be closed, or bullets hit you from below.

Stay there. You need no food and no armor, the test player was never hit in 40 hours. If you want to leave, open both trapdoors and drop down.

Empty the 2 chests from below. One chest holds 1,728 shells, more than 40 hours. When a chest is full, its hoppers and carts fill up too. After that shells are lost, but the farm keeps running.

If nothing new arrives for a full day (20 minutes), wait one more. If it stays empty, bring a new shulker.

## Tested and not tested

Tested in a local copy of Minecraft 26.3 on Easy with a fake player and skipped time:

- Two runs of 20 hours, see above.
- Killing every shulker except the store and the 2 waiting ones, twice: a chamber was taken again after 40 seconds and after 8 minutes, and the farm recovered both times. With only the 2 waiting ones left it recovered in 1 of 2 cases, so the store matters.
- Placing every block one by one, supports before scaffolding: nothing fell, all blocks as in the file, and the farm ran afterwards.
- The start with shulkers from boats.
- Tested with an older, simpler farm, which has the same chambers, cell, strip and waiting places: 6 hours on Hard with natural monsters (no damage, all carts stayed), the trapdoors in sun and thunder, full chests, a server restart, getting in and out of the cell.

A fast model of the shulker rules, which gave 81 per hour, showed no end in 2,400 hours of this layout. That is a calculation, no promise.

The old version ran on a real server with speed mods on 30.12.2026 (18 shells in 10 minutes, 15 in the same local test). This version ran there on 31.12.2026: 84 shells in the first 71 minutes, starting with 6 shulkers. Two local runs with the same mods gave 70 and 95 in 70 minutes. It had two quiet spells of 5 and 8 minutes, when both chambers were empty and the daylight detector didn't change. That is normal. An older, simpler farm that works the same way gave only 8 shells in 54 minutes there on 30.12.2026, and nobody found out why.

Not tested: building by a real player, the trip through an End city (the boat through the portal was tested for the older design), Normal.

## What failed first (in the model)

- The same two layers with a smaller strip: with 3 instead of 5 blocks width only about 55 per hour, without the strip the farm ends within an hour.
- Layers 13 instead of 15 blocks deep: about 63 per hour.
- Six waiting shulkers with this many openings, or a strip 9 wide: they drain the store, some runs ended.
- Two layers of 25 x 15: about 75 per hour in the model and 120 blocks fewer. It would do as well, but with less margin.

## Materials

In the Litematica file:

| Item | Number | Stacks |
|---|---|---|
| jungle slab | 975 | 15.2 |
| scaffolding | 850 | 13.3 |
| jungle stairs | 52 | 0.8 |
| jungle planks | 27 |  |
| string | 7 |  |
| minecart with hopper | 6 |  |
| rail | 6 |  |
| hopper | 6 |  |
| jungle trapdoor | 4 |  |
| observer | 2 |  |
| chest | 2 |  |
| daylight detector | 2 |  |
| ladder | 1 |  |

All wooden parts, with the chests for the hoppers, take about 170 jungle logs. The scaffolding takes about 850 bamboo and 142 string. The hoppers, carts and rails take about 96 iron ingots. The detectors and observers take 8 nether quartz, 6 glass, 4 redstone dust and 12 cobblestone.

Not in the file:

| Item | Number | For |
|---|---|---|
| shulker | 2 or 3 | the start |
| boat | 1 per shulker | bringing it |
| lead | 1 or 2 | pulling the boat |
| scaffolding | about 128 | towers while building and the way in |

Also 1 lightning rod (3 copper ingots), it is not in the Litematica file.
