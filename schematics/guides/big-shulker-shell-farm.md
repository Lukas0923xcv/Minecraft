# Big shulker shell farm

You stand in a small cell in the middle and do nothing. Around you hang 24 places for shulkers, in 8 chambers of 3. The shulkers see you through low windows and shoot, but the bullets stay in the chambers and hit the shulkers. A shulker that is hit teleports into the scaffolding layers above and often leaves a new one behind. From the layers it falls back into a free place sooner or later. After about 8 hits it dies and drops a shell in half of the cases. Hopper carts under the chambers collect the shells.

Some shulkers don't come back. The farm keeps spares for that: at the end of a short arm on each of the four sides, one shulker waits under a trapdoor, and a small roof above it holds a few more. Each time the daylight detector changes its level (about 30 times a day), an observer opens the trapdoor for a moment. The waiting shulker teleports away, often to a chamber that needs one, and the next one from the small roof takes its place. The farm fills itself again this way, also after all 24 shooting shulkers died.

Size 41 x 41 blocks with the arms, 27 x 27 without, 17 high, 3,599 blocks. About 3,000 of them are flat layers of slabs and scaffolding. The redstone is one detector and one observer on each side, no dust, no repeaters. No clicking. Building effort: 3 to 4 of 5, because of the amount and the building over water.

| | Version of 29.12.2026 | This version (31.12.2026) |
|---|---|---|
| blocks | 6,372 | 3,599 |
| shells per hour | 330 | 299 |
| wide layers | 3, 31 x 31 | 2, 27 x 27 |
| dust and repeaters | 28 and 2 | none |

If you have already built the old version, leave it as it is.

**Not yet tested on a real server.** The rates here come from a local copy of the game. An older, simpler farm that works the same way gave only 8 shells in 54 minutes on a real server with speed mods, and nobody found out why. In a local copy with the same mods it was normal.

## Rate (26.3, measured locally)

About 299 shells per hour: 12,272 shells in two runs of 21 and 20 hours (300 and 299 per hour), counted in the chests. That is 91% of the old version, which was measured in the same way. Single hours were between 188 and 369. The player stood still, no Looting involved.

Neither run ended. At night the detector doesn't change for about 8 minutes, so a quiet time of some minutes is normal there. A fast model of the shulker rules, which gave 313 per hour, showed no end in 800 hours. That is a calculation, no promise.

## Where to build

Over water, for example an ocean or a big lake, with one empty block between the water and the chests. Shulkers can sit on solid ground within 8 blocks, and then they are lost to the farm. Keep land, trees and other builds at least 10 blocks away on all sides. The difficulty must not be Peaceful. The four daylight detectors at the ends of the arms need open sky above them, so don't roof the farm. Time must run: with `advance_time` off the farm stops after a while. It must be in the Overworld.

Put a lightning rod on a pillar 10 to 20 blocks beside the farm, under open sky, because lightning destroys minecarts. The rod itself was tested for an older chicken farm and the [big bamboo farm](big-bamboo-farm.md), not here.

## Building order

1. The 8 chambers. All are the same, four of them are turned. Climb a scaffolding tower beside each one and build from the bottom up: chest, 3 hoppers (the outer two point to the middle one), 3 rails in a row, a top slab at each end of the rails, floor of 3 planks, string on the planks, walls, planks as ceiling. Set the 3 carts on the rails before you close the floor. The slabs at the ends keep the carts in place, without them they push each other away and the shells stay on the floor.
2. The cell in the middle: 2 trapdoors, the ladder between them, stairs and slabs around it.
3. The top slabs that stick out of the chambers, 3 per chamber, and the 4 around the cell. They carry the lowest scaffolding layer.
4. The layers from the bottom up: scaffolding, one empty layer, slabs. Twice, both 27 x 27, with the four arms (1 wide, 6 long) in each layer. Start each scaffolding layer on the slabs or planks that Litematica shows under it and work outwards, or it falls. Bottom slabs are placed on a scaffolding block that you take away afterwards.
5. The end of each arm, all four the same. From the middle outwards in the lowest scaffolding layer: trapdoor, observer, daylight detector. The face of the observer looks at the detector. Leave the detector in day mode. Put top slabs under the observer and the detector, and one string on each side of the observer. Without the string a shulker sits down there. The cell under the trapdoor stays empty.
6. The small roof above each trapdoor: 6 scaffolding, one empty layer, 6 slabs. It starts on the one top slab at the end of the arm.
7. A scaffolding tower from the water up to the lower trapdoor of the cell. It may stay.
8. Take away all other towers. Leave the column above each detector free.

Check the slabs (top or bottom half) and the stairs (all upside down) with Litematica's verifier. A wrong one gives the shulkers a place to sit.

## Getting the shulkers

1. In an End city, place a boat directly beside a shulker. It is pulled in. An Invisibility potion helps, because shulkers shoot at you.
2. Pull the boat with a lead to the End's exit portal and let it fall in. It arrives at the world spawn with the shulker inside. The Minecraft Wiki describes a happy ghast as the cheapest carrier: https://minecraft.wiki/w/Tutorial:Shulker_farming
3. Bring the boat on the water under the farm, about halfway between the middle and a corner chamber.
4. Break the boat, then go into your cell. The shulker teleports up into the farm by itself within some seconds.

One shulker is enough: in 5 test starts with a single one, the farm had 20 or more after 5 to 15 minutes each time. With two it started in 8 of 8. Stay in the cell for at least two full days (40 minutes) after the start, so that the small roofs fill up.

## Using it

Open both trapdoors. Climb the tower, jump up to the ladder and stop on it with the sneak key when your head is in the cell. Look almost straight down and close the lower trapdoor, then look at the upper one and close it too. You now stand on it. Both must be closed, or bullets hit you from below.

Stay there. You need no food and no armor: the test player had neither and was never hit. If you want to leave, open both trapdoors and drop down.

Empty the 8 chests from below. One chest holds 1,728 shells, about 40 hours. When a chest is full, its hoppers and carts fill up too. After that shells are lost, but the farm keeps running.

If nothing new arrives for a full day (20 minutes), wait one more. If it stays empty, bring a new shulker.

## Tested and not tested

Tested in a local copy of Minecraft 26.3 on Easy with a fake player and skipped time:

- Two runs of 21 and 20 hours, see above.
- Killing every shulker except the 4 waiting ones and those in the small roofs: a chamber was taken again after 40 seconds to 6 minutes, and the farm was full again 10 minutes later, each of 4 times. With only the 4 waiting ones left it came back in 4 of 5 cases, in the fifth only 1 shulker was left after 10 minutes.
- Placing every block one by one, supports before scaffolding: nothing fell, all blocks as in the file, and the farm ran afterwards.
- Server restart, and the start with shulkers from boats under the farm.
- Full chests, a night with monsters, getting in and out of the cell and the detectors in rain and thunder were tested with the old version or with an older, simpler farm, which has the same chambers, cell and trapdoors.

The old version ran on a real server with speed mods on 30.12.2026 (61 shells in 10 minutes, 50 in the same local test). This version hasn't run on a real server yet.

Not tested: building by a real player, the trip through an End city (the boat through the portal was tested for the older design), Normal and Hard.

## What failed first

- Killing the extra shulkers with fire or campfires: they are immune. 24 minecarts in one block do kill them, but every version with them died out faster, because too few shulkers came back.
- Two shooting places as in the older design, with more shulkers per place or more layers: all died out within an hour once the extra shulkers were removed.
- Players closer than 8 blocks: the shulkers keep looking at the player and close for some seconds. That is why the chambers are 9 blocks away. It is also a reason why the older design is slow.
- The same farm with layers of 27 x 27 blocks died out once in 45 hours, after 11 hours. With 31 x 31 blocks, but without the two waiting groups, it still died out once, after 16 hours.
- Dust without a slab above it (old version): shulkers sat down over the redstone lines and the rate fell to about 100 per hour.
- Night mode with the repeater directly at the detector (old version): rain by day kept that trapdoor shut.
- In the model: two layers without the small roofs die out within hours. Layers of 25 x 25 instead of 27 x 27 give about 270 per hour. Arms on two sides only give about 290.

## Materials

In the Litematica file:

| Item | Number | Stacks |
|---|---|---|
| jungle slab | 1822 | 28.5 |
| scaffolding | 1425 | 22.3 |
| jungle stairs | 176 | 2.8 |
| jungle planks | 73 | 1.1 |
| string | 32 | 0.5 |
| minecart with hopper | 24 |  |
| rail | 24 |  |
| hopper | 24 |  |
| chest | 8 |  |
| jungle trapdoor | 6 |  |
| observer | 4 |  |
| daylight detector | 4 |  |
| ladder | 1 |  |

All wooden parts, with the chests for the hoppers, take about 380 jungle logs. The scaffolding takes about 1,430 bamboo and 238 string. The hoppers, carts and rails take about 370 iron ingots. The detectors and observers take 16 nether quartz, 12 glass, 8 redstone dust and 24 cobblestone.

Not in the file:

| Item | Number | For |
|---|---|---|
| shulker | 1 or 2 | the start, one was enough in the test |
| boat | 1 per shulker | bringing it |
| lead | 1 or 2 | pulling the boat |
| scaffolding | about 128 | towers while building and the way in |

Also 1 lightning rod (3 copper ingots), it is not in the Litematica file.
