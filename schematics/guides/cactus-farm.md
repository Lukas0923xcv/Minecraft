# Cactus farm: how to build it

5 equal floors with 40 cacti each. When a cactus grows, a fence beside the new piece breaks it. The piece falls through the gaps into water, which carries it to hoppers and a double chest. No redstone and no player needed, but the area must be loaded.

Building effort: 2 of 5. It is simple, but it needs 764 fences.

| File | What | Size (x, height, z) | Blocks |
|---|---|---|---|
| [`cactus-farm_340-cacti-per-hour_medium`](../cactus-farm_340-cacti-per-hour_medium.litematic) | whole farm, 5 floors | 22 x 30 x 19 | 1,310 |
| [`cactus-farm-one-floor`](../parts/cactus-farm-one-floor.litematic) | one floor, to stack | 18 x 5 x 13 | 214 |

The lowest layer of the whole farm is in the ground. The rest stands on flat, solid ground.

## Building order

1. Layer 1, in the ground: dig a trench 20 long and place the hoppers, all pointing east (sneak). Place the double chest at the end of it, front to the east. Leave the space above the chest free.
2. Layer 2: the ring of planks on the ground.
3. The post of planks on the west side, 29 high. All beams start from it.
4. Layer 5: the first beams. Go from the post to the cross beam on the west side, then lay the 5 long beams to the east.
5. The beams of the next floor, 5 layers higher, in the same way.
6. Hang the fences below these beams, 2 under each marked spot. Click the underside of the beam, then the underside of the fence.
7. Sand on the lower beams, then the cacti on the sand.
8. Repeat steps 5 to 7. The top beams carry only the fences below them.
9. Take the scaffolding away. Place the water last: on the ground along the north and the south edge, every second block. The blocks in between fill by themselves.

Work from scaffolding in the 2 wide gaps between the beams. From there you reach the beams on both sides and don't touch a cactus.

Iron bars work as well as fences, with the same rate in a direct test (31.12.2026). 764 bars cost 287 iron instead of 319 logs, handy if you have the iron farm.

Use fences or bars for the beams, not planks. On planks the pieces lie beside the cacti and are lost. With plank beams only about half as many pieces arrived.

Fewer than 200 cacti: plant what you have and add the ones from the chest later. An empty place does no harm.

## More floors

Put the one-floor file on top so that its beams take the place of the top beams, 5 layers above the last floor. Finish with a row of beams at the top, and make the post longer. 9 floors gave about 540 per hour in a test with faster growth. The higher floors add less, because more pieces hit something on the way down.

## Rate

About 340 cacti per hour with 5 floors. The first 20 minutes give about 230 per hour, because all plants start young. The farm grows about 660 per hour, so about half arrives. The rest touches a cactus and is destroyed, which can't be avoided without redstone.

340 cacti are 340 green dyes when smelted, and 1 XP each if you take the dye out of the furnace yourself. The double chest holds 3,456, about 10 hours.

## Tested

Local copy of 26.3 with Fabric and Carpet.

- Rate: two runs of 80 minutes with normal growth. The numbers above come from the last 60 minutes of each.
- Built block by block with normal updates, in the order of steps 1 to 8 with all sand and cacti at the end. Every block came out as in the file.
- A fake player on scaffolding placed one sand, one cactus and 2 hanging fences, and opened the chest.
- Chest full for 5 minutes, then emptied: it went on. A server restart: it went on.
- 20 minutes of night on Hard with zombies, skeletons, spiders, creepers and endermen around it: no block missing.
- Player 105 blocks away: same rate.
- 3 to 4 ms per tick for the whole test server.

On a real server with speed mods, 30.12.2026: 230 cactus in the first 51 minutes, 206 to 230 in the same local test.

Not tested: a complete build by a real player, and more than 9 floors.

## Materials

For 5 floors.

| Item | Count | Stacks | Note |
|---|---|---|---|
| Jungle fence | 764 | 11.9 | 1,020 planks and 510 sticks, about 319 logs in all |
| Sand | 200 | 3.1 | |
| Cactus | 200 | 3.1 | You can start with fewer, see the how-to |
| Jungle planks | 104 | 1.6 | |
| Hopper | 20 | 0.3 | |
| Water | 20 places | | 1 or 2 buckets and a water source beside you are enough |
| Chest | 2 | | |

Each further floor: 134 fences, 40 sand, 40 cacti, 5 planks.

Tools: shovel, bucket, about 40 scaffolding.
