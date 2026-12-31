# Cheaper gold farm

The [gold farm](gold-farm.md) with less work: about nine tenths of the gold for 30% less bedrock and a quarter fewer hoppers. It needs two players. One stands in the Nether half, the other hits in the overworld half. The two files belong together.

The rate of about 627,000 ingots per hour is calculated. On a local copy this farm made 648,000 per hour and the bigger one 709,000 in the same test, and the bigger one made 685,000 on a real server. The cheaper one has not run on a server yet, and nobody has built it by hand.

| | Gold farm | Cheaper |
|---|---|---|
| ingots per hour | 685,000 | about 627,000 (calculated) |
| bedrock to break | 104,000 | 73,000 |
| blocks to dig in the Nether, counted in one place | 1,197,000 | 756,000 |
| portals to light | 1,191 | 1,214 |
| hoppers | 3,578 | 2,706 |
| crafters | 644 | 480 |
| comparators | 774 | 582 |
| observers | 452 | 6 |
| blue ice | 870 | 0 |
| item filters to fill | 480 | 360 |

## Where to build

- It only works in the corner of the world border. Lowest corner of the overworld half: 29999931 56 29999871. Of the Nether half: 3750064 0 3750064.
- Any place in the Nether with x and z above 3,750,000 leads to the same corner of the overworld. A place with big caves needs less digging. The player and all portals have to be moved together, by whole chunks (16 blocks).
- The area in the Nether has to be nether wastes.

## Building it

- Nether half: rows of portals in the bedrock layer, with the columns above them open from the roof to the floor. The frames have no corners, and every obsidian top gets a bottom slab. Holding back lava took about 29,000 netherrack and covering cave floors about 33,000 slabs in the place where it was counted. These are not in the file.
- Don't build or dig anything within 24 blocks of the Nether player, except where the player stands.
- The files hold no items. Fill all 360 filters by hand: 24 with gold ingots (row 2 of the first floor) and 336 with gold nuggets. The top hopper gets 41 nuggets or ingots, and one renamed paper in each of the other four slots. The second hopper gets 64, and one renamed stick in each of the other four.
- The crafter beside each block crafter needs all nine slots switched off.
- In the storage, leave the places beside the crafters in rows 2, 4 and 6 empty. Redstone dust there would connect to the other dust and no longer point at the crafter.
- Put empty shulker boxes into the double chests at y 65 (z 29999871 and 29999882) and at y 70 (z 29999882), on both sides. Fill z 29999871 and y 70 first, those loaders do most of the work.

The full boxes arrive in two stacks of three double chests at x 29999960 to 29999963, y 56, 58 and 60, z 29999881. They open to the south.

## Using it

- Player 1 stands in the Nether at 3750200.5 2 3750200.5.
- Player 2 stands in the killing chamber at 29999962.5 145 29999957.5, with an armor stand on the floor in front, and hits it every 0.6 seconds.
- The hitting player needs a sword with Smite V, Sweeping Edge III and Looting III, a golden helmet, and Strength II from the beacon.
- Difficulty easy. Set the simulation distance to 10 for ten seconds with both players in place, then to 8.
- A normal server without optimization mods slows down and makes less.

## Tested and not tested

Tested on a local copy with optimization mods, simulation distance 8. The copy ran slower than 20 ticks per second, so the rates are converted from game ticks.

- Whole farm for 4,000 ticks with the nugget hoppers full from the start: no mob got out of the chamber and the player wasn't hurt. 0.7% of the gold ran past the filters and burned.
- Storage alone at full load for 3,000 ticks: nothing burned.
- Nearly full boxes through all six loaders: 234 boxes in 4,000 ticks, none lost or stuck.
- Nether half in natural terrain, mostly basalt deltas, with only the needed blocks dug: same number of piglins.

Not tested: hours of running, a real player's client, a real server.

## Materials

### Nether half

| | Gold farm | Cheaper |
|---|---|---|
| bedrock to break | 104,000 | 73,000 |
| columns to open from the roof to the floor | 15,700 | 9,700 |
| obsidian | 19,106 | 19,099 |
| smooth stone slab | 8,673 | 7,544 |
| portals to light | 1,191 | 1,214 |
| glass | 9 | 9 |

### Overworld half with the killing chamber and its beacon

| | Gold farm | Cheaper |
|---|---|---|
| smooth stone | 5,549 | 4,835 |
| glass | 6,146 | 4,750 |
| hopper | 3,578 | 2,706 |
| redstone dust | 2,686 | 2,164 |
| repeater | 808 | 612 |
| comparator | 774 | 582 |
| crafter | 644 | 480 |
| redstone torch | 492 | 370 |
| barrel | 486 | 366 |
| observer | 452 | 6 |
| blue ice | 870 | 0 |
| gold block (or iron block) | 164 | 164 |
| ladder | 113 | 89 |
| water source | 100 | 76 |
| oak trapdoor | 36 | 36 |
| chest | 24 | 24 |
| obsidian | 10 | 10 |
| smooth stone slab, shulker box, redstone block, piston, dispenser | 6 each | 6 each |
| iron bars, lava | 4 each | 4 each |
| crimson fence gate | 2 | 2 |
| oak door, beacon | 1 each | 1 each |

Not counted: the items in the filters, empty shulker boxes and a few armor stands.

Smooth stone has no function of its own here except beside the portal of the chamber. Cobblestone or any other full block that isn't slippery works in its place.
