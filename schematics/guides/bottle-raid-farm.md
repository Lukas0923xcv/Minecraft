# Raid farm for ominous bottles

You drink an ominous bottle, the raiders appear on a small platform, two pistons push them off, they fall 25 blocks and keep 2 to 4 health. You finish them through a gap with a Looting sword. Emeralds and redstone go into their own double chests, the rest into five double chests. When those five are full, the rest burns in a lava cauldron.

Size 11 x 12 blocks, 42 high, 421 blocks. One player who clicks, 2 villagers. Building effort: 3 of 5.

## Rate (Hard, 26.3, measured locally)

Average of 33 raids in the chests, with Sharpness V, Looting III and Sweeping Edge III on netherite:

| | per hour | per raid |
|---|---|---|
| raids | about 17 | |
| emeralds | about 1,220 | 73 |
| redstone | about 840 | 50 |
| totems of undying | about 130 | 8 |
| saddles | about 110 | 6 |

The [big raid farm](big-raid-farm.md) gives about 760 emeralds and 700 redstone and needs 584 blocks.

## Which bottle does what

| Bottle | Effect on this farm |
|---|---|
| I | 7 waves instead of 8, about 900 emeralds per hour. Drink a second bottle I after the first wave: then the 8th wave comes too, about 1,150 per hour |
| II, III, IV | 8 waves, full rate. All three give the same number of raiders |
| V | 8 waves, but the next raid starts 30 seconds later, about 15 raids per hour |

Drink II, III and IV one at a time, only after "Victory" is on the bar. During a raid they are wasted. After a raid with V you can drink the next one at any time, it waits. The farm gives almost no bottles back, because all captains die inside the raid.

## Where to build

There are two good places. Layer 0 is the lowest layer of the file.

- Ocean: at least 105 blocks of open water on all sides, without islands, ice or lily pads. Put layer 0 right above the water.
- Land: layer 0 at least 80 blocks above the highest ground or building within 105 blocks. Otherwise the raid can appear on the ground. Layer 0 can be at Y 277 at most.

Keep 100 blocks away from other villagers. Put a lightning rod about 8 blocks beside the farm, because lightning near villagers turns them into witches.

## Building order

Keep the directions of the file (comparators of the filters point west, emerald chest east).

1. A scaffolding column directly east of the villager room, in its middle row, up to layer 41. It is not in the file and is removed at the end.
2. Storage, layers 0 to 11: chests, then hoppers, then the redstone. Sneak to place hoppers on chests. Follow the directions of the hoppers exactly. The filter hoppers (second layer under the floor, beside the comparators) point west.
3. Fill the two filter hoppers before anything else gets in. Northern one (beside the emerald chest): 18 emeralds in the first slot and 1 cobblestone in each of the other four. Southern one: the same with 18 redstone.
4. Put a lava bucket into the cauldron.
5. The floor of 12 hoppers and the player's place, layers 10 to 13. The gap stays open.
6. The tube, layers 12 to 40, with scaffolding inside it. Every second layer is only one block per wall. The top part is glass. Use glass and slabs exactly where the file has them, raids can't appear on them.
7. The villager room, layers 20 to 23, without its east wall and its roof.
8. Villagers: both into one boat beside the column, a lead on the boat (click the edge of the boat, left or right of the villagers), climb up with the lead. Build a bridge of 4 blocks from the column to the west over the room, on layer 26. Walk to its end and wait 3 seconds, the boat slides into the room. Close the east wall, break the boat, close the roof, remove the bridge. Green sparkles show that both took a fletching table.
9. The platform of 2 cobblestone, the pistons, the glass around them and the clock, layers 36 to 41. The clock starts by itself. Nothing else may stand on the platform.
10. Take the column and the scaffolding in the tube away.

## Using it

1. Climb the scaffolding to the player's place. Sword in the main hand, bottles in the other hand. Difficulty Hard. Wear armour.
2. Look at cobblestone and drink. A click on a hopper opens it instead. The first wave comes after about 45 seconds.
3. Hit the raiders through the gap with a full sword charge, one hit about every 0.65 seconds. Walk along the gap to reach everyone. Small ones first, ravagers last. An evoker that lives longer than a second calls vexes.
4. After "Victory" drink the next bottle.
5. All seven double chests can be opened from the scaffolding.

The emerald chest is full after about 3 hours, the redstone chest after about 4. What no longer fits goes on to the rest chests. Those fill in roughly 45 minutes (calculated), because totems, saddles, axes and crossbows don't stack. Take the totems out before that, or they burn.

## Tested and not tested

Local 26.3 server with Carpet, a fake player that drank real bottles and clicked:
- 57 raids with this clock, none stopped early. By calculation about 1 in 100 does. With the clock of the [big raid farm](big-raid-farm.md) 2 of 37 did. Drink the next bottle then.
- The final file: 14 raids, over an ocean, over land with the mod VMP, and with full rest chests. Full health, no vexes.
- 440 ravagers in 72 more raids, half of them with VMP: none got stuck on top.
- Sorting: no wrong item in a filter chest, nothing burned while there was room, works with full chests and after a restart.
- The boat with two villagers into the room, on flat ground.
- Bottles I, II and V with an almost identical earlier version.

Not tested: a real player's aim (expect a bit less), the building by hand, Normal and Easy, and servers with speed mods.

A few items per raid fly to the player or fall beside the farm.

## Materials

In the Litematica file:

| Item | Number |
|---|---|
| cobblestone | 275 (4.3 stacks) |
| glass | 44 |
| hopper | 25 |
| cobblestone slab | 18 |
| chest | 14 |
| redstone | 12 |
| scaffolding | 11 |
| repeater | 5 |
| cobblestone wall | 4 |
| comparator | 3 |
| redstone torch | 3 |
| piston | 2 |
| fletching table | 2 |
| dropper | 1 |
| observer | 1 |
| cauldron | 1 |

The 25 hoppers take 125 iron ingots and 25 chests, the cauldron 7 iron ingots.

Not in the file:

| Item | Number | For |
|---|---|---|
| lava bucket | 1 | cauldron |
| emerald | 18 | emerald filter |
| redstone | 18 | redstone filter |
| cobblestone | 8 + 4 | filters, bridge for the boat |
| villager | 2 | without a job |
| boat, lead | 1 each | bringing the villagers up, take 2 |
| scaffolding | about 70 over water, about 150 over land | building, you get it back |
| lightning rod | 1 | 8 blocks beside the farm |
| sword with Looting III, Sweeping Edge III, Sharpness V | 1 | netherite was tested |
