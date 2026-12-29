# Creeper farm without cats

Minecraft 26.3, 24 x 149 x 19 blocks. After Abfielder's 32k farm, with the storage from the same file.

## How it works

Creepers spawn on 33 floors. In the middle of each floor sits one snow golem in a glass cell. It throws snowballs, the creeper gets angry, walks towards it over open trapdoors and falls down the shaft into a pool. The water carries it to the player at the bottom, who kills it. The tower itself has no water, no redstone and no cats.

## Where to build it

- Not in a desert, savanna, badlands or the Nether. Snow golems melt there. On the test server (a desert world) the farm area was changed to plains.
- Lower is better, because the game picks spawn heights between the bottom of the world and the highest block.
- Light up the ground under and around the farm, and caves nearby. Every other mob takes a place from a creeper.

## Order

1. Killing room and storage, the bottom 33 layers of the file (0 to 32). Fill the filter hoppers as in the file. Put 9 stacks of gunpowder into each of the three droppers at layer 20 before you fill the filter hoppers.
2. Pool at layer 30: place only the source blocks from the file, at the far wall and one on each side. The rest flows by itself.
3. The dark tube up to the first floor.
4. The floors. One floor is 3 layers, stacked 33 times (`creeper-farm-no-cats-one-floor.litematic`).
5. The roof. Without it daylight falls down the shaft and nothing spawns.

Water goes only into the pool.

## One floor

- First layer: floor, two rings of open trapdoors around the glass. The outer ring hangs on the floor's edge, the inner ring on the glass. All of them are open.
- Second layer: walls and carpets. The carpets keep spiders away, so copy their places exactly.
- Third layer: closed trapdoors as the ceiling, so only creepers fit, and one more ring of open trapdoors on the inner side.
- Golem: put two snow blocks and a carved pumpkin on top of each other in the 1x1 hole in the middle, pumpkin last. Then close the hole with the bottom slab, which is also the floor of the next golem's cell.

## Player

Stand in the killing room at x 7.7, layer 25, z 9.5 in the file, look east and 22 degrees down, hit every 13 ticks. Tested with a netherite sword: Sharpness V, Sweeping Edge III, Looting III.

Bring food. Hitting without a break empties the food bar in under 10 minutes. The test player took no damage from creepers, only from hunger.

## Results (29.12.2026)

| Test | Gunpowder per hour |
|---|---|
| Load Balancing, 10 minutes, 20 TPS, 2.3 ms per tick | 18,280 |
| Original with cats, same server, 10 minutes | 32,500, of which its storage takes at most 27,000 |
| Local copy, 5 minutes | 20,625 |
| Original, same local copy | 29,850 |

All 33 golems were alive after 10 minutes. Floors one block larger on each side with two golems per floor gave about 8% more on the local copy.

## Main materials

| Block | Number |
|---|---|
| Jungle trapdoor | 8,580 |
| Polished andesite | 6,789 |
| Polished deepslate | 5,064 |
| Deepslate bricks | 2,377 |
| Orange carpet | 927 |
| Cracked deepslate bricks | 636 |
| Polished andesite slab | 623 |
| Jungle log | 319 |
| Tinted glass | 297 |
| Glass | 264 |
| Hopper | 55 |
| Snow block / carved pumpkin | 66 / 33 |

The original needs 7,344 trapdoors, 680 signs, 539 iron bars and 2,772 bubble column blocks. This one needs three iron bars, three signs and no bubble columns.
