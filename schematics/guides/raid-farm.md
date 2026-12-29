# Raid farm

You stand in a small glass cell 108 blocks up and drink an ominous bottle. Every wave of the raid appears on a platform of 3 blocks next to you. Three pistons push the raiders off, they fall and die on hoppers at the ground. No clicking, no fighting. You drink one bottle per raid, about every 3 minutes.

Size 15 x 113 x 7 blocks (113 high), 355 blocks, 109 of them scaffolding. One player, 2 villagers. Building effort: 3 of 5. Little to place, but the work at the top is high up.

## Rate (26.3, measured locally, in the chests)

| Per hour | Hard | Normal |
|---|---|---|
| raids | 19 | 24 |
| totems of undying | about 125 | about 48 |
| redstone | about 790 | about 590 |
| saddles | about 125 | about 80 |
| ominous bottles | about 12 | about 19 |

Also some glowstone dust, gunpowder, sugar, sticks, glass bottles, spider eyes and banners. Hard gives 8 totems per raid, Normal 2. About a fifth of them land beside the hoppers. On Easy there are no totems.

There are no emeralds. Raiders only drop them when a player kills them, and here the fall does it. The [trading hall](villager-trading-hall.md) is the easier source.

## Ominous bottles

Each raid uses one. They come from raid captains: the pillager with the banner on its head, in patrols and at pillager outposts. Collect 10 to 20 before you start.

The farm gives some back, but on Hard only about 6 per 10 raids, on Normal about 8 per 10. If you run short, set the difficulty to Easy for a few raids. It gave about 2 bottles per raid in the test. Use bottles of level II or higher where you can. With level I the last wave is missing, and on Hard that costs 3 of the 8 totems.

## Where to build

- Flat land or water. No ground or building within 105 blocks may be more than 9 blocks higher than the hopper layer, or the raid appears there. 9 was fine in the test, 10 failed.
- At least 100 blocks from villages, trading halls and other places with villagers.
- The hoppers go directly on the ground.
- Not on Peaceful.

## Building order

1. The scaffolding, from the ground up, and 4 pieces more than the file shows.
2. At the top, only the villager room: glass floor, the plank wall with the two fletching tables, the two short glass walls. Leave the wall towards the scaffolding and the roof open.
3. A bridge of 6 planks from the top of the scaffolding over the room, one block wide, away from the scaffolding.
4. On the ground, let both villagers into one boat next to the scaffolding. Put a lead on the boat. Aim at the edge of the boat, left or right of the villagers. A click on a villager doesn't put the lead on. Climb up with the lead in your hand, and the boat follows 6 blocks below you.
5. Walk to the end of the bridge and wait 3 seconds. The boat slides into the room. Close the open wall with glass, then break the boat. Both villagers take a fletching table by themselves within seconds. Two green sparkles mean it worked.
6. Close the roof, remove the bridge and the 4 extra pieces of scaffolding.
7. The rest of the top. The redstone torch comes last, it starts the pistons. To stop them, break the torch.
8. The hoppers. All point to the chests. Start each row at its chest and click on the hopper before it while sneaking.
9. Torches on the ground around the farm, so that you can empty the chests safely at night.

Put a lightning rod on the ground about 8 blocks beside the farm, under open sky. A strike near the villagers turns them into witches (known game rule). A rod on the ground also draws strikes high above it: in a test with a roof 109 blocks up, 13 bolts hit the roof in an hour of thunderstorm without a rod and none with it.

Leave the three platform blocks without anything on top. Use glass and bottom slabs exactly as in the file, because raids can't appear on them.

## Using it

1. Climb into the glass cell on top of the scaffolding and drink a bottle. The first wave comes after about 45 seconds.
2. Wait until the bar at the top says "Victory", then drink the next one. If you drink earlier, the bottle is wasted.
3. Empty the chests after 7 raids at the latest (about 20 minutes). The middle rows fill first, because totems and saddles don't stack. When a chest is full, that row's items are lost after 5 minutes, but the farm keeps running.

## Tested and not tested

Tested on a local 26.3 server with Carpet, with a fake player that drank real bottles, and skipped time:
- Hard: 22 raids with all 8 waves, no failure, one run of 15 raids over more than two Minecraft days. Normal: 5 raids.
- Night with monsters around, server restart in the middle of a raid, full chests and emptying them.
- The boat with two villagers on a lead, up the scaffolding and into the room. The lead was tied by command there. In a later test for the [big raid farm](big-raid-farm.md), 112 blocks high, the player put it on by a click.
- Hills 9 and 10 blocks above the hopper layer.
- The player stayed at full health. Under 1 ms per tick for the test server in most runs.

Not tested: building by a real player, getting bottles from captains outside the farm, and servers with speed mods.

With one villager the raid sometimes ended early, because a villager can lose its job for a second and then there is no village. So keep both.

## Materials

In the Litematica file:

| Item | Number | Stacks |
|---|---|---|
| glass | 135 | 2.1 |
| scaffolding | 109 | 1.7 |
| hopper | 63 | 1.0 |
| jungle planks | 15 |  |
| chest | 14 |  |
| jungle slab | 5 |  |
| redstone | 5 |  |
| piston | 3 |  |
| repeater | 2 |  |
| fletching table | 2 |  |
| observer | 1 |  |
| redstone torch | 1 |  |

The hoppers take 315 iron ingots and 63 chests (126 logs). The scaffolding takes 114 bamboo and 19 string.

Not in the file:

| Item | Number | For |
|---|---|---|
| villager | 2 | without a job, for example from the [villager breeder](villager-breeder.md) |
| boat | 1 | carries both villagers, take 2 |
| lead | 1 | pulls the boat, take 2 |
| scaffolding | 4 | only while you bring the villagers up |
| any planks | 6 | bridge above the villager room, removed later |
| ominous bottle | 1 per raid | see the how-to |
| torch | about 20 | ground around the chests |

Also 1 lightning rod (3 copper ingots), it is not in the Litematica file.
