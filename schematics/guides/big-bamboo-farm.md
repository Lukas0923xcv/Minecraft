# Big bamboo farm: how to build it

The big version of the bamboo farm. 9 lanes, 740 plants. A flying machine of slime blocks cuts the bamboo around dawn and dusk, hopper minecarts under the dirt collect it, and four crafters turn it into bamboo planks, ready to burn. Nobody has to do anything, but the area must be loaded.

It makes about 2,800 bamboo planks per hour. That smelts about 4,200 items, or 18% of what the super smelter needs at full speed. Put differently: a day of farming feeds the smelter for a bit more than 4 hours.

Size: 88 long, 17 wide, 12 high, of which 6 layers are in the ground. 3,049 blocks. It needs flat, solid ground, open sky and a world where the time runs.

## Building order

Layer numbers are those of the Litematica file. Layer 6 is the top layer of the ground.

1. Dig. Layer 6 has 4 trenches, 85 long, 1 wide and 1 deep, with a lane of untouched ground between them. At the chest end there are more holes for the hoppers. On each side of that end is a hole of 7 x 4 blocks for the crafters and the redstone, 2 deep, and in it a shaft 6 deep for the chests. That is about 570 blocks.
2. In both shafts, place the chests and the hoppers between them from the bottom up. Put a ladder in front of them.
3. Place the other hoppers. All of them point towards the chest end, the row at the end points to the nearer crafter. Place the redstone blocks of layer 6.
4. Place the crafters, comparators, redstone dust and observers on both sides.
   - Right-click each comparator once, so that its front torch is lit.
   - Open the crafter next to each chest and close 8 of its 9 slots by clicking them. Only the first one stays open. The other crafter keeps all slots open.
5. Place the lowest row of planks at both ends (layer 7). The carts bounce off it. Don't use redstone blocks there, the carts stop at them.
6. Lay the rails in the 4 trenches, all of them powered rails. Look along the lane while you place them. Put a redstone block on the 9th rail of each trench, counted from the chest end.
7. Put a hopper minecart on the last rail of each trench, at the end away from the chests. It starts by itself. Then cover the rest of the trench with dirt.
8. Do the same with the 5 upper lanes: rails on the ground, minecart on the last rail, dirt on top.
9. Plant the bamboo. The places at the ends that stay empty in Litematica must stay empty, the machine parks above them.
10. Build the walls and put the 14 torches on them. The two ends have leaves beside the machine. Keep them as leaves, because slime drags most other blocks along, and place them by hand, so they don't decay.
11. Build the machine at the chest end: slime blocks and 2 planks first, then the 2 sticky pistons, then the 2 observers. Check their directions in Litematica.
12. Place the 2 daylight detectors last. They start the machine. Don't switch them to night mode.
13. Put a lightning rod on the ground about 8 blocks beside the farm, under open sky. Lightning destroys the minecarts, even under the dirt. The rod is not in the Litematica file.

If bamboo lies around for hours although the chests have room, count the carts. There must be 9.

## Use

The planks go straight into the fuel chest of the smelter. The lowest chest fills first. The 6 double chests hold 20,736 planks, about 7 hours. When they are full, items lie around until they vanish. After you empty the chests it goes on.

If one side stops making planks, open its first crafter and take out everything that isn't bamboo. One foreign item, for example a bone from a skeleton that burned on the farm, blocks it for good. That happened once in a test without torches. With the torches no foreign item got into the hoppers in about 10 game days of tests. Phantoms that burn above the farm could still drop something, so sleep now and then if you stay near it.

If the area unloads while the machine flies, the machine can stand still in the middle afterwards. Leave it alone. It flies on by itself once bamboo grows in front of it.

## How many

One is enough for normal use. For the full need of the super smelter you would need 6, about 18,000 blocks, which I don't recommend. Two next to each other work out at 36%. Place the next one 18 blocks further to the side. In a test both reached the full rate, 2,840 planks per hour each.

Don't make it longer. One hopper line carries 9,000 items per hour, and at 102 blocks one side had too much and lost bamboo.

## Rate

About 2,800 planks per hour, measured over 6 half days (one hour of play) after the first half day. Growth alone would allow 2,890, so about 97% arrives. The first game day gives less, because the bamboo still has to grow. With walls one block lower it was about 2,550.

## Tested

Local copy of 26.3 with Fabric and Carpet.

- Rate over 7 half days in the final version.
- Super smelter with bamboo planks as fuel: 23,000 to 24,700 items per hour, no furnace went cold.
- One crafter pair alone: 8,800 bamboo per hour, more than either side gets.
- Built block by block in this order with normal block updates, starting from bamboo shoots: everything came out as in the file, and it ran.
- Chests full for 9,000 ticks, then emptied: it went on (version with lower walls).
- Server restart while the machine flew: it stood still at first and went on within half a day (version with lower walls). A restart with the parked machine: no change (final version).
- The player left 8 times while the machine flew, so that the area unloaded: the machine stayed whole and went on by itself.
- Two farms side by side, 18 blocks from one to the next: 9 half days, both at 2,840 planks per hour after the first half day.
- Rain without a break for 5 half days: 2,770 per hour, no foreign item in the hoppers, on Hard with mobs around.
- Thunderstorm without a break for 6 half days, far longer than a real one: without a rod 4 of the 9 minecarts were gone and bamboo piled up on the ground. With the rod all 9 stayed, and the farm made about 2,600 per hour. No block was damaged in the run without a rod (bamboo and machine not compared).
- About 4 to 9 ms per tick for the whole test server while time was skipped, two others running beside it.

On a real server with speed mods, 30.12.2026: 437 planks in 10 minutes, 434 in the same local test.

Not tested: a build by a real player, a hopper line from this farm into the smelter. The machine doesn't move while the time is frozen.

## Materials

For one farm.

| Item | Count | Stacks | Note |
|---|---|---|---|
| Powered rail | 765 | 12.0 | 765 gold ingots, 128 sticks, 128 redstone |
| Dirt | 761 | 11.9 | About 550 come from the digging, if your ground is dirt |
| Bamboo | 740 | 11.6 | To plant |
| Jungle planks | 566 | 8.8 | |
| Hopper | 90 | 1.4 | |
| Jungle leaves | 34 | 0.5 | Cut with shears |
| Redstone block | 24 | 0.4 | |
| Redstone dust | 20 | 0.3 | |
| Torch | 14 | 0.2 | |
| Chest | 12 | 0.2 | |
| Minecart with hopper | 9 | | Not in the Litematica file |
| Slime block | 9 | 0.1 | |
| Observer | 4 | | |
| Crafter | 4 | | |
| Sticky piston | 2 | | |
| Daylight detector | 2 | | |
| Redstone comparator | 2 | | |
| Ladder | about 12 | | For the two chest shafts, not in the file |

Tools: shovel, shears for the leaves.

Also 1 lightning rod, it is not in the Litematica file.
