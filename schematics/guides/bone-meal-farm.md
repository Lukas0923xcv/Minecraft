# Bone meal farm

Crops fall from a double chest through two composters, and the bone meal lands in a double chest below. About 10 carrots or potatoes give 1 bone meal. No player is needed, but the chunk must be loaded. Building effort: 1 of 5.

There are two files. Build one of them.

| File | Use | Size (x, height, z) | New blocks |
|---|---|---|---|
| [`bone-meal-farm_1500-bone-meal-per-hour_easy`](../bone-meal-farm_1500-bone-meal-per-hour_easy.litematic) | stands alone, you fill in crops | 1 x 5 x 2 | 10 |
| [`bone-meal-under-crop-farm`](../parts/bone-meal-under-crop-farm.litematic) | hangs under the [villager crop farm](villager-crop-farm.md) and takes only what no longer fits in its east chests | 7 x 4 x 5 | 16 |

## Rate (26.3, measured locally)

- Alone, with the input chest kept filled: 1,519 bone meal in one hour, from 15,573 crops.
- Under the crop farm: about 750 per hour, once the east chests are full. That is the most one composter can do, about 7,700 crops per hour.

The lower chest holds 3,456 bone meal, about 2 hours alone or 4.5 hours under the crop farm. When it is full, the farm stops and nothing is lost.

## Standing alone

Build from the bottom up: double chest, two hoppers pointing down, two composters, two hoppers pointing down, double chest. Sneak while you place hoppers and chests on each other. For more speed put several side by side.

Don't put poisonous potatoes in. They can't be composted and stay in the upper hoppers. If all five slots of a hopper hold them, that side stops. Take them out by hand.

## Under the crop farm

Line the file up with the storage room under the first floor. The bone meal unit takes the place of the west side of the chest pyramid, so there is nothing to dig. The other chests and hoppers in the file already stand there, don't change them.

1. Empty the west chests. Take away the uppermost west double chest and the hopper below it.
2. Where the southern half of that chest was, a hopper pointing down. Below it, where the old hopper was, a composter. Below that, on the floor, a hopper pointing west into the hopper that is already there. The bone meal ends in the lowest west chest. The middle west chest stays empty, you can take it away.
3. Now the control beside the top chest. On the floor, set the block for the torch at the south side of the chest pyramid (y 0 in the file, two blocks below the comparator's block), and the torch on top of it.
4. Set the block above the torch against the side of the west hopper (sneak), the block south of it, and the comparator on the first one. Its two back torches point to the chest, the single one points south.
5. Set the other three blocks and the five redstone dust as in the file. They lead the signal down to the block under the torch.

The torch is lit at first and locks the west hopper, so all crops go into the three east chests (10,368 items). When those are full, the top chest fills to about 1,000 items, the torch goes out and the rest becomes bone meal. If you take crops from the east chests, they fill up again first. The lowest west chest now holds only bone meal.

Don't leave out the control. Without it, one of the two hoppers under the top chest takes everything, and which one can change after a restart. In one test the east chests stopped filling after a restart and all crops became bone meal.

If bone meal comes while the east chests are still empty, check that the torch is lit and the comparator points south.

## Tested and not tested

The version under the crop farm is new since 31.12.2026 (before: a pit 4 deep, 2 composters and 2 more chests). Compared in the same local setup with filled barrels and a full top chest, one hour each: 753 bone meal, the old one 858. The crop farm itself makes about 7,900 crops per hour, so the new one keeps up with 97% of that. Also tested: the east chests fill first, a restart, and emptying the east chests. Not tested: a run with the villagers working, building it by hand.

The rest of this section is about the version alone and the old version under the crop farm.

Tested on a local 26.3 server with skipped time: the farm alone for one hour, a restart, a full bone meal chest that was emptied again, and a quarter poisonous potatoes in the input (no stop). Under a copy of the crop farm with 10 floors: 3 days without the control, 1.5 days with it, a restart, both hopper orders, and emptying the east chests. No poisonous potato reached the storage in 3 days. The second file was read back and placed at the crop farm, and it ran.

The 820 per hour was measured with the east chests full and without the control. With the control and hand-filled barrels it made about 750 per hour once running.

On a real server with speed mods, 30.12.2026: 276 bone meal in 10 minutes, 267 in the same local test.

On a real server with speed mods, 31.12.2026, this version: 765 bone meal per hour under a crop farm.

Not tested: building it by hand.

## Materials

[`bone-meal-farm_1500-bone-meal-per-hour_easy`](../bone-meal-farm_1500-bone-meal-per-hour_easy.litematic) (stands alone):

| Item | Number |
|---|---|
| chest | 4 |
| hopper | 4 |
| composter | 2 |

[`bone-meal-under-crop-farm`](../parts/bone-meal-under-crop-farm.litematic) (new blocks only, the file also shows the storage you already have):

| Item | Number |
|---|---|
| cobblestone (any full block) | 6 |
| redstone | 5 |
| hopper | 2 (one is left over from the storage, so 1 new) |
| composter | 1 |
| redstone comparator | 1 |
| redstone torch | 1 |

Litematica's own list for the second file also counts the 12 chests and 5 hoppers that already stand there.
