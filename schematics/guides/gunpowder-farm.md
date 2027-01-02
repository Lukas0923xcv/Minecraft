# Gunpowder farm

24 low dark floors above an ocean. Only creepers fit in them. Every 16 seconds water runs over all floors and pushes the creepers through a slit in the middle. They fall into a channel, which brings them to you, and you kill them with a Looting sword. Nothing in it is alive: no cats, no golems, no villagers. You don't clear or light up any land around it.

Size 26 x 124 x 42 blocks, 24,705 blocks. One player. Building effort: 5 of 5. There is little variety (24 equal floors), but it is a lot of blocks, 192 water buckets, and you work high above the sea.

## Rate (26.3, measured locally, in the storage)

| How you use it | Gunpowder per hour |
|---|---|
| you hit every 13 ticks, Looting III | about 16,000 |
| you stand in the corner and do nothing | about 2,850 |

Compared in the same ocean: the [creeper farm](creeper-farm.md) with 30 snow golems gave 14,150 in 24 minutes, this one 16,050 in 26 minutes. That farm needs about 2,700 blocks less. If you have built it already, don't rebuild.

The [big mob farm](big-mob-farm.md) gives about 2,500 gunpowder per hour without clicking, and bones and arrows too, with 4,783 blocks. If you never want to hit, build that one.

## Where to build

Above an ocean, 150 blocks away from land. Put the lowest layer of the file at Y 130. You then stand at Y 155 and the roof is at Y 251. At Y 118 it gave about 5% less than at Y 145, and Y 130 was best.

On land the caves and the ground below you fill the monster limit, and the farm gives almost nothing.

## How it works

- The ceiling of each floor is a layer of closed trapdoors. The room under it is 1.81 blocks high. A creeper is 1.7 high and fits, zombies and skeletons don't.
- Single closed trapdoors lie on the floor, in every third block. A spider is 1.4 wide and finds no free place between them.
- The roof sticks out 6 blocks on all sides. That brings more spawns, as in the [big mob farm](big-mob-farm.md).

## Building order

Three rules: all fence gates stay closed until the end, so you can't fall through the slit. The dispensers stay empty until all columns are done. The clock gets its items last.

Layers are counted from the bottom of the file, starting at 0.

1. Two scaffolding columns from the sea floor up to Y 129. One continues as the scaffolding in the storage, the other stands outside at the end wall of the floors and is your way to every floor and to the roof.
2. Storage and killing room, [`gunpowder-farm-bottom`](../parts/gunpowder-farm-bottom.litematic), layers 0 to 29. They are the same as in the [creeper farm](creeper-farm.md), so its notes on the box fillers hold here too:
   - Hoppers: sneak while placing and check their direction.
   - All six repeaters are set to 4. Comparators stay in normal mode.
   - Don't eat the cakes. They set when a box is swapped.
   - Put one empty shulker box into the gap under each piston (layer 21) before the first gunpowder arrives, and the supply into the chests at layer 23.
3. The channel, layers 29 to 32. It is 2 wide and runs under the whole slit. At both ends it lies one block higher for 3 or 4 blocks. Place 7 water sources: 2 at each end (layer 32) and 3 in the middle, opposite the exit to you (layer 30). The rest flows by itself. The three signs at the exit hold the water back.
4. The dark tube around the channel up to layer 48.
5. The first floor at layer 49. [`gunpowder-farm-one-floor`](../parts/gunpowder-farm-one-floor.litematic) has one floor alone, you need 24 directly on top of each other, 3 layers each:
   - First layer: the floor with two rows of fence gates in the middle.
   - Second layer: the wall with 8 dispensers that face inwards, and 36 closed trapdoors lying on the floor.
   - Third layer: the wall and the ceiling of 280 closed trapdoors in the upper half of the block. Leave it open above the gates. It is easiest to place the next floor first and then click on its underside.
   - Behind each dispenser an observer whose face looks away from the farm, behind the observers a column of cobblestone walls between two cobblestone columns.
   - Beside the floor itself there is no wall block. The gap lets no light in.
6. The columns of cobblestone walls go through from the lowest floor to the roof without a gap. Nothing else may touch them at the sides.
7. On every floor leave 4 blocks of the end wall open beside the scaffolding (2 wide, 2 high). That is your door for step 10.
8. Roof, [`gunpowder-farm-roof`](../parts/gunpowder-farm-roof.litematic): bottom slabs, full blocks only under the redstone, glass under the 8 pieces of dust next to the trapdoors. Leave no gap in the eaves, except for the scaffolding.
9. Redstone on the roof:
   - The 8 trapdoors: click on the side of the top wall block of each column, on the side towards the farm. They stay closed.
   - The two single pieces of dust next to the pistons must be crosses.
   - Lay the 6 slabs over the clock as in the file.
10. Go through all floors: one water bucket into each dispenser, open all fence gates (stand beside them), take the torches out, close the door from outside.
11. Put 22 items that stack only to 16 (eggs, snowballs or signs) into the clock's hopper beside the redstone block, first 16, then 6 right after.
12. Look from the last open door: the water must be on for about 3 seconds and off for about 13. Then close this door too.

If a single dispenser is the wrong way round (dry while the others are wet), wait until the others are dry, take its water up with a bucket and put the full bucket into the dispenser in place of the empty one.

A fall is death here. Wear Feather Falling boots, carry a water bucket, and keep torches on each floor while you build.

## Using it

Stand in the killing room right in front of the opening, feet on layer 25. Look straight at the opening and 22 degrees down. Hit every 13 ticks, that is the full charge of the sword. The test player stood 8.7 blocks from the file's west edge and 21.5 from its north edge, looking east.

Without hitting: stand in a corner of the killing room from which you can't see the opening, for example at 2.5 and 16.5. The creepers then crush each other. Don't stand in front of the opening without hitting, they would blow up.

Full shulker boxes (about 1,600 gunpowder each) arrive in the chests at layer 19. Each of the three fillers has room for 54 full boxes and for 54 empty ones, about 16 hours. Refill the empty ones in time. If a filler stops, open its box on layer 21 and take out everything that isn't gunpowder.

## Tested and not tested

Tested on a local 26.3 server with Carpet, on Hard, with a fake player and skipped time, 02.01.2027:
- Two oceans, 26 minutes each, day and night: 6,544 and 6,595 creepers and 16,052 and 16,290 gunpowder per hour. The player took no damage, no block was broken, no spider came.
- All three box fillers swapped their box at about 1,600 gunpowder. In one of the two runs a few arrows and bones lay in the boxes too, in another run some rotten flesh. I didn't find out where they came from. The fillers kept running.
- After a server restart: 16,635 per hour in 4 minutes.
- Without hitting, 6 and 10 minutes: 2,690 and 3,042 per hour. No damage.
- The redstone with 3 floors, every block set singly from bottom to top: all dispensers in step.

Not tested: building by a real player, a full storage, the climb, phantoms, other difficulties than Hard, a run over 26 minutes without a break, and servers with speed mods.

What gave less:
- Floors without the trapdoors on the ground: about as many creepers, but spiders took a third of the places and brought string into the storage.
- These trapdoors in the last row before the slit: creepers got stuck behind them, 79% fell instead of 93%.
- 20 floors: about 15% less. 28 floors: about the same, because the monster limit of 70 is nearly reached.
- A faster clock (16 eggs, every 12 seconds): no better.
- The pool of the creeper farm with snow golems: creepers waited in it too long, about 6,500 per hour instead of 6,800 and more in short runs.

## Materials

In the file [`gunpowder-farm_16000-gunpowder-per-hour_very-hard`](../gunpowder-farm_16000-gunpowder-per-hour_very-hard.litematic):

| Item | Number | Stacks |
|---|---|---|
| cobblestone | 13,191 | 206.1 |
| jungle trapdoor | 7,592 | 118.6 |
| jungle fence gate | 1,344 | 21.0 |
| cobblestone slab | 1,259 | 19.7 |
| cobblestone wall | 592 | 9.3 |
| dispenser | 195 | 3.0 |
| observer | 192 | 3.0 |
| scaffolding | 147 | 2.3 |
| redstone dust | 78 | 1.2 |
| hopper | 35 | |
| glass | 19 | |
| chest | 12 | |
| repeater | 9 | |
| comparator | 8 | |
| water bucket | 7 | |
| torch | 4 | |
| cake, piston, shulker box, jungle planks, jungle sign, white carpet | 3 each | |
| sticky piston | 2 | |
| redstone block | 1 | |

One floor alone, you need 24: 484 cobblestone, 316 trapdoors (280 as ceiling, 36 on the floor), 56 fence gates, 24 cobblestone walls, 8 dispensers, 8 observers.

Not in the file:

| Item | Number | For |
|---|---|---|
| water bucket | 192 | one in each dispenser of the floors |
| eggs, snowballs or signs | 22 | clock, all of one kind |
| empty shulker box | up to 162 | supply for the storage, about 10 per hour |
| scaffolding | 2 columns from the sea floor up to Y 129 | way up |
| torches | about 100 | light while you build, removed at the end |
| sword | 1 | Looting III, Sweeping Edge III, Sharpness V |
| food | | hitting without a break makes you hungry |

What the larger items need:
- Trapdoors and fence gates: about 28,200 planks, that is 7,040 logs. Any wood works, bamboo too.
- Water buckets: 597 iron ingots for all 199.
- Dispensers: 195 bows and 195 redstone dust. Observers: 192 quartz and 384 redstone dust.
- Cobblestone for walls, slabs, dispensers and observers on top: about 3,740. The [stone farm](cobblestone-stone-farm.md) makes all of it in about two hours.
