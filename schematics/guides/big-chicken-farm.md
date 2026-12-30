# Big cooked chicken farm: how to build it

This is the [chicken farm](chicken-farm.md) with ladders and water in the hen pen instead of copper trapdoors. It holds 240 hens instead of 120 and gives about 190 cooked chickens per hour instead of 85, with nearly the same blocks. One pair of ladders replaces two trapdoors per cell.

Minecraft crushes animals when more than 24 touch each other, but a mob inside a ladder doesn't count. The hens float in ladders full of water, so any number fits. Their eggs float too, and the hoppers below reach them. From there it works as in the [chicken farm](chicken-farm.md): a dispenser shoots the eggs down a shaft, chicks spread over a floor of slabs, and those that grow up touch the lava above them.

Size: 9 long, 4 wide, 7 high, 115 blocks. Flat ground, nothing to dig, no player needed, but the area must be loaded.

## Building order

Layer 1 stands on the ground. The chest is at the east end, the redstone at the west end.

1. Layer 1: the double chest, then the row of 6 hoppers. Start at the chest and sneak, each new hopper goes against the one it feeds.
2. The dispenser is in layer 4 above the western hopper and must face down. Build the walls beside it up to layer 4 first, on the north side. Stand on the western hopper, look steeply up at the block on the north side, sneak and place it. Do this before the slab below it.
3. Layer 2: the 6 bottom slabs, the glass and the block at each end.
4. Layer 3: the walls, the floor for the redstone and the two top slabs next to the shaft (upper half of the block).
5. Stand on the wall and pour the lava onto the slab right after the two top slabs. One bucket is enough.
6. Layer 4: the 5 hoppers above the lava, each one points west towards the dispenser. Then the repeater and the dust on the west side. Leave out the comparator, it starts the farm.
7. Layer 5: the walls. Then stand on the south wall and put a ladder on the north wall in each of the 5 cells. When all 5 are in place, right-click each one with a water bucket.
8. Layer 6: the glass, and 5 more ladders above the first ones. These stay dry.
9. Layer 7: the 5 roof slabs in the lower half. Leave the middle one out for now.

Don't leave out the upper ladders. In tests without them hens were crushed, or chicks that grew up under a lower roof got out through it.

## Filling it with hens

1. Stand on the roof beside the hole, look steeply down through it and hold the right mouse button with eggs. About one egg in 7 to 8 becomes a chick.
2. Put the middle slab in when you leave, take it out for the next round. Chicks grow up in 20 minutes.
3. While the comparator is missing, the eggs of the hens collect in the hoppers and the dispenser (up to 544). Take them out and throw them in too.
4. With about 240 hens, put in the last slab. Take at least one stack of eggs out of the dispenser, a completely full one never starts. Then place the comparator with its two torches towards the dispenser and right-click it once, so that the front torch is lit.

How long it takes depends on the eggs. With 1,800 eggs at hand it is one round of 6.5 minutes, plus 20 minutes for the chicks to grow up. With 10 stacks at the start (160 eggs) and only the hens' own eggs after that it took about 4 hours, with a visit every half hour. The first two hours are slow (24 hens after the first round, 76 after 2 hours, 204 after 3.6 hours). So collect as many eggs as you can before you start. You can also start the farm earlier with fewer hens, the rate follows the number.

Don't feed the hens inside the pen. They all swim to the player and lie in one spot, so the seeds nearly always hit the same hen.

More than 240 hens bring nothing. With 300 the chicks pile up under the dispenser and get crushed. For more chicken build a second farm beside it, 8 free blocks away.

Where it can thunder, put a lightning rod on the ground about 8 blocks away, with open sky above it. A strike in the pen can kill all hens.

## Rate

With 240 hens: about 190 cooked chickens and 240 feathers per hour. That is the mean of three runs of 33 to 40 minutes, which gave 173, 184 and 216. Single pieces of 6.7 minutes ranged from 90 to 279, because hatching is luck. With 300 hens one run of 37 minutes gave 176. About one cooked chicken in five burns in the lava.

The [chicken farm](chicken-farm.md) gave 85 with 120 hens, so this one gives about twice as much for 7 more blocks.

## Tested

Local copy of 26.3 with Fabric and Carpet. The hens were put in by command, except where it says otherwise.

- Rate: as above, chicks of all ages were put in at the start. Two of the three runs used the first roof, one block lower. A player 80 blocks away or right beside it made no clear difference.
- 300 hens on Hard: 3 minutes of night with about 80 monsters around, a server restart, 2 minutes with a full chest and then emptied. No hen was lost and no block was missing.
- Built with normal block updates: everything came out as in the file. A fake player placed the 5 lower ladders and the water, nothing spilled.
- A fake player threw 1,008 eggs through the hole: 129 chicks, 2 of them outside the pen. After growing up (skipped by command) none got out.
- Whole filling from 160 eggs: a fake player threw them through the hole and came back every 30 minutes, took all eggs out of the dispenser and the hoppers and threw them too. Hens at the visits: 24, 26, 34, 56, 76, 102, 151, 204, 288 after 4.1 hours, with 2,078 eggs thrown in all. None was crushed, 1 ended up outside. The last visits were limited by the storage of 544 eggs.
- Whole filling with 1,800 eggs in one round: 387 seconds of throwing, 258 chicks, 9 of them outside the pen, all 249 in it grew up.
- After both fillings I closed the roof, placed the comparator and let the farm run. The first cooked chicken comes after about 20 minutes, when the first chicks are grown. The next 20 minutes gave 195 per hour with 287 hens and 177 with 249, as expected.
- Start: with 0 to 112 eggs in the dispenser it ran, also with full hoppers. With 144 it never started.
- Lightning rod: tested with the [chicken farm](chicken-farm.md), not again here.
- 7 to 10 ms per tick for the test server with 240 to 300 hens, while other tests ran beside it. The [chicken farm](chicken-farm.md) had 4 to 8. Two or three of these farms are fine, ten are not.

Not tested: a complete build by a real player, servers with speed mods, several of these farms side by side.

## Materials

| Item | Count | Note |
|---|---|---|
| Cobblestone | 45 | Take 10 more as helper blocks |
| Glass | 25 | |
| Cobblestone slab | 13 | |
| Hopper | 11 | 55 iron, 11 chests |
| Ladder | 10 | |
| Redstone dust | 5 | |
| Water bucket | 5 | One bucket and a water source nearby is enough |
| Chest | 2 | |
| Dispenser | 1 | |
| Comparator | 1 | |
| Repeater | 1 | |
| Lava bucket | 1 | |
| Lightning rod | 1 | 3 copper ingots, not in the Litematica file, stands about 8 blocks away. Only where it can thunder |

For the hens: about 1,800 eggs in total (112 stacks of 16) for 240 hens. Start with 10 stacks or more, the hens lay the rest themselves.

Don't replace the cobblestone with wood, it could burn next to the lava.
