# Flower and dye farms: how to build them

There are two small farms. They need bone meal (from the [bone meal farm](bone-meal-farm.md)) and no player, but the area must be loaded. Building effort: 1 of 5 for the first, 2 of 5 for the second.

| File | Gives | Size (x, height, z) | Blocks |
|---|---|---|---|
| [`tall-flower-farm_3000-dyes-per-hour_easy`](../tall-flower-farm_3000-dyes-per-hour_easy.litematic) | red, yellow, magenta and pink dye | 11 x 4 x 3 | 55 |
| [`flower-field_1400-flowers-per-hour_medium`](../flower-field_1400-flowers-per-hour_medium.litematic) | small flowers of the biome: blue, light blue, light gray and others | 8 x 3 x 12 | 86 |

Build the tall flower farm first. It is simpler and gives 2 dyes per bone meal. You need the field for blue or light blue without lapis.

## Rate

Tall flower farm: 1 bone meal gives 1 flower, and 1 flower gives 2 dyes. About 99% of the flowers reach the barrels. All 4 dispensers full (2,304 bone meal) are used up in 4 minutes and give about 2,275 flowers, so about 4,550 dyes. The bone meal is the limit. With the 1,500 per hour from the [bone meal farm](bone-meal-farm.md) you get about 3,000 dyes per hour.

Flower field: about 1,400 flowers per hour from about 690 bone meal, so 2 flowers per bone meal. You also get about 1,300 wheat seeds, which can go into a composter. One full dispenser (576 bone meal) lasts 50 minutes.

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

Layer 1 stands on the ground. The barrels are on the south side.

1. Layer 1: 4 barrels, then 4 hoppers from the north against them (sneak). The hoppers point south.
2. Layer 2: mud on the hoppers. Planks on the barrels, on the north side of the mud and at both ends.
3. Stand on the planks above the barrels and look north. Place the 4 dispensers on the northern planks, so they face you. Then plant the 4 flowers on the mud.
4. Place the 6 glass around the flowers.
5. East side: the two planks as steps, the lever, the comparator (it points west, its front torch lit) and the repeater (it points east, no extra delay). Dust last, also on top of the 4 dispensers.

To use it, put bone meal into the dispensers from the north side and switch the lever on. Switch it off when the clicking bothers you. Without bone meal it does no harm.

A quarter to a half of the flowers land in a neighbour's barrel, so the barrels are mixed. For one colour only, plant 4 of the same flower.

One full load fits into the barrels about 3 times. If they are full, the farm goes on using bone meal and the flowers are lost, so empty them before you refill.

## Building the flower field

The hoppers and the chest are on the south side, the clock is on the north side. "Row" counts from north to south.

1. Layer 1, south: the double chest, then the 5 hoppers from east to west, all pointing east (sneak). The chest's front points south.
2. Layer 1, middle: the dispenser for bone meal. Stand south of it and look steeply down, so it faces up.
3. Layer 1, north: the planks block with the lever on its west side. Switch the lever on. Then the torch on its south side, the 3 repeaters at full delay (3 clicks) and the 6 dust. Two repeaters point north, the one behind the block points south. With a shorter delay the field may not dry, and nothing grows.
4. Layer 2: the northern rows of planks and the 5 rows of grass blocks, from north to south. You need a helper block on the ground to start. Sneak at the edge.
5. Layer 2, south: the glass on the chest, the block at the west end and the row behind the hoppers, again with a helper block. Don't replace the glass with planks, or the chest won't open.
6. Layer 3: the ring of planks. Leave the hole in the middle of the north side. Stand in the field, look level to the north and place the second dispenser there. It must face south, into the field.
7. Remove the helper blocks. Put the water bucket into the upper dispenser. Put bone meal into the lower one: stand on the west side, 1 to 2 blocks away, with empty hands, sneak and click the dispenser under the grass.
8. Switch the lever off. The farm runs.

If you have only a few grass blocks, use dirt for the rest and wait until it has turned to grass before you start.

Lever on stops the farm. The water may stay in the field then, that is fine.

One load of bone meal fits into the chest. Empty the chest before you refill, or flowers are lost.

## Tested

Local copy of 26.3 with Fabric and Carpet.

- Tall flower farm: two full loads. Built block by block with normal updates. A fake player placed one dispenser and one rose bush, and switched the lever. Lever off, then a server restart in the middle of a load: it went on.
- Flower field: one full load in plains (50 minutes), 10 minutes in a swamp. Built block by block with normal updates, both dispensers placed by a fake player. Lever off with water in and without, restart, chest full for 5 minutes and emptied: it went on each time.
- Flower field, 40 minutes on Hard with zombies, skeletons, spiders, creepers and endermen put beside it: normal rate, no block missing.
- A fake player could open every chest, barrel and dispenser from the spots named above.
- 2 to 3 ms per tick for the whole test server. Both farms also run with frozen time.

Not tested: servers with speed mods, a complete build by a real player, dirt turning to grass in place, two fields side by side, and the field in other biomes. For forest, meadow, cherry grove and flower forest I only checked which flowers bone meal makes.

## Materials

### Tall flower farm ([`tall-flower-farm_3000-dyes-per-hour_easy`](../tall-flower-farm_3000-dyes-per-hour_easy.litematic), 55 blocks)

| Item | Count | Note |
|---|---|---|
| Jungle planks | 12 | |
| Redstone dust | 10 | |
| Glass | 6 | |
| Barrel | 4 | |
| Hopper | 4 | 20 iron, 4 chests |
| Dispenser | 4 | |
| Mud | 4 | Use a water bottle on dirt |
| Rose bush, sunflower, lilac, peony | 1 each | Or 4 of any of them |
| Comparator | 1 | |
| Repeater | 1 | |
| Lever | 1 | |

### Flower field ([`flower-field_1400-flowers-per-hour_medium`](../flower-field_1400-flowers-per-hour_medium.litematic), 86 blocks)

| Item | Count | Note |
|---|---|---|
| Jungle planks | 40 | Take 4 more as helper blocks |
| Grass block | 25 | Silk Touch, or dirt that turns to grass, see the how-to |
| Redstone dust | 6 | |
| Hopper | 5 | 25 iron, 5 chests |
| Repeater | 3 | |
| Dispenser | 2 | |
| Chest | 2 | |
| Glass | 1 | |
| Redstone torch | 1 | |
| Lever | 1 | |
| Water bucket | 1 | Goes into the upper dispenser |

Both farms use bone meal, 9 stacks per dispenser when full. The [bone meal farm](bone-meal-farm.md) makes about 1,500 per hour.
