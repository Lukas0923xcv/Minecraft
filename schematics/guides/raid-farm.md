# Raid farm

You stand in a small glass cell 108 blocks up and drink an ominous bottle. Every wave of the raid appears on a platform of 2 blocks next to you. Two pistons push the raiders off, they fall and die on hoppers at the ground. No clicking, no fighting. You drink one bottle per raid, about every 3 minutes.

Size 14 x 113 x 7 blocks (113 high), 296 blocks, 109 of them scaffolding. One player, 2 villagers. Building effort: 3 of 5. Little to place, but the work at the top is high up.

## Rate (26.3, measured locally, in the chests)

| Per hour | Hard | Normal (older version) |
|---|---|---|
| raids | 19 to 20 | 24 |
| totems of undying | about 140 | about 48 |
| redstone | about 780 | about 590 |
| saddles | about 125 | about 80 |
| ominous bottles | about 10 | about 19 |

Also some glowstone dust, gunpowder, sugar, sticks, glass bottles, spider eyes and banners. Hard gives 8 totems per raid, Normal 2. About one in seven lands beside the hoppers. On Easy there are no totems.

There are no emeralds. Raiders only drop them when a player kills them, and here the fall does it. The [trading hall](villager-trading-hall.md) is the easier source.

## Ominous bottles

Each raid uses one. They come from raid captains: the pillager with the banner on its head, in patrols and at pillager outposts. Collect 10 to 20 before you start.

The farm gives some back, but on Hard only about 5 per 10 raids, on Normal about 8 per 10. If you run short, set the difficulty to Easy for a few raids. It gave about 2 bottles per raid in the test. Use bottles of level II or higher where you can. With level I the last wave is missing, and on Hard that costs 3 of the 8 totems.

## What changed on 31.12.2026

- Platform of 2 blocks with 2 pistons instead of 3.
- A glass wall on the east side under and beside the pistons, so fewer raiders drift past the hoppers. That made a smaller floor possible: 48 hoppers instead of 63.
- The shaft is narrower, the villager room is 2 high and made of glass.
- The clock has 1 observer and 1 repeater, no torch, and stands on glass.

A farm built from the older file can stay as it is.

## Where to build

- Flat land or water. No ground or building within 105 blocks may be more than 9 blocks higher than the hopper layer, or the raid appears there. 9 was fine in the test, 10 failed.
- At least 100 blocks from villages, trading halls and other places with villagers.
- The hoppers go directly on the ground.
- Not on Peaceful.

## Building order

1. The scaffolding, from the ground up, and 5 pieces more than the file shows.
2. At the top, only the villager room: glass floor, the two fletching tables in the wall towards the platform, the glass walls. Leave the wall towards the scaffolding and the roof open.
3. A bridge of 6 planks from the top of the scaffolding over the room, one block wide, away from the scaffolding.
4. On the ground, let both villagers into one boat next to the scaffolding. Put a lead on the boat. Aim at the edge of the boat, left or right of the villagers. A click on a villager doesn't put the lead on. Climb up with the lead in your hand, and the boat follows 6 blocks below you.
5. Walk to the end of the bridge and wait 3 seconds. The boat slides into the room. Close the open wall with glass, then break the boat. Both villagers take a fletching table by themselves within seconds. Two green sparkles mean it worked.
6. Close the roof, remove the bridge and the 5 extra pieces of scaffolding.
7. The rest of the top: shaft, platform, pistons, then the clock (observer, repeater on 4, 5 redstone, on glass). Place the redstone in front of the observer's face last, that starts it. To stop the pistons, break the same redstone. They push about twice a second. Don't replace it with a faster clock: two observers facing each other pushed so often that raids ended early.
8. The hoppers. All point to the chests. Start each row at its chest and click on the hopper before it while sneaking.
9. Torches on the ground around the farm, so that you can empty the chests safely at night.

Put a lightning rod on the ground about 8 blocks beside the farm, under open sky. A strike near the villagers turns them into witches (known game rule). A rod on the ground also draws strikes high above it: in a test with a roof 109 blocks up, 13 bolts hit the roof in an hour of thunderstorm without a rod and none with it.

Leave the two platform blocks without anything on top. Use glass and bottom slabs exactly as in the file, because raids can't appear on them.

## Using it

1. Climb into the glass cell on top of the scaffolding and drink a bottle. The first wave comes after about 45 seconds.
2. Wait until the bar at the top says "Victory", then drink the next one. If you drink earlier, the bottle is wasted.
3. Empty the chests after 7 raids at the latest (about 20 minutes). The middle rows fill first, because totems and saddles don't stack. When a chest is full, that row's items are lost after 5 minutes, but the farm keeps running.

## Tested and not tested

The version of 31.12.2026, on a local 26.3 server with Carpet, with a fake player that drank real bottles, and skipped time:
- Hard: 34 raids with all 8 waves, none failed: 244 totems, 141 per hour. The old version gave 145 per hour in 29 raids on the same day, 1 of them failed. The saddles and the redstone were the same as before within a few percent.
- With VMP on Easy: 160 raids with 308 ravagers. None got stuck, 2 raids ended early.
- The boat with two villagers on a lead, up the scaffolding and into the lower room. The player put the lead on by a click.
- Not run on a real server, and Normal was not repeated.

The version of 29.12.2026:
- Hard: 22 raids with all 8 waves, no failure, one run of 15 raids over more than two Minecraft days. Normal: 5 raids.
- Night with monsters around, server restart in the middle of a raid, full chests and emptying them.
- The boat with two villagers on a lead, up the scaffolding and into the room. The lead was tied by command there. In a later test for the [big raid farm](big-raid-farm.md), 112 blocks high, the player put it on by a click.
- Hills 9 and 10 blocks above the hopper layer.
- The player stayed at full health. Under 1 ms per tick for the test server in most runs.

The mod VMP lets ravagers escape from the platform of the [big raid farm](big-raid-farm.md) if it is built without its 4 extra glass blocks. This farm doesn't have the fault: 28 raids with VMP on Easy and Hard with 83 ravagers, none got stuck.

On a real server with speed mods, 30.12.2026: 5 raids in 10 minutes, the same as locally, no ravager stuck (Easy, so no totems).

Not tested: building by a real player, getting bottles from captains outside the farm.

Rarely a raid ends early (2 of the 160 Easy raids above, 1 of 29 with the old version, 2 of 43 with a trial version that had the same clock but no east wall). By the game's code a wave gets only 4 tries, a few ticks apart, to find a free block on the platform. Drink the next bottle when it happens.

With one villager the raid ended early more often, because a villager can lose its job for a second and then there is no village. So keep both.

## Materials

In the Litematica file:

| Item | Number | Stacks |
|---|---|---|
| scaffolding | 109 | 1.7 |
| glass | 109 | 1.7 |
| hopper | 48 | 0.8 |
| chest | 12 |  |
| redstone | 5 |  |
| jungle planks | 4 |  |
| jungle slab | 3 |  |
| fletching table | 2 |  |
| piston | 2 |  |
| observer | 1 |  |
| repeater | 1 |  |

The hoppers take 240 iron ingots and 48 chests (96 logs). The scaffolding takes 114 bamboo and 19 string.

Not in the file:

| Item | Number | For |
|---|---|---|
| villager | 2 | without a job, for example from the [villager breeder](villager-breeder.md) |
| boat | 1 | carries both villagers, take 2 |
| lead | 1 | pulls the boat, take 2 |
| scaffolding | 5 | only while you bring the villagers up |
| any planks | 6 | bridge above the villager room, removed later |
| ominous bottle | 1 per raid | see the how-to |
| torch | about 20 | ground around the chests |

Also 1 lightning rod (3 copper ingots), it is not in the Litematica file.
