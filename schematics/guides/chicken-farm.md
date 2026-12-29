# Cooked chicken farm: how to build it

Changed on 29.12.2026: 8 copper trapdoors now divide the pen. Without them hens crushed each other. If you built the first version, add them as in step 8.

Up to 120 hens stand on a row of hoppers, 24 on each. Their eggs go into a dispenser that shoots them down a shaft. About one egg in eight becomes a chick. The chicks spread out over a floor of slabs, and lava hangs just above their heads. A chicken that grows up touches the lava, dies and drops cooked chicken. Hoppers bring it to a double chest. No player is needed, but the area must be loaded.

Size: 9 long, 4 wide, 6 high, 108 blocks. It stands on flat ground, nothing to dig.

## Building order

Layer 1 stands on the ground. The chest is at the east end, the redstone at the west end.

1. Layer 1: the double chest, then the row of 6 hoppers. Start at the chest and sneak, each new hopper goes against the one it feeds. Then the cobblestone at the west end of the row.
2. The dispenser is in layer 4 above the western hopper and must face down. Build the walls beside it up to layer 4 first, on the north side. Stand on the western hopper, look steeply up at the block on the north side, sneak and place it. Do this before the slab below it, you don't fit under it later.
3. Layer 2: the 6 bottom slabs, the glass and the block at each end.
4. Layer 3: the cobblestone walls, the floor for the redstone at the west end and the two top slabs next to the shaft. The top slabs keep the lava out of the shaft, so they must be in the upper half.
5. Check that the walls of layer 3 are closed. Stand on the wall and pour the lava onto the slab right after the two top slabs. One bucket is enough, it flows over the last two slabs by itself.
6. Layer 4: the 5 hoppers above the lava. Start at the dispenser, each one points west towards it. Then the redstone on the west side: comparator with its two torches towards the dispenser, right-click it once so that the front torch is lit. Then the repeater and the dust.
7. Layers 5 and 6: the pen for the hens. The top stays open.
8. The 8 copper trapdoors, two on top of each other in every cell except the one next to the dispenser. Do one cell at a time, from the dispenser towards the chest. Stand in the next cell on the chest side (for the last cell, on the end wall) and look towards the dispenser. Sneak and place the first trapdoor on the hopper, then the second on top of the first. Stop sneaking, right-click the upper one, then the lower one. Both now stand upright on the side of the dispenser and close the gap between two cells.

Always use two trapdoors per wall. With only one, the hens hop over it, gather in one cell and two thirds of them die.

## Filling it with hens

The hens can't change cells, so fill each cell by itself. Stand on the edge of the pen, look down steeply and throw two stacks of eggs (32) into each cell. That gives about 4 chicks per cell, but it is luck. If a cell has fewer than 2, throw more. Chicks grow up in 20 minutes. Then feed the hens seeds from above, two hens in the same cell make one chick, and each hen can be fed again after 5 minutes. Repeat until each cell holds up to 24. More is not useful: the extra ones get crushed, the 24 stay.

Meanwhile the farm already runs with the hens it has.

Where it can thunder, put a lightning rod on the ground about 8 blocks away, with open sky above it. It draws every strike within 128 blocks. One strike in the pen kills all hens at once.

## Rate

With 120 hens: 85 cooked chickens per hour, about 127 feathers and a few eggs. That is the mean of 8 farms over 40 minutes each, after 20 minutes of start. Single 20 minute pieces ranged from 51 to 114 per hour, because hatching is luck. With 95 hens, measured the same way, it was 66 per hour and 92 feathers. The first version, without trapdoors, gave 76 with 95 hens in an earlier test, the difference may be luck. The rate follows the number of hens.

About one cooked chicken in six burns in the lava. Hopper minecarts under the slabs would save those, but they need rails and one more layer.

For more, build it again beside the first one and leave 8 free blocks in between, as in the tests.

## Tested

Local copy of 26.3 with Fabric and Carpet.

- Rate: as above. Nothing stayed on the ground.
- 288 eggs gave 42 chicks (39 expected), none was lost while they were small. This was measured with one top slab instead of two.
- Built block by block with normal block updates: everything came out as in the file, and it ran. A fake player placed the dispenser and poured the lava as described.
- Chest full, then emptied: it went on. Nothing broke.
- Why hens were lost in the first version: in an open pen they slowly gather at one end, and Minecraft crushes animals when more than 24 touch. 6 of 9 open pens with 95 hens lost 1 to 15 hens in 5 minutes, by day and by night, without any mob nearby. Three open pens with 70 hens lost none in that time.
- With the trapdoors: 19 farms (13 with 95 hens, 6 with 120) went through a night on Hard with about 35 to 80 mobs around and a server restart. No hen was lost. Zombies, skeletons, a creeper, a spider and other night mobs put into the open pen of the first version did not hurt the hens.
- 150 hens put in: 120 stayed, 24 per cell.
- Lightning: a strike put into the pen by command killed all 95 hens. With a rod 8 blocks away no hen was lost in 20 minutes of thunderstorm, but without a rod none was lost either in that time. A later test with 60 pens and 20 minutes of thunderstorm settled it: with one rod all 34 strikes in its range hit the rod and no hen was lost. Without it 2 strikes fell among the pens and one pen lost 4 of its 5 hens.
- By hand: a fake player placed and opened all 8 trapdoors as in step 8. In another run it threw 160 eggs, which gave 19 chicks in the 5 cells, and four rounds of seeds brought them to 46. Growing up was skipped by command. The full pens were filled by command.
- 4 to 8 ms per tick for the whole test server while other tests ran beside it.

Not tested: servers with speed mods, a complete build by a real player, the filling of a whole pen by hand. Several farms ran side by side with 8 free blocks between them, closer was not tested.

## Materials

| Item | Count | Note |
|---|---|---|
| Cobblestone | 45 | Take 10 more as helper blocks |
| Glass | 25 | |
| Hopper | 11 | 55 iron, 11 chests |
| Cobblestone slab | 8 | |
| Copper trapdoor | 8 | 32 copper ingots |
| Redstone dust | 5 | |
| Chest | 2 | |
| Dispenser | 1 | |
| Comparator | 1 | |
| Repeater | 1 | |
| Lava bucket | 1 | |
| Lightning rod | 1 | 3 copper ingots, not in the Litematica file, stands about 8 blocks away. Only where it can thunder |

For the hens: about 160 eggs (10 stacks of 16) and 4 stacks of seeds of any kind.

Don't replace the cobblestone or the copper trapdoors with wood, it could burn next to the lava.
