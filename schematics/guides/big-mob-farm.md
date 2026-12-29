# Big mob farm

Ten equal dark floors high above an ocean. Every 24 seconds dispensers pour water over all floors for about 5 seconds. It pushes the mobs through a slit of open fence gates, 2 blocks wide, and they fall 32 to 59 blocks onto hoppers. You stand on a scaffolding above the farm and do nothing. No clicking and no mobs to bring.

Size 24 x 105 x 20 blocks, 5,803 blocks, 4,515 of them cobblestone. One player, who only has to be there. Building effort: 4 of 5. The floors are all the same and the redstone is small, but there are many blocks, 60 dispensers, and you work high up.

## Rate (26.3, measured locally, in the chests)

| Item | Big farm, per hour | The [mob farm](mob-farm.md), per hour |
|---|---|---|
| gunpowder | about 1,870 | 900 |
| arrows | about 1,790 | 770 |
| bones | about 1,790 (5,370 bone meal) | 720 |
| rotten flesh | about 1,720 | 820 |
| string | about 830 | none |

That is the mean of two ocean worlds over a full day and night each, about 8,000 items per hour against 3,150. Bows, armour and other single items come on top, up to about 240 per hour. They take many slots, so the ten double chests hold about 2.5 hours. No XP.

If about 700 bones and arrows per hour are enough for you, build the [mob farm](mob-farm.md). It has 2,397 blocks, no water and no redstone. A second small mob farm would not help, because one player gets only one monster limit of 70.

## Where to build

Above an ocean, at least 130 blocks away from land. This matters more than anything else: at one place on land the farm gave only 1,070 items per hour at night, because monsters on the ground took the places.

Put the lowest corner of the file at Y 92. The hopper floor is then at Y 101 and your feet are at Y 194 at the top.

## Building order

Keep these three rules in mind. All fence gates stay closed until the end, so you can't fall through the slit. The dispensers stay empty until all columns are done. The clock gets its items last.

1. Scaffolding column from the sea floor up to the roof. It is your way up, and the farm hangs on it. On water, start with a block on the sea floor.
2. Storage: five levels of two double chests, two hoppers pointing down between the levels.
3. Hopper floor, 4 x 21. The two middle rows point along the row to the chests, the outer rows point to the middle rows. Sneak and click on the hopper it should point to.
4. First floor, 32 blocks above the hoppers. [`big-mob-farm-one-floor`](../parts/big-mob-farm-one-floor.litematic) has one floor alone, you need 10, directly on top of each other. Each floor has:
   - the floor, with two rows of fence gates in the middle
   - the outer wall, 3 high, with 6 dispensers that face inwards, one block above the floor
   - behind each dispenser an observer whose face looks away from the farm
   - behind the observers a column of cobblestone walls between two cobblestone columns.
5. The columns of cobblestone walls must go through from the lowest floor to the roof without a gap, and nothing else may touch them at the sides. A block beside a column stops its signal there.
6. On every floor leave 4 blocks of the outer wall open beside the scaffolding (2 wide, 2 high, above the floor). That is your door for the later steps.
7. Roof, [`big-mob-farm-roof`](../parts/big-mob-farm-roof.litematic): bottom slabs, with full blocks only under the redstone. Under the 6 pieces of dust next to the trapdoors is glass. It must be glass, otherwise the top floor falls out of step.
8. The 6 trapdoors: click on the side of the top wall block of each column, on the side towards the farm. They stay closed.
9. The clock on the roof: check the directions of the comparators and pistons in the file. The two single pieces of dust next to the pistons must be crosses, not dots.
   Then lay the 6 slabs one layer higher, over the pistons, the redstone block and the two outer blocks, as in the file. Leave the hoppers open. Without these slabs skeletons spawn on the clock at night and shoot you off the scaffolding.
10. Upper scaffolding, 30 high, with the small shelter at the top. The shelter keeps phantoms away.
11. Go through all floors: put one water bucket into each dispenser and open all fence gates. Stand on the floor beside the gates, not on them. Take the torches out and close the door from outside.
12. Put 30 equal items that stack to 64, for example rotten flesh, into the hopper of the clock beside the redstone block. The redstone block starts to move back and forth.
13. Look from the last open door: the water must be on for about 5 seconds and off for about 18. Then close this door too.

Put torches on each floor while you build. A fall is death here, so wear Feather Falling boots and carry a water bucket.

If a single dispenser is the wrong way round (dry while the others are wet), wait until the others are dry, take its water up with a bucket and put the full bucket into the dispenser in place of the empty one.

## Using it

Climb to the top of the upper scaffolding and stay there. From sea level that takes about 42 seconds: up the lower scaffolding, 8 steps over the slabs of the roof, up the upper scaffolding. Keep to its west side near the top, the shelter's wall is on the east side. Climb by day if you can, the night was tried only once with the slabs in place.

Don't stand lower. Within 32 blocks of you, spiders that cling to a corner never vanish and slowly fill the farm. With the player 8 blocks lower the rate was about 6,700.

To empty the chests, climb down the lower scaffolding beside them. If the storage is full, new items are lost after 5 minutes, but the farm keeps running and goes on collecting once you empty it.

## Tested and not tested

Tested on a local 26.3 server with Carpet, with an idle fake player and skipped time, on Hard if nothing else is said:
- Two ocean worlds, 24 minutes each, day and night: 7,940 and 8,060 items per hour of the five kinds. No rise or fall over the 24 minutes.
- Easy and Normal in the first of these oceans, 24 minutes each, with the slabs on the clock: 7,720 and 7,270 items per hour of the five kinds.
- The climb with real key presses, in survival without armour, farm running, by day and once at night: 42 seconds from sea level to the waiting place, no damage. By day also the way down to the chests, no damage. Before the slabs were added, the player was shot from the roof at night and died.
- Phantoms: two players without sleep for over three days, 15 minutes at night. None came to the one with a block over the head as in the shelter, one group of 3 came to the one without. That is little data. Phantoms put beside the shelter by command killed a player without armour, so it only stops them from coming, it doesn't protect.
- A flat world: 8,180 per hour in 4 minutes, 7,890 in 4 minutes after a server restart.
- Storage full for 6 minutes, then emptied: it went on, with 6,080 per hour in the 4 minutes after it. Single 2 minute counts vary between 5,000 and 10,000.
- On land at night: 1,070 per hour.
- The redstone with 3 floors, every block set singly from bottom to top with normal updates: all dispensers in step.
- 5 minutes at the chests in survival with the farm running: no damage. No block was damaged by creepers.
- 4 to 9 ms per tick for the test server.

Not tested: building by a real player, the way down at night, more than 24 minutes without a break, and servers with speed mods.

What failed first:
- Floors 7 deep on each side of the slit: the water left dry corners and the mobs stayed there. With 5 deep every floor cell gets wet.
- Open trapdoors in the slit as in the [mob farm](mob-farm.md): mobs got stuck on their edges. Open fence gates have no edge and also hold the water back.
- Dust on stone above the top dispensers: the top floor fired only once per cycle.

## Materials

In the file [`big-mob-farm_8000-mob-drops-per-hour_hard`](../big-mob-farm_8000-mob-drops-per-hour_hard.litematic):

| Item | Number | Stacks |
|---|---|---|
| cobblestone | 4515 | 70.5 |
| jungle fence gate | 420 | 6.6 |
| cobblestone slab | 266 | 4.2 |
| cobblestone wall | 192 | 3 |
| scaffolding | 102 | 1.6 |
| hopper | 94 | 1.5 |
| dispenser | 60 |  |
| observer | 60 |  |
| redstone dust | 50 |  |
| chest | 20 |  |
| glass | 12 |  |
| jungle trapdoor | 6 |  |
| comparator | 2 |  |
| sticky piston | 2 |  |
| repeater | 1 |  |
| redstone block | 1 |  |

One floor alone, you need 10: 444 cobblestone, 42 fence gates, 18 cobblestone walls, 6 dispensers, 6 observers.

Not in the file:

| Item | Number | For |
|---|---|---|
| water bucket | 60 | one in each dispenser |
| items that stack to 64 | 30 | clock, all of one kind |
| scaffolding | about 40 plus the depth of the water | from the sea floor up to the lowest chest |
| torch | about 40 | light while you build, removed at the end |

What the larger items need:
- Cobblestone in total about 5,630 (88 stacks): blocks, slabs, walls, dispensers and observers. The [stone farm](cobblestone-stone-farm.md) makes that in about 40 minutes.
- Fence gates: 1,680 planks (420 logs). Hoppers and chests: 912 planks (228 logs). Any wood works, every fence gate has the same shape.
- Iron: 470 ingots for the hoppers, 180 for the buckets, 2 for the pistons.
- Dispensers: 60 bows (180 string, 180 sticks) and 60 redstone dust.
- Observers: 60 quartz and 120 redstone dust.
