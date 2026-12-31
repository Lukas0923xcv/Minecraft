# Creeper farm

30 floors with one snow golem each. No cats. The design follows Abfielder's 32k creeper farm.

Size 24 x 140 x 19 blocks. One player, who hits at the bottom.

Above an ocean it makes about 14,000 gunpowder per hour. That is calculated: the version before it made 14,200 to 15,400 there, and this one killed 95% as many creepers in the same flat test world.

| File | What it is |
|---|---|
| [`creeper-farm_14000-gunpowder-per-hour_medium`](../creeper-farm_14000-gunpowder-per-hour_medium.litematic) | the whole farm with jungle trapdoors |
| [`creeper-farm-one-floor`](../parts/creeper-farm-one-floor.litematic) | one floor of it, you need 30 |
| [`creeper-farm-bamboo-trapdoors`](../parts/creeper-farm-bamboo-trapdoors.litematic) | the whole farm with bamboo trapdoors |
| [`creeper-farm-bamboo-trapdoors-one-floor`](../parts/creeper-farm-bamboo-trapdoors-one-floor.litematic) | one floor of that |

## What changed on 31.12.2026

Version 2 was here before. Version 3 needs a third less cobblestone.

| Block | Version 2 | Version 3 |
|---|---|---|
| Cobblestone | 14,844 | 6,744 |
| Cobblestone slab | 920 | 7,013 |
| Cobblestone altogether, slabs included | 15,304 | 10,251 |
| Trapdoor | 7,656 | 6,960 |
| White carpet | 927 | 843 |
| Glass | 267 | 243 |
| Snow golem | 33 | 30 |

- 30 floors instead of 33.
- The floors are top slabs. The outer ring of each floor stays full cobblestone, or daylight gets in.
- The outer corner blocks of the walls are left out. They touch no room.

Layers 0 to 48 (storage, killing room, pool, tube) are the same as in version 2. The floors have the same shape, so if you already built some floors of version 2, go on with version 3 on top and stop at 30 floors.

## How it works

Creepers spawn on 30 floors. In the middle of each floor sits one snow golem in a glass cell. It throws snowballs, the creeper gets angry, walks towards it over open trapdoors and falls down the shaft into a pool. The water carries it to the player at the bottom, who kills it. The tower itself has no water, no redstone and no cats.

## Where to build it

- Not in a desert, savanna, badlands or the Nether. Snow golems melt there.
- Lower is better, because the game picks spawn heights between the bottom of the world and the highest block.
- Light up the ground under and around the farm, and caves nearby. Every other mob takes a place from a creeper.

## On an ocean

Place the file so that its lowest layer is at y 130, about 67 blocks above the water. You stand at y 155, the roof is at y 269. Stay about 150 blocks away from land. Leave out the six torches, no mobs spawn on water.

Mobs spawn up to 128 blocks away from the player. At sea level that includes the caves below the sea floor, and they fill the mob limit. Tested in generated worlds at night, 5 to 6 minutes each, gunpowder per hour:

| Lowest layer at | Ocean | Deep ocean |
|---|---|---|
| y 63 (sea level) | 2,290 | 800 |
| y 100 | 3,744 | not tested |
| y 115 | 13,320 | 13,464 |
| y 130 | 15,420 | 14,232 and 14,184 (two worlds) |
| y 166 | 13,332 | 12,000 |

These numbers are from version 2. Version 3 was not tested above an ocean, expect about 5% less.

The flat test world gave 17,100 to 19,600. On land without lighting anything up it was 500 at ground level (y 114) and 1,100 at y 166.

## Order

1. Killing room and storage, the bottom 31 layers of the file (0 to 30). See "Storage" below.
2. Pool at layer 30: place only the 9 source blocks from the file, 7 along the far wall and one on each side. The rest flows by itself.
3. The dark tube up to the first floor.
4. The floors. One floor is 3 layers, stacked 30 times, see the one floor files above.
5. The roof. Without it daylight falls down the shaft and nothing spawns.

Water goes only into the pool.

## One floor

- First layer: slabs in the upper half of the block, a ring of full cobblestone under the walls, two rings of open trapdoors around the glass. The outer ring hangs on the floor's edge, the inner ring on the glass. All of them are open.
- Second layer: walls and carpets. The carpets keep spiders away, so copy their places exactly.
- Third layer: closed trapdoors as the ceiling, so only creepers fit (none above the carpets, nothing spawns there), and one more ring of open trapdoors on the inner side.
- Golem: put two snow blocks and a carved pumpkin on top of each other in the 1x1 hole in the middle, pumpkin last. Then close the hole with the bottom slab, which is also the floor of the next golem's cell.

## Storage

Three identical shulker box fillers, one for each of the three hoppers in the killing room. There are no item filters.

A filler swaps its box when the box holds 1,604 gunpowder (25 of 27 slots). The two free slots are there so that a bit of rotten flesh doesn't stop the filler.

Fill these by hand:

- The chest at the top of each filler (layer 23): empty shulker boxes. It holds 54, about 14 hours. They run down into the dispenser by themselves.
- One empty shulker box in the gap under each piston (layer 21). Place it before the first gunpowder arrives.

When building:

- The cake must stay whole. Don't click it with an empty food bar.
- Hoppers: sneak while placing and check their direction in Litematica.
- All six repeaters are set to 4 (three clicks). Comparators stay in the normal mode, front torch off.
- Build every full block around the gap below the box (layers 20 and 21). They keep the box from slipping out sideways.
- The two chests next to a block above them have a slab there, so they open.
- The full boxes arrive in the chests at layer 19. Each filler has room for 54 of them. Empty them in time, or the filler stops.
- The scaffolding goes from the ground past the fillers up into the killing room.
- Place the six torches on the ground, except on an ocean. Without them, mobs gather under the farm.

If a filler ever stops, open its box on layer 21 and take out everything that isn't gunpowder. One kind of other item per box is fine. Two kinds in the same box can stop it. Eating one slice of its cake makes room for more kinds, and the boxes then leave with 1,356 gunpowder.

## Player

Stand in the killing room at x 7.7, layer 25, z 9.5 in the file, look east and 22 degrees down, hit every 13 ticks. Tested with a netherite sword: Sharpness V, Sweeping Edge III, Looting III.

Bring food. Hitting without a break empties the food bar in under 10 minutes. The test player took no damage from creepers, only from hunger.

## Materials

| Item | Number | Note |
|---|---|---|
| Cobblestone | 6,744 | 106 stacks |
| Cobblestone slab | 7,013 | 3,507 cobblestone |
| Bamboo or jungle trapdoor | 6,960 | 20,880 planks |
| White carpet | 843 | 562 white wool |
| Glass | 243 | |
| Snow block | 60 | 240 snowballs |
| Carved pumpkin | 30 | |
| Hopper | 33 | |
| Scaffolding | 25 | |
| Chest | 12 | |
| Torch | 10 | |
| Water bucket | 9 | |
| Redstone dust | 12 | |
| Jungle sign | 3 | |
| Comparator, repeater | 6 each | |
| Dispenser, piston, cake, jungle planks | 3 each | |
| Empty shulker box | 3, plus the supply | any colour |

The trapdoors can be any wood, the cobblestone any full block that lets no light through. Don't put glass into the outer walls: daylight would stop the spawning.

## Results (31.12.2026, local copy, flat plains world, player with Looting III)

| Version | Creepers killed per hour | Gunpowder per hour |
|---|---|---|
| Version 2, four runs of 8 to 10 minutes | 7,185, 7,404, 7,566, 7,710 | 17,900 (the 7,404 run) |
| Version 3, five runs of 8 to 10 minutes | 6,936, 7,050, 7,080, 7,080, 7,275 | 17,000 and 17,900 (the first two) |

That is 95% of the kills. 28 floors gave 88%, so 30 is the lowest I tested that stays above 90%.

On a real server with speed mods, 31.12.2026, version 3 made 18,300 gunpowder per hour in 12 minutes, also on a flat world. An ocean gives less, see above.

Not tested: version 3 above an ocean, and a build by hand. The storage is the same as in version 2. There it swapped 1,774 boxes in a test without losing one.
