# Flower and dye farms: how to build them

There are two small farms. They need bone meal (from the [bone meal farm](bone-meal-farm.md)) and no player, but the area must be loaded. Building effort: 1 of 5 for the first, 2 of 5 for the second.

| File | Gives | Size (x, height, z) | Blocks |
|---|---|---|---|
| [`tall-flower-farm_3000-dyes-per-hour_easy`](../tall-flower-farm_3000-dyes-per-hour_easy.litematic) | red, yellow, magenta or pink dye | 4 x 5 x 5 | 18 |
| [`flower-field_1500-flowers-per-hour_medium`](../flower-field_1500-flowers-per-hour_medium.litematic) | small flowers of the biome: blue, light blue, light gray and others | 7 x 3 x 12 | 75 |

Both are smaller since 31.12.2026. Older farms (55 and 86 blocks) can stay as they are.

Build the tall flower farm first. It is simpler and gives 2 dyes per bone meal. You need the field for blue or light blue without lapis.

## Rate

Tall flower farm: 1 bone meal gives 1 flower, and 1 flower gives 2 dyes. All flowers reached the chest. The farm uses up to 6,000 bone meal per hour, far more than the [bone meal farm](bone-meal-farm.md) makes. So the bone meal is the limit: with 1,500 per hour you get about 3,000 dyes per hour, the same as with the old version. A full barrel (1,728 bone meal) takes 17 minutes and gives 3,456 dyes.

Flower field: about 1,500 flowers per hour from about 690 bone meal, so 2.1 flowers per bone meal. You also get about 1,300 wheat seeds, which can go into a composter. One full dispenser (576 bone meal) lasts 50 minutes.

| Field in | Flowers per hour |
|---|---|
| Plains | 930 dandelions, 120 cornflowers, 115 poppies, 230 azure bluets and oxeye daisies |
| Swamp | 1,490 blue orchids |

The biome decides which flowers grow. Forest gives poppies and dandelions, a cherry grove pink petals. In a flower forest it depends on the exact spot, so look at what grows there already. I found no cornflowers in 169 spots of a flower forest, so take plains for blue.

## Which dye from what

| Dye | From |
|---|---|
| Red, yellow, magenta, pink | rose bush, sunflower, lilac, peony (2 dyes each) |
| White | bone meal |
| Blue | cornflower, or lapis |
| Light blue | blue orchid, or blue and white |
| Light gray | azure bluet, oxeye daisy |
| Orange, purple | red and yellow, red and blue |
| Green, lime, cyan | cactus, green and white, green and blue |
| Black, gray | ink sac, black and white |
| Brown | cocoa beans |

These farms don't make green, black or brown.

## Building the tall flower farm

One plant gets all the bone meal, so you make one colour at a time. For another colour, break the flower and plant a different one. Layer 1 lies in the ground, so dig 3 blocks for it.

1. Layer 1: the double chest, front to the south, then the hopper at its east end, pointing west into the chest (sneak).
2. Layer 2: mud on the hopper, the planks block north of it, the lever on the west side of the planks. Switch the lever on now. Then the torch on the east side of the planks (it goes out), the repeater north of the planks and the 3 dust. The repeater points to the planks, one click (second step).
3. Layer 3: stand south of the mud, look north and place the dispenser on the planks, so it faces you. Plant the flower on the mud. Then 3 glass around the flower, click the sides of the flower for that.
4. Layers 4 and 5: a hopper pointing down on the dispenser (sneak), the barrel on top.

Put bone meal into the barrel and switch the lever off. Lever on stops the farm. Without bone meal it only clicks.

Leave the repeater on the second step. On the first one the torch burns out and the farm runs at less than half speed.

The chest holds two barrels full of flowers. When it is full, the farm goes on using bone meal and the flowers are lost.

## Building the flower field

The hoppers and the chest are on the south side, the clock is on the north side. "Row" counts from north to south.

1. Layer 1, south: the double chest, its front to the south.
2. Layer 1, middle: the dispenser for bone meal. Stand south of it and look steeply down, so it faces up.
3. Layer 1, north: the planks block with the lever on its west side. Switch the lever on. Then the torch on its south side, the 3 repeaters at full delay (3 clicks) and the 6 dust. Two repeaters point north, the one behind the block points south. With a shorter delay the field may not dry, and nothing grows.
4. Layer 2: one planks block on the torch, the row of 5 planks and the 5 rows of grass blocks, from north to south.
5. Layer 2, south: the 5 hoppers, level with the grass. The first one goes on the western half of the chest and points down. The other 4 follow to the west, each pointing east into the one before (sneak).
6. Layer 3: the ring of planks. Leave the hole in the middle of the north side. Stand in the field, look level to the north and place the second dispenser there, on the planks block above the torch. It must face south, into the field.
7. Remove any helper blocks. Put the water bucket into the upper dispenser. Put bone meal into the lower one: stand on the west side, 1 to 2 blocks away, with empty hands, sneak and click the dispenser under the grass.
8. Switch the lever off. The farm runs.

If you have only a few grass blocks, use dirt for the rest and wait until it has turned to grass before you start.

Lever on stops the farm. The water may stay in the field then, that is fine.

One load of bone meal fits into the chest. Empty the chest before you refill, or flowers are lost.

## Tested

Local copy of 26.3 with Fabric and Carpet.

The present versions, 31.12.2026:

- Tall flower farm: a full barrel gave 1,728 flowers from 1,728 bone meal, 100 per minute. Built block by block with normal updates, lever switched by a fake player, restart in the middle: it went on.
- Flower field: two runs of 20 minutes, 1,494 and 1,500 flowers per hour, the old one 1,326 in the same setup. Built block by block, lever off and on, restart, and the chest opens. Not repeated with it: the swamp, the full chest and the night with monsters.

The points below are from the first versions:

- Tall flower farm: two full loads. Built block by block with normal updates. A fake player placed one dispenser and one rose bush, and switched the lever. Lever off, then a server restart in the middle of a load: it went on.
- Flower field: one full load in plains (50 minutes), 10 minutes in a swamp. Built block by block with normal updates, both dispensers placed by a fake player. Lever off with water in and without, restart, chest full for 5 minutes and emptied: it went on each time.
- Flower field, 40 minutes on Hard with zombies, skeletons, spiders, creepers and endermen put beside it: normal rate, no block missing.
- A fake player could open every chest, barrel and dispenser from the spots named above.
- 2 to 3 ms per tick for the whole test server. Both farms also run with frozen time.

On a real server with speed mods, 30.12.2026: tall flowers, 2,254 flowers from one load, the same as locally. Flower field on plains ground: 631 flowers in 27 minutes, 613 in the same local test.

On a real server with speed mods, 31.12.2026, this version: 5,740 tall flowers per hour, one per bone meal, and 1,410 flowers per hour from the flower field.

Not tested: a complete build by a real player, dirt turning to grass in place, two fields side by side, and the field in other biomes. For forest, meadow, cherry grove and flower forest I only checked which flowers bone meal makes.

## Materials

### Tall flower farm ([`tall-flower-farm_3000-dyes-per-hour_easy`](../tall-flower-farm_3000-dyes-per-hour_easy.litematic), 18 blocks)

| Item | Count | Note |
|---|---|---|
| Glass | 3 | Any full block works |
| Redstone dust | 3 | |
| Hopper | 2 | 10 iron, 2 chests |
| Chest | 2 | |
| Barrel, dispenser | 1 each | |
| Repeater, redstone torch, lever | 1 each | |
| Jungle planks | 1 | |
| Mud | 1 | Use a water bottle on dirt |
| Rose bush, sunflower, lilac or peony | 1 | The file shows a rose bush |

### Flower field ([`flower-field_1500-flowers-per-hour_medium`](../flower-field_1500-flowers-per-hour_medium.litematic), 75 blocks)

| Item | Count | Note |
|---|---|---|
| Jungle planks | 30 | Take 4 more as helper blocks |
| Grass block | 25 | Silk Touch, or dirt that turns to grass, see the how-to |
| Redstone dust | 6 | |
| Hopper | 5 | 25 iron, 5 chests |
| Repeater | 3 | |
| Dispenser | 2 | |
| Chest | 2 | |
| Redstone torch | 1 | |
| Lever | 1 | |
| Water bucket | 1 | Goes into the upper dispenser |

Both farms use bone meal. The [bone meal farm](bone-meal-farm.md) makes about 1,500 per hour.
