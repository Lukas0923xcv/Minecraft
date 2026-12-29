# Big raid farm with emeralds

The big version of the [raid farm](raid-farm.md). The raiders fall 25 blocks onto a small ledge of hoppers and have 2 to 4 health left. You stand beside it and finish them with a Looting sword through a gap. That gives emeralds, which the [raid farm](raid-farm.md) can't do. Totems, emeralds and saddles go into chests next to you.

Size 13 x 150 x 8 blocks (150 high), 701 blocks, 150 of them scaffolding and 431 glass. One player who clicks, 2 villagers. Building effort: 3 to 4 of 5. The parts are simple, but most of the work is 105 to 150 blocks up.

## Rate (26.3, measured locally, in the chests)

| Per hour | Hard | Normal | The [raid farm](raid-farm.md) on Hard |
|---|---|---|---|
| raids | 16 to 17 | 21 | 19 |
| emeralds | about 860 (790 to 1,020) | about 450 | 0 |
| totems of undying | about 125 | about 36 | about 125 |
| saddles | about 105 | about 70 | about 125 |
| redstone | about 660 | about 430 | about 790 |
| ominous bottles | about 6 | about 21 | about 12 |

Also glowstone dust, gunpowder, sugar, sticks, glass bottles, spider eyes, crossbows and banners. The Hard rates come from 18 raids with a sword with Sharpness V, Looting III and Sweeping Edge III. Without Sharpness it was about 690 emeralds per hour in 2 raids.

Build the [raid farm](raid-farm.md) if you only want totems without clicking. Build this one if you also want the emeralds.

## Ominous bottles

Each raid uses one. Use level II or higher, with level I the last wave is missing.

- Hard gives back about 4 per 10 raids.
- Normal gives back about 11 per 10 raids, so it runs by itself.
- Easy gives about 23 per 10 raids and no totems or emeralds. About 5 raids on Easy pay for 10 on Hard.

Bottles drop only when a raid captain (the one with the banner) dies far below. That is what the lever is for.

## Where to build

- Flat land or water. No ground or building within 105 blocks may be more than 7 blocks higher than the hopper layer, or the raid appears there. This limit is calculated from the game code. The [raid farm](raid-farm.md) confirmed the same rule in a test.
- At least 100 blocks from villages, trading halls and other places with villagers.
- The lowest hoppers go directly on the ground. The top must stay below the height limit, so the ground hoppers can be at Y 170 at most.
- Not on Peaceful.

## Building order

Heights are counted from the ground hoppers (layer 0).

1. The scaffolding up to layer 111.
2. The villager room (layers 105 to 109): glass floor, the plank wall with the two fletching tables, the two short glass walls. Leave the wall towards the scaffolding and the roof open.
3. A bridge of 6 planks from the top of the scaffolding over the room, one block wide.
4. On the ground, let both villagers into one boat next to the scaffolding. Put a lead on the boat. Aim at the edge of the boat, left or right of the villagers. A click on a villager doesn't put the lead on. Then climb up with the lead in your hand. The boat follows 6 blocks below you.
5. Walk to the end of the bridge and wait 3 seconds. The boat slides into the room. Close the open wall with glass, then break the boat. Both villagers take a fletching table, green sparkles show it.
6. Close the roof, remove the bridge, build the scaffolding up to layer 149.
7. The player's room, the hopper ledge and the three double chests (layers 116 to 123). Hoppers on the ledge point to the top chest. Place the hoppers between the chests while sneaking, pointing down.
8. The four pistons above the gap, planks behind them, redstone on top, lever.
9. The glass tube, 2 x 4 inside, up to layer 145.
10. The top: platform of 2 planks, 2 pistons, the clock, glass walls up to layer 149. The walls must be this high, or ravagers climb out. The redstone torch comes last, it starts the pistons.
11. The hoppers and chests on the ground. All hoppers point to the chests. Torches around them, but not on them.

Put a lightning rod on the ground about 8 blocks beside the farm, under open sky. A strike near the villagers turns them into witches (known game rule). A rod on the ground also draws strikes high above it: in a test with a roof 109 blocks up, 13 bolts hit the roof in an hour of thunderstorm without a rod and none with it. The top of this farm is higher than the rod reaches, but the villagers are not.

Use glass and bottom slabs exactly as in the file, because raids can't appear on them. Nothing may stand on the two platform planks.

## Using it

1. Go into the player's room, sword in the main hand, bottles in the other hand. Close the door. Drink. The first wave comes after about 45 seconds.
2. Waves 1 and 3: don't hit. When the raiders have landed, switch the lever on, wait a second, switch it off. They fall to the ground and a captain drops its bottle. In wave 3 a ravager stays on the ledge, kill it with the sword.
3. All other waves: hit the raiders at their feet through the gap, with a full sword charge (one hit every 0.65 seconds). Walk along the gap to reach everyone. Hit the small ones first and the ravagers last, because evokers that live too long call vexes. A wave takes 2 to 10 seconds.
4. After wave 8 (6 on Normal, 4 on Easy) wait for "Victory" on the bar, then drink the next bottle. If you drink earlier, it is wasted.
5. Empty the upper chests after 8 raids at the latest (about 30 minutes). The slab path below the room leads to them. Bottles, a few totems and what fell off the ledge are in the chests on the ground, empty them at the same time.

If you have enough bottles, you can leave the lever alone and hit every wave.

## Tested and not tested

Tested on a local 26.3 server with Carpet, with a fake player that drank real bottles, walked along the gap and clicked:
- Hard: 18 raids with this version for the rate, none failed. 12 of them with monsters on the ground, 6 in constant night and 6 over whole days. One more run was miscounted because the test script took a wild witch for a raider, its rate isn't used.
- Normal: 7 raids. Easy: 9 raids with the lever in every wave.
- The player stayed at full health in all of them, also in 2 raids without armour. No evoker called a vex. Wear armour anyway.
- Server restart in the middle of a raid, full chests and emptying them.
- The lever, the door and opening the three upper chests by the player's hand.
- The boat with two villagers at the real height, with the finished room and scaffolding: the player put the lead on by a click, climbed 112 blocks in 40 seconds and walked over the bridge. The boat slid into the room, and both villagers took a fletching table, unhurt. This was one run by day without monsters.

Not tested:
- Building by a real player and a real player's aim. The fake player always aimed at the nearest raider, so expect a bit less.
- Servers with speed mods.

## Materials

In the Litematica file:

| Item | Number | Stacks |
|---|---|---|
| glass | 431 | 6.7 |
| scaffolding | 150 | 2.3 |
| hopper | 48 | 0.8 |
| jungle planks | 20 |  |
| jungle slab | 16 |  |
| chest | 12 |  |
| redstone | 9 |  |
| piston | 6 |  |
| fletching table | 2 |  |
| repeater | 2 |  |
| jungle door | 1 |  |
| lever | 1 |  |
| redstone torch | 1 |  |
| observer | 1 |  |

The 48 hoppers take 240 iron ingots and 48 chests. The scaffolding takes 150 bamboo and 25 string.

Not in the file:

| Item | Number | For |
|---|---|---|
| villager | 2 | without a job, for example from the [villager breeder](villager-breeder.md) |
| boat | 1 | carries both villagers, take 2 |
| lead | 1 | pulls the boat, take 2 |
| any planks | 6 | bridge above the villager room, removed later |
| sword with Looting III and Sweeping Edge III | 1 | netherite was tested |
| ominous bottle | 1 per raid | level II or higher, see the how-to |
| torch | about 20 | ground around the hoppers |

Also 1 lightning rod (3 copper ingots), it is not in the Litematica file.
