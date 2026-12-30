# Simple mob farm

Five equal dark floors just above an ocean. Every 24 seconds dispensers pour water over all floors for about 5 seconds. It pushes the mobs through a slit of open fence gates, 2 blocks wide, and they fall 32 to 44 blocks onto hoppers. You stand on a tall scaffolding above the farm and do nothing. No clicking and no mobs to bring.

The floors, the roof and the clock are those of the [big mob farm](big-mob-farm.md). There are half as many floors. The game picks a random height between the bottom of the world and the roof for each try to spawn a mob, so a lower roof gives more mobs per floor.

Size 26 x 135 x 20 blocks, of which the upper 78 are only a scaffolding. 3,376 blocks, 2,406 of them cobblestone. One player, who only has to be there. Building effort: 3 of 5.

## Rate (26.3, measured locally, in the chests)

| Item | This farm, per hour | The [mob farm](mob-farm.md) | The [big mob farm](big-mob-farm.md) |
|---|---|---|---|
| gunpowder | about 1,190 | 900 | 1,950 |
| rotten flesh | about 1,150 | 820 | 1,910 |
| bones | about 1,040 (3,120 bone meal) | 720 | 2,080 |
| arrows | about 1,000 | 770 | 2,060 |
| string | about 555 | none | 940 |
| all five | about 4,940 | 3,150 | 8,940 |
| blocks | 3,376 | 2,397 | 5,990 |
| dispensers | 30 | none | 60 |

That is the mean of two ocean worlds over a full day and night each. Bows, armour and other single items come on top, about 190 per hour. The eight double chests hold about 3 hours. No XP.

## Where to build

Above an ocean, at least 130 blocks away from land. On land, monsters on the ground take the places. The [big mob farm](big-mob-farm.md) gave only 1,070 items per hour at night at one place on land.

Put the lowest layer of the file at Y 62, that is the top layer of the sea. The lowest chests are then at Y 63, the hopper floor at Y 69 and your feet at Y 194 at the top. Don't stand lower, otherwise mobs in the sea and in the caves below take the farm's places.

## Building order

Keep these three rules in mind. All fence gates stay closed until the end, so you can't fall through the slit. The dispensers stay empty until all columns are done. The clock gets its items last.

1. Put scaffolding from the sea floor up to just below the surface, and one cobblestone block on it at Y 62. The scaffolding inside the farm stands on this block and is your way up. Take the part under water away again or leave it.
2. Storage: four levels of two double chests, two hoppers pointing down between the levels.
3. Chest room around the chests, up to the hopper floor: cobblestone walls on all four sides, also directly behind the chests, 4 cobblestone under the chests, bottom slabs at Y 62 as floor, slabs on top of the walls and a wooden door on the west side. At night drowned come to the chests. Without the room they killed the player there, and their tridents fly through every gap, also between two chests. The slabs on the walls are needed too: without them zombies spawned up there and hit the player on the scaffolding. Keep the door closed.
4. Hopper floor, 4 x 21. The two middle rows point along the row to the chests, the outer rows point to the middle rows. Sneak and click on the hopper it should point to.
5. First floor, 32 blocks above the hoppers. [`simple-mob-farm-one-floor`](../parts/simple-mob-farm-one-floor.litematic) has one floor alone, you need 5, directly on top of each other. Each floor has:
   - the floor, with two rows of fence gates in the middle
   - the outer wall, 3 high, with 6 dispensers that face inwards, one block above the floor
   - behind each dispenser an observer whose face looks away from the farm
   - behind the observers a column of cobblestone walls between two cobblestone columns.
6. The columns of cobblestone walls must go through from the lowest floor to the roof without a gap, and nothing else may touch them at the sides. A block beside a column stops its signal there.
7. On every floor leave 4 blocks of the outer wall open beside the scaffolding (2 wide, 2 high, above the floor). That is your door for the later steps.
8. Roof, [`simple-mob-farm-roof`](../parts/simple-mob-farm-roof.litematic): bottom slabs, with full blocks only under the redstone. Under the 6 pieces of dust next to the trapdoors is glass. It must be glass, otherwise the top floor falls out of step.
9. The 6 trapdoors: click on the side of the top wall block of each column, on the side towards the farm. They stay closed.
10. The clock on the roof: check the directions of the comparators and pistons in the file. The two single pieces of dust next to the pistons must be crosses, not dots. Then lay the 6 slabs one layer higher, over the pistons, the redstone block and the two outer blocks, as in the file. Leave the hoppers open. Without these slabs skeletons spawn on the clock at night and shoot you off the scaffolding.
11. Upper scaffolding, 77 high, with the small shelter at the top. The shelter keeps phantoms away.
12. Go through all floors: put one water bucket into each dispenser and open all fence gates. Stand on the floor beside the gates, not on them. Take the torches out and close the door from outside.
13. Put 30 equal items that stack to 64, for example rotten flesh, into the hopper of the clock beside the redstone block. The redstone block starts to move back and forth.
14. Look from the last open door: the water must be on for about 5 seconds and off for about 18. Then close this door too.

Put torches on each floor while you build. Wear Feather Falling boots and carry a water bucket. Beside the farm you fall into the sea, but not onto the hoppers.

If a single dispenser is the wrong way round (dry while the others are wet), wait until the others are dry, take its water up with a bucket and put the full bucket into the dispenser in place of the empty one.

## Using it

Climb to the top of the upper scaffolding and stay there. From sea level that takes about 42 seconds: up the lower scaffolding, 8 steps over the slabs of the roof, up the upper scaffolding. Keep to its west side near the top, the shelter's wall is on the east side.

To empty the chests, climb down the lower scaffolding into the chest room. From the lowest place on it (feet at Y 63) you reach the chests at Y 63 and 65, from Y 65 those at 65 and 67, and so on, two levels at a time. The scaffolding hides the others. Aim at the outer halves of the chests. If the storage is full, new items are lost after 5 minutes, but the farm keeps running and goes on collecting once you empty it.

## More floors

Each more floor is 516 blocks with 6 dispensers. Put it on top of the others, below the roof, and make the upper scaffolding 3 shorter, so that your feet stay at Y 194. With ten floors the farm is the [big mob farm](big-mob-farm.md) (about 8,900 items per hour). That one has five levels of chests, with the hopper floor at Y 71.

## Tested and not tested

Tested on a local 26.3 server with Carpet, with an idle fake player and skipped time, on Hard if nothing else is said:
- Two ocean worlds, 24 minutes each, day and night: 4,920 and 4,960 items per hour of the five kinds. No rise or fall over the 24 minutes. Single 2 minute counts lie between 2,900 and 7,700.
- Easy and Normal in the first of these oceans, 12 minutes each: 4,900 and 5,350.
- After a server restart, 4 minutes: 5,160.
- Storage full for 6 minutes, then emptied: it went on with 4,490 in the 4 minutes after it.
- The chests at night, in survival without armour, on Hard. Without the chest room a player died after about 2.5 minutes in one of two oceans, from drowned that came by themselves. With the final chest room and 9 to 11 more drowned, half of them with tridents: 4 minutes in one ocean and 5 in the other, no damage. Earlier versions of the room with gaps let tridents through (6 hearts each).
- The final farm with the chest room, 12 minutes on Normal from dusk on: 5,110 items per hour. The climb and the way down to the chests at night were tested with an earlier version of the room, which had no walls behind the chests: no damage.
- 5 minutes at the chests in survival with the farm running, by day, before the chest room was added: no damage. No block was damaged by creepers.
- The climb with real key presses, in survival without armour, farm running, by day and at night: 42 seconds from sea level to the waiting place, 3 minutes of waiting, and the way down to the chests. No damage.
- The redstone, with every block set singly from bottom to top with normal updates: all 30 dispensers in step.
- 4 to 8 ms per tick for the test server.

Not tested: building by a real player, more than 24 minutes without a break, and servers with speed mods. Phantoms put beside the shelter by command at night killed the player without armour. The shelter only keeps them from coming.

What failed first:
- One water source for all floors, in the roof, with the water running down from floor to floor. It works with 14 dispensers and hardly any redstone, but it needs 3,883 blocks for about the same rate.
- In one test the lower scaffolding fell down, because it hung in the water without a block under it.

## Materials

In the file [`simple-mob-farm_4900-mob-drops-per-hour_medium`](../simple-mob-farm_4900-mob-drops-per-hour_medium.litematic):

| Item | Number | Stacks |
|---|---|---|
| cobblestone | 2406 | 37.6 |
| cobblestone slab | 283 | 4.4 |
| jungle fence gate | 210 | 3.3 |
| scaffolding | 131 | 2.0 |
| cobblestone wall | 102 | 1.6 |
| hopper | 92 | 1.4 |
| redstone dust | 50 | |
| dispenser | 30 | |
| observer | 30 | |
| chest | 16 | |
| glass | 12 | |
| jungle trapdoor | 6 | |
| jungle door | 1 | |
| comparator | 2 | |
| sticky piston | 2 | |
| repeater | 1 | |
| redstone block | 1 | |

One floor alone, you need 5: 444 cobblestone, 42 fence gates, 18 cobblestone walls, 6 dispensers, 6 observers.

Not in the file:

| Item | Number | For |
|---|---|---|
| water bucket | 30 | one in each dispenser |
| items that stack to 64 | 30 | clock, all of one kind |
| scaffolding | the depth of the water | from the sea floor up to the file's lowest layer |
| torch | about 20 | light while you build, removed at the end |

What the larger items need:
- Cobblestone in total about 3,040 (48 stacks): blocks, slabs, walls, dispensers and observers.
- Fence gates: 840 planks (210 logs). Hoppers and chests: 864 planks (216 logs). Any wood works, every fence gate has the same shape.
- Iron: 460 ingots for the hoppers, 90 for the buckets, 2 for the pistons.
- Dispensers: 30 bows (90 string, 90 sticks) and 30 redstone dust.
- Observers: 30 quartz and 60 redstone dust.
