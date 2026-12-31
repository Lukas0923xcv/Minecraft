# Cooked chicken farm: how to build it

Changed on 31.12.2026: 64 blocks instead of 115, no comparator, repeater or redstone dust, one hen cell instead of five. The rate is the same.

Up to 240 hens float in one cell, in a ladder full of water. Minecraft crushes animals when more than 24 touch each other, but a mob inside a ladder doesn't count, so any number fits. Hoppers take their eggs to a dispenser, which shoots them down a shaft. About one egg in eight becomes a chick. The chicks spread over a floor of slabs with lava just above their heads. A chicken that grows up touches the lava, dies and drops cooked chicken.

Size: 9 long, 3 wide, 7 high. Flat ground, nothing to dig. No player is needed, but the area must be loaded.

## Building order

Layer 1 stands on the ground. The chest is at the east end, the dispenser at the west end.

1. Layer 1: the double chest, then the row of 6 hoppers. Start at the chest and sneak, each new hopper goes against the one it feeds.
2. Layers 2 and 3: the cobblestone, and the slab in the upper half above the chest. Then the bottom slabs in layer 2, but leave out the most western one for now. Leave out the two top slabs of layer 3 too.
3. First observer, layer 4 at the west end: stand on the second bottom slab from the west, look west and click the top of the end wall. Its face looks west, away from you.
4. Dispenser: step down onto the western hopper, stand close to the end wall and look steeply up at the side of the observer. Click it. The dispenser hangs above you and faces down.
5. The missing bottom slab, then the two top slabs in layer 3 next to the shaft (upper half of the block).
6. Stand on the side wall and pour the lava onto the slab right after the two top slabs. One bucket is enough.
7. Layer 4: 3 hoppers, starting at the dispenser, each one points west. Then 2 cobblestone as a lid over the rest of the lava.
8. Layers 5 and 6: the four walls around the hen cell above the last hopper, 2 high. Leave out the south side at the top at first, so that you can reach in. Put a ladder on the north wall in layer 5 and right-click it with the water bucket. Put the second ladder above it, it stays dry. Close the wall.
9. Leave out the roof slab and the second observer. They come last.

Don't leave out the dry ladder. Without it hens are crushed or get out through the roof. Don't move the hen cell above the dispenser either: chicks gather below the grown hens, crowd in the shaft and crush each other.

## Filling it with hens

1. Stand on the roof at the edge of the hole, **hold sneak** and look down through it. Hold the right mouse button with eggs. Without sneaking you open the hopper instead.
2. Put the roof slab in the lower half when you leave, take it out for the next round. Chicks grow up in 20 minutes.
3. While the second observer is missing, the eggs of the hens collect in the hoppers and the dispenser (up to 384). Take them out and throw them in too.
4. With about 240 hens, put the slab in. Then stand on the ground west of the farm, look east and click the side of the first observer. The two observers now face each other and the farm runs. To stop it, break this one.

With 1,800 eggs at hand it is one round of 6.5 minutes. With 10 stacks at the start and only the hens' own eggs after that it took about 4 hours in the older version, with a visit every half hour. You can start the farm earlier with fewer hens, the rate follows the number.

Don't feed the hens inside the cell. They lie in one spot, so the seeds nearly always hit the same hen. More than 240 hens bring nothing, the chicks then crush each other. For more chicken build a second farm 8 blocks beside it.

The dispenser clicks all the time, a few times per second. You hear it up to 16 blocks away.

Where it can thunder, put a lightning rod on the ground about 8 blocks away, with open sky above it. A strike in the cell can kill all hens.

## Rate

With 240 hens: about 175 cooked chickens and 240 feathers per hour. The old version, run the same way at the same time, gave 187 and 169. Runs of 33 to 40 minutes, hatching is luck, and pieces of 6.7 minutes ranged from 144 to 216.

## Tested

Local copy of 26.3 with Fabric and Carpet, 31.12.2026.

- Rate: as above. The hens were put in by command, with chicks of all ages.
- Built with normal block updates, came out as in the file. A fake player placed both observers, the dispenser, the lava, the lower ladder and its water from the spots named above.
- A fake player threw eggs through the hole while sneaking: all chicks were in the cell.
- 240 hens through 3 minutes of night on Hard with 76 monsters around and a server restart: none lost.
- Start with 144 eggs in the dispenser: empty after a minute. The old version never started like that.
- 6 to 8 ms per tick for the test server with 240 hens, while other tests ran beside it.

Older version (five hen cells): full chest, whole filling by a fake player, 300 hens, and 38 cooked chicken in the first 10 minutes on servers with speed mods.

On a real server with speed mods, 31.12.2026, this version, flat desert, Easy: 93 cooked chickens and 139 feathers in the first 33 minutes with 240 hens, 86 and 117 in the same local test. All 240 hens alive.

Not tested: a whole filling of this version from eggs, a build by a real player, several side by side.

## Materials

64 blocks.

| Item | Count | Note |
|---|---|---|
| Cobblestone | 37 | |
| Cobblestone slab | 10 | |
| Hopper | 9 | 45 iron, 9 chests |
| Chest | 2 | |
| Observer | 2 | |
| Ladder | 2 | |
| Dispenser | 1 | |
| Lava bucket | 1 | |
| Water bucket | 1 | |
| Lightning rod | 1 | 3 copper ingots, not in the Litematica file, stands about 8 blocks away. Only where it can thunder |

For the hens: about 1,800 eggs in total (112 stacks of 16) for 240 hens. Start with 10 stacks or more, the hens lay the rest themselves.

Don't replace the cobblestone with wood, it could burn next to the lava.
