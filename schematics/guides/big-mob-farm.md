# Big mob farm

Eight equal dark floors just above an ocean. Every 17 seconds dispensers pour water over all floors for about 3 seconds. It pushes the mobs through a slit of open fence gates, 2 blocks wide, and they fall 32 to 53 blocks onto hoppers. You stand on a tall scaffolding above the farm and do nothing. No clicking and no mobs to bring.

Size 31 x 135 x 22 blocks, 4,783 blocks, 3,240 of them cobblestone. One player, who only has to be there. Building effort: 4 of 5. The floors are all the same and the redstone is small, but there are many blocks, 48 dispensers, and you work high up.

Changed on 31.12.2026: 8 floors instead of 10, and no wall blocks beside the floors. That saves 1,560 blocks, 12 dispensers and 12 observers and keeps 91% of the rate. If you have built the version with 10 floors, leave it.

The roof sticks out 4 blocks on all sides. These eaves are what makes the farm fast: the game starts each try to spawn a group in a random column, at a random height up to the highest block there, and then walks a few blocks sideways. Without a roof over the sea beside the farm, tries that start there can never reach the floors.

## Rate (26.3, measured locally, in the chests)

| Item | Big farm, per hour | The [mob farm](mob-farm.md), per hour |
|---|---|---|
| gunpowder | about 2,500 | 790 |
| arrows | about 2,450 | 740 |
| bones | about 2,460 (7,380 bone meal) | 750 |
| rotten flesh | about 2,130 | 720 |
| string | about 1,060 | none |

That is the mean of two ocean worlds over a full day and night each, about 10,600 items per hour. The version with 10 floors gave 11,590 in the same test on the same day. Bows, armour and other single items come on top, up to about 240 per hour. They take many slots, so the ten double chests hold about 1.8 hours (calculated). No XP.

The version without eaves gave 8,790 and 9,080 in the same two oceans. The first version also hung 30 blocks higher and gave 7,940 and 8,060. The game picks a random height between the bottom of the world and the roof for each try to spawn a mob, so a lower roof gives more mobs. If you have built it at the old height, leave it there and only add the eaves (below). That was not measured at the old height.

If about 700 bones and arrows per hour are enough for you, build the [mob farm](mob-farm.md). It has 1,815 blocks, no water and no redstone. A second small mob farm would not help, because one player gets only one monster limit of 70.

## Where to build

Above an ocean, at least 130 blocks away from land. This matters more than anything else: at one place on land the farm gave only 1,070 items per hour at night, because monsters on the ground took the places.

Put the lowest layer of the file at Y 62, that is the top layer of the sea. The lowest chests are then at Y 63, the hopper floor at Y 71 and your feet at Y 194 at the top.

## Building order

Keep these three rules in mind. All fence gates stay closed until the end, so you can't fall through the slit. The dispensers stay empty until all columns are done. The clock gets its items last.

1. Put scaffolding from the sea floor up to just below the surface, and one cobblestone block on it at Y 62. The scaffolding inside the farm stands on this block and is your way up.
2. Storage: five levels of two double chests, two hoppers pointing down between the levels.
3. Chest room around the chests, up to the hopper floor: cobblestone walls on all four sides, also directly behind the chests, 4 cobblestone under the chests, bottom slabs at Y 62 as floor, slabs on top of the walls and a wooden door on the west side. At night drowned come to the chests. Without the room they killed the player there, and their tridents fly through every gap, also between two chests. The slabs on the walls are needed too: without them zombies spawned up there and hit the player on the scaffolding. Keep the door closed. Between the hopper floor and the room stands a glass wall, 6 wide and 2 high, partly on top of the highest chests. It must be glass or another block that lets chests open. Some zombies on Hard have up to 100 health and survive the fall. Without the glass they walked over the chests and hit the player.
4. Hopper floor, 4 x 21. The two middle rows point along the row to the chests, the outer rows point to the middle rows. Sneak and click on the hopper it should point to.
5. First floor, 32 blocks above the hoppers. [`big-mob-farm-one-floor`](../parts/big-mob-farm-one-floor.litematic) has one floor alone, you need 8, directly on top of each other. Each floor has:
   - the floor, with two rows of fence gates in the middle
   - the outer wall, 2 high, above the floor's edge line, with 6 dispensers that face inwards in its lower row
   - beside the floor itself there is no wall block, only 2 at each end of the slit. The gap doesn't let light in. Start each wall row at a redstone column or at the slit's end and go sideways from there
   - behind each dispenser an observer whose face looks away from the farm
   - behind the observers a column of cobblestone walls between two cobblestone columns.
6. The columns of cobblestone walls must go through from the lowest floor to the roof without a gap, and nothing else may touch them at the sides. A block beside a column stops its signal there.
7. On every floor leave 4 blocks of the outer wall open beside the scaffolding (2 wide, 2 high, above the floor). That is your door for the later steps.
8. Roof, [`big-mob-farm-roof`](../parts/big-mob-farm-roof.litematic): bottom slabs, with full blocks only under the redstone. It sticks out 4 blocks over the walls on all sides. Lay these slabs one after the other from the roof, sneaking at the edge. Leave no gap in them, every open column costs a little. Under the 6 pieces of dust next to the trapdoors is glass. It must be glass, otherwise the top floor falls out of step.
9. The 6 trapdoors: click on the side of the top wall block of each column, on the side towards the farm. They stay closed.
10. The clock on the roof: check the directions of the comparators and pistons in the file. The two single pieces of dust next to the pistons must be crosses, not dots.
   Then lay the 6 slabs one layer higher, over the pistons, the redstone block and the two outer blocks, as in the file. Leave the hoppers open. Without these slabs skeletons spawn on the clock at night and shoot you off the scaffolding.
11. Upper scaffolding, 66 high, with the small shelter at the top. The shelter keeps phantoms away.
12. Go through all floors: put one water bucket into each dispenser and open all fence gates. Stand on the floor beside the gates, not on them. Take the torches out and close the door from outside.
13. Put 22 equal items that stack only to 16 (eggs, snowballs or signs) into the hopper of the clock beside the redstone block, first 16, then 6 right after. The redstone block starts to move back and forth. Items that stack to 64 don't work in this clock.
14. Look from the last open door: the water must be on for about 3 seconds and off for about 13. Then close this door too.

Put torches on each floor while you build. A fall is death here, so wear Feather Falling boots and carry a water bucket.

If a single dispenser is the wrong way round (dry while the others are wet), wait until the others are dry, take its water up with a bucket and put the full bucket into the dispenser in place of the empty one.

## Using it

Climb to the top of the upper scaffolding and stay there. From sea level that takes about 42 seconds: up the lower scaffolding, 8 steps over the slabs of the roof, up the upper scaffolding. Keep to its west side near the top, the shelter's wall is on the east side.

Don't stand lower. Within 32 blocks of you, spiders that cling to a corner never vanish and slowly fill the farm. With the player 8 blocks lower the rate of the first version was about 6,700 instead of 8,000.

To empty the chests, climb down the lower scaffolding into the chest room. From the lowest place on it (feet at Y 63) you reach the chests at Y 63 and 65, from Y 65 those at 65 and 67, and so on, two levels at a time. The scaffolding hides the others. Aim at the outer halves of the chests. If the storage is full, new items are lost after 5 minutes, but the farm keeps running and goes on collecting once you empty it.

## If you have already built the older version

The old roof ends at the walls, the clock holds 30 items and there is no glass at the hopper floor. You don't have to rebuild anything.

1. Lay 341 more bottom slabs around the roof, 4 blocks out from the walls on all sides, at the same height as the roof. Cover the space beside the redstone columns too, as in the new roof file.
2. Take 2 of the 30 items out of the clock. The water is then on for 4 seconds and off for 17.
3. Put the 12 glass blocks between hopper floor and chest room (step 3 above). Two of them replace slabs.

Measured with the slabs and 28 items in the old clock: about 10,680 items per hour instead of 8,940, two oceans, 24 minutes each.

With the new clock the big farm gives another 10% or so. It is optional. Move the clock (everything from the first cobblestone block behind the dust to the last dust) 2 blocks further away from the main dust line, put 2 more dust in the gap, and use 22 items that stack to 16. The new roof file shows it.

## Tested and not tested

Tested on a local 26.3 server with Carpet, with an idle fake player and skipped time, on Hard if nothing else is said. The present farm with 8 floors, 31.12.2026:
- Two ocean worlds, 24 minutes each, day and night: 10,560 and 10,637 items per hour of the five kinds. Beside it the version with 10 floors: 11,105 and 12,067.
- The final file, 8 minutes from dusk on: 10,597. After a server restart 10,830 in 4 minutes. Storage full for 6 minutes, then emptied: 9,660 in the 4 minutes after it. 5 minutes at the chests: no damage. No block was damaged and no scaffolding fell.
- 5 zombies with 100 health on the hopper floor, player beside it at night for 3 minutes: no damage. At the chests with 8 more drowned, 4 minutes at night: no damage.
- The climb with real key presses at night, 3 minutes of waiting and the way down: 42 seconds, no damage.
- The redstone with every block set singly from bottom to top, 3 floors: all dispensers in step.

The version with 10 floors and eaves, 31.12.2026:
- Two ocean worlds, 24 minutes each, day and night: 11,630 and 11,955 items per hour of the five kinds. These runs, and the ones after a restart and with full storage, were made before the glass was added.
- The final file with the glass, 8 minutes from dusk on: 12,525.
- After a server restart 11,325 in 4 minutes. Storage full for 6 minutes, then emptied: 11,010 in the 4 minutes after it.
- 5 zombies with 100 health put on the hopper floor by command, player beside it at night for 3 minutes: no damage with the glass. Without the glass, in the [simple mob farm](simple-mob-farm.md), they hit the player for 22 health in 1 minute. At the chests, with 8 more drowned, 4 minutes at night: no damage.
- The climb with real key presses at night, 3 minutes of waiting and the way down: 43 seconds, no damage. This was before the glass was added.
- The redstone with every block set singly from bottom to top with normal updates, 3 floors: all dispensers in step.
- No block was damaged and no scaffolding fell in these runs.

The version without eaves, 29.12.2026:
- Two ocean worlds, 24 minutes each, day and night, at this height: 8,790 and 9,080 items per hour of the five kinds. After a server restart 9,045 in 4 minutes. Storage full for 6 minutes, then emptied: 8,835 in the 4 minutes after it.
- The final farm with the chest room, 12 minutes on Normal from dusk on: 8,985 items per hour. The runs above were made without the chest room.
- The climb with real key presses, in survival without armour, farm running, by day and at night: 43 seconds from sea level to the waiting place, 3 minutes there, and the way down to the chests. No damage. The room had no walls behind the chests yet.
- 5 minutes at the chests at night on Hard, without armour, with 11 more drowned put into the sea by command: no damage. How the chest room came about is in the guide of the [simple mob farm](simple-mob-farm.md).

Tested at the old height, 30 blocks higher:
- The same two oceans, 24 minutes each: 7,940 and 8,060. Easy and Normal in the first one: 7,720 and 7,270.
- Before the slabs on the clock were added, the player was shot from the roof at night and died.
- Phantoms: two players without sleep for over three days, 15 minutes at night. None came to the one with a block over the head as in the shelter, one group of 3 came to the one without. That is little data. Phantoms put beside the shelter by command killed a player without armour, so it only stops them from coming, it doesn't protect.
- A flat world: 8,180 per hour in 4 minutes, 7,890 in 4 minutes after a server restart.
- Storage full for 6 minutes, then emptied: it went on, with 6,080 per hour in the 4 minutes after it. Single 2 minute counts vary between 5,000 and 10,000.
- On land at night: 1,070 per hour.
- The redstone with 3 floors, every block set singly from bottom to top with normal updates: all dispensers in step.
- 5 minutes at the chests in survival with the farm running, by day: no damage. No block was damaged by creepers.
- 4 to 9 ms per tick for the test server.

On a real server with speed mods, 31.12.2026, this version, flat desert, Easy: 1,232 items in the first 10 minutes, 1,221 in the same local test with the server's mods, about 7,800 per hour once running. Over a desert it gives less than over an ocean.

Not tested: building by a real player, more than 24 minutes without a break and the versions with eaves on Normal.

The version without eaves with the mods of a real server on 30.12.2026, on Easy with simulation distance 6 as there:
- On the server itself, at normal speed, 9 min 45 s: 6,745 items per hour, 2.5 ms per tick. The world there is flat desert without an ocean, so this number is only comparable with a flat desert. A local copy of the same place gave 5,970 with the mods and 6,075 without.
- In the first ocean on a local copy, 8 minutes of skipped time: 9,037 per hour with the mods, 8,655 without.
The mods don't slow the farm down. The differences are within the normal spread.

What failed first:
- 7 floors: 9,890 and 9,960 per hour (86%).
- Upside-down stairs instead of full blocks at foot level in the walls: about 7% more with few floors. They only keep light out when the full side points inwards, so they have to be placed from outside. Not worth it.
- Only 2 hopper rows under the slit: up to a quarter of the items was lost in one of two oceans.
- Only a faster flush without eaves: about 8,100 to 8,700, no better than before. Few mobs vanish before a flush here (4 to 9%), and water on the floors stops new ones.
- A flush every 12 seconds with eaves: about 11,700 in 8 minutes, no better than every 17.
- Upside-down stairs instead of full blocks in the walls: by calculation 14% more, measured nothing, because the monster limit of 70 is nearly reached.
- Floors 7 deep on each side of the slit: the water left dry corners and the mobs stayed there. With 5 deep every floor cell gets wet.
- Open trapdoors in the slit as in the [mob farm](mob-farm.md): mobs got stuck on their edges. Open fence gates have no edge and also hold the water back.
- Dust on stone above the top dispensers: the top floor fired only once per cycle.

## Materials

In the file [`big-mob-farm_10600-mob-drops-per-hour_hard`](../big-mob-farm_10600-mob-drops-per-hour_hard.litematic):

| Item | Number | Stacks |
|---|---|---|
| cobblestone | 3240 | 50.6 |
| jungle fence gate | 336 | 5.2 |
| cobblestone slab | 620 | 9.7 |
| cobblestone wall | 156 | 2.4 |
| scaffolding | 131 | 2.0 |
| hopper | 94 | 1.5 |
| dispenser | 48 | |
| observer | 48 | |
| redstone dust | 52 | |
| chest | 20 | |
| glass | 24 | |
| jungle trapdoor | 6 | |
| jungle door | 1 | |
| comparator | 2 | |
| sticky piston | 2 | |
| repeater | 1 | |
| redstone block | 1 | |

One floor alone, you need 8: 378 cobblestone, 42 fence gates, 18 cobblestone walls, 6 dispensers, 6 observers.

Not in the file:

| Item | Number | For |
|---|---|---|
| water bucket | 48 | one in each dispenser |
| eggs, snowballs or signs | 22 | clock, all of one kind |
| scaffolding | the depth of the water | from the sea floor up to the file's lowest layer |
| torch | about 40 | light while you build, removed at the end |

What the larger items need:
- Cobblestone in total about 4,330 (68 stacks): blocks, slabs, walls, dispensers and observers. The [stone farm](cobblestone-stone-farm.md) makes that in about 30 minutes.
- Fence gates: 1,344 planks (336 logs). Hoppers and chests: 912 planks (228 logs). Any wood works, every fence gate has the same shape.
- Iron: 470 ingots for the hoppers, 144 for the buckets, 2 for the pistons.
- Dispensers: 48 bows (144 string, 144 sticks) and 48 redstone dust.
- Observers: 48 quartz and 96 redstone dust.
