# Dripstone lava farm: how to build it

Lava lies on a roof. Pointed dripstone hangs below it and drips into cauldrons on the ground. You stand in the middle and empty the 36 cauldrons with buckets. There is no redstone, and the lava on the roof is never used up.

Size: 8 long, 9 wide, 5 high, 187 blocks. It stands on flat ground, nothing to dig.

Choose a place with nothing that burns within 4 blocks beside the roof and 6 blocks above the lava. No wooden houses, trees or leaves. In a test, planks 1 block away caught fire.

## Building order

Layer numbers are those of the Litematica file, layer 1 stands on the ground. The barrels are at the east end.

1. Place the 2 barrels on top of each other, then 2 cobblestone on them. This post holds the roof.
2. Layer 4: place the roof from the post outwards, 6 by 7 blocks.
3. Layer 3: hang the 36 pointed dripstones under the roof, in the 3 outer rows on each side. The middle row stays free. Put the torch on the west side of the post, above the barrels.
4. Layer 1: place the 36 cauldrons below the dripstones, from the outside to the middle. A path of 1 block stays free in the middle.
5. Climb onto the roof with a few spare blocks. Layer 5: place the middle wall first, then the 2 ends, then the 2 long sides.
6. Stand on the middle wall and sneak. Pour one lava bucket on each roof block, 3 on each side of you, then go one block further. Lava that flows into the next field is normal, pour the next bucket there anyway. Don't step off the wall. A Fire Resistance potion makes this safe.

If you have fewer than 36 lava buckets, start with what you have. Each lava block fills only the cauldron right below it. Pour the first lava you collect into the free spots.

## How to use it

1. Keep the empty buckets in the barrels. Take 36 with you, and have as many free slots as you can. Lava buckets don't stack, so 36 fill a whole inventory.
2. Go in from the west and stand in the middle of the path. All 36 cauldrons are in reach from there. Up to half a block off, only 2 corners are out of reach.
3. Aim into each glowing cauldron and click once. Don't hold the button. The last bucket of a stack stays in your hand as a lava bucket, and the next click would pour it out. Then change to the next stack.
4. Put the lava buckets into the barrels, 54 fit.

The farm works while you are within your server's simulation distance. At a distance of 8 that was 120 blocks, but not 180.

A lava bucket smelts 100 items. An armorer at level 3 buys one for an emerald, 12 times before a refill.

## Rate

A cauldron needs about 19 minutes on average, sometimes much longer, and stops when it is full. So the rate depends on how often you come.

| You empty it | Lava buckets per hour |
|---|---|
| Every hour | 34, so nearly all 36 are full |
| Every 20 minutes | 72, about 24 per visit |
| Every minute (the limit) | 115 |

One visit per hour gives fuel for 3,400 items. For more lava per visit, build the farm again beside the first one.

## Tested

Local copy of 26.3 with Fabric and Carpet.

- Rates: 9 farms for 2 hours of play each. All lava on the roof was still there. After a restart they went on, with 25 buckets per farm in 20 minutes. In this test a command emptied the cauldrons.
- A fake player emptied all 36 cauldrons from the middle of the path with buckets and took no damage.
- Placed with normal block updates, not exactly in the order above. The fake player poured the 36 lava buckets from the middle wall. No lava ran out, the player took no damage, and the farm ran.
- 30 minutes at night on Hard with zombies, skeletons, spiders and creepers around it: no block changed, no mob under the roof at the end.
- Planks near the farm for 30 minutes: safe with 2 and 4 free blocks beside it, and 3 and 5 free blocks above the lava. Planks with 1 free block beside or above it burned and set planks higher up on fire. The distances above have some reserve.

On a real server with speed mods, 30.12.2026: 35 of 36 cauldrons full after 45 minutes, 30 in the same local test.

Not tested: a real player with a normal client, a complete build by a real player, and the trade with the armorer.

## Materials

For one farm with 36 cauldrons.

| Item | Count | Note |
|---|---|---|
| Cobblestone | 76 | Any solid block that doesn't burn works. No planks |
| Cauldron | 36 | 252 iron ingots |
| Pointed dripstone | 36 | |
| Lava bucket | 36 | You can start with fewer, see the how-to |
| Barrel | 2 | For empty and full buckets |
| Torch | 1 | |

To use it: up to 36 empty buckets (3 slots). For the building: about 10 spare blocks to climb onto the roof.
