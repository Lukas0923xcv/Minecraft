# Fast shulker shell farm

You stand in a small cell in the middle and do nothing. Around you 32 places for shulkers hang from the lowest layer, each over a narrow shaft. The shulkers see you through low windows and shoot, the bullet turns round in the shaft and hits the shulker that fired it. A shulker that is hit teleports away and leaves a new one behind. The extra shulkers climb through three wide layers of scaffolding and slabs and end in one of four pits on top. In each pit 24 minecarts share one block and crush them within a few seconds. Hopper carts under the pits collect the shells.

There is no redstone and it runs by day and night. Size 37 x 37 blocks, 28 high, 9,359 blocks. About 8,500 of them are flat layers of slabs and scaffolding. One player. Building effort: 4 of 5, because of the amount.

## Rate (26.3, counted in the chests)

| Test | Time | Shells | Per hour |
|---|---|---|---|
| Local, no mods | 4 hours | 5,817 | 1,454 |
| Local, no mods, player pushed to one side of the cell | 4 hours | 5,663 | 1,416 |
| Local, with speed mods | 4 hours | 5,641 | 1,410 |
| Real server with speed mods, monsters around, 20 TPS | 10 minutes from the start | 213 | 1,278 |

Single windows of 10 minutes gave 1,056 to 1,722 per hour. For comparison: the [big shulker shell farm](big-shulker-shell-farm.md) makes about 300, the farm in https://youtu.be/15YdQ8AzfKc about 1,280.

The shooting shulkers never died out in these runs. On average 8 of the 32 places are filled.

## Where to build

Over deep water, for example an ocean, with the lowest scaffolding layer (layer 13 of the file, counted from 1) at least 13 blocks above the surface. Or in the air, with 18 or more empty blocks under that layer. Shulkers can sit on solid ground within 8 blocks of where they are, and the first ones start 8 blocks below that layer. Keep land, trees and other builds at least 10 blocks away on all sides. The difficulty must not be Peaceful.

The 23 scaffolding legs in the file are 12 long. Make them longer down to solid ground.

Put a lightning rod on a pillar 10 to 20 blocks beside the farm, under open sky, because lightning destroys minecarts. I haven't tested the rod with this farm.

## Building order

1. The 23 legs. Climb them to build.
2. The lowest scaffolding layer (layer 13) with the 32 planks in it. Work outwards from the legs, or it falls. Leave out the planks until the scaffolding around them stands.
3. The shafts below it: top slabs as walls, 5 deep, string on the bottom, a top slab under the string. The windows are white carpet on a top slab. Litematica shows them. Don't replace them with string or glass.
4. The cell in the middle: 4 upside-down stairs, soul sand on them, soul fire on the sand, a top slab with carpet as the roof. Leave out the stonecutter, you place it when you go in.
5. The layers above, from the bottom up: one empty layer, bottom slabs, scaffolding. The planks in the slab layers carry the next scaffolding, so place them first.
6. The four pits on top, see below.
7. Take away your own towers.

Check slabs (top or bottom half) and stairs with Litematica's verifier. A wrong slab gives shulkers a place to sit.

## The four pits

1. Chest, hopper pointing to it, rail on the hopper, a top slab at both ends of the rail. Put a hopper minecart on the rail.
2. The plank above it, the slabs around it, and the ring of 4 bottom slabs around the block above the plank. That block is the pit.
3. Put dirt into the pit and a rail on the dirt. Put dirt at both ends of that rail and on one long side. On the other long side place a dispenser that points to the rail.
4. Put 24 minecarts into the dispenser (it holds 9 at once) and press a button on it 24 times. All carts end up on the one rail.
5. Break the dirt under the rail through the half block gap at the side. The rail pops off and all 24 carts drop into the pit.
6. Take away the dispenser, the dirt, the rail item. The pit must hold only carts, a rail left inside keeps shulkers out.

Clicking the rail by hand doesn't work after the first cart, because the click then hits the cart.

## Getting the shulkers

In an End city, place a boat directly beside a shulker, it is pulled in. Pull the boat with a lead into the End's exit portal. It arrives at the world spawn with the shulker inside. The Minecraft Wiki describes a happy ghast as the cheapest carrier: https://minecraft.wiki/w/Tutorial:Shulker_farming

Bring three. In the tests three shulkers filled the farm in 14 of 15 starts, one shulker in 9 of 16. If all are gone after 5 minutes, start again with new ones.

1. Place three bottom slabs 9 blocks below the lowest scaffolding layer, about 6 blocks from the middle in both directions, for example at (6, 6), (-6, 5) and (6, -5).
2. Release one shulker on each. In the tests they were put there by command, the boat was tested for the [big shulker shell farm](big-shulker-shell-farm.md) only.
3. Go into your cell. They teleport up into the farm.
4. Take the slabs away once the farm runs. After 5 to 10 minutes it is full.

If a shulker sits still somewhere outside the shafts, break the block it is on.

## Going in and out

Wear armor with Protection IV and take food. A few stray bullets hit you, about 5 to 10 per hour, and they are strong enough to kill:

| Player | Result |
|---|---|
| Hard, diamond armor with Protection IV, not eating | alive after 2 hours with 16 of 20 health, lost 8 in all |
| Easy, no armor, not eating | dead after a bit less than 1 hour |

1. Climb the scaffolding in the middle until your head touches the slab.
2. Take the stonecutter, look straight down, hold jump and the right mouse button. The stonecutter lands under your feet within a second.
3. Stay there. You can look anywhere.
4. To leave, look down and break the stonecutter with a pickaxe. Let go of the button at once, or you also break the scaffolding.

The farm stops while you are away and goes on when you return. It kept its shulkers and all 96 carts through a server restart.

One chest holds 1,728 shells. All four are full after about 4 to 5 hours, empty them before that. They stand on top of the farm. With full chests for 10 minutes the farm kept its shulkers and went on after emptying.

## Tested and not tested

Tested with a fake player and skipped time: the runs in the table, a server restart, full chests, placing the whole farm block by block (all 9,359 blocks stayed), 31 starts, getting in and out of the cell, filling one pit with 24 carts. The run on the real server took 10 minutes in real time.

Not tested: a real player building it, shulkers from boats, thunderstorms, more than 4 hours without a break.

## What failed first

- Fence posts and trapdoors as shaft walls: about half of the bullets missed. Walls with a full top reach about 90%.
- Single shulker places instead of groups: they emptied after 20 to 40 minutes.
- Layers with 16 or 17 blocks to each side instead of 18: died out after 20 and 40 minutes.
- An open cell: stray shulkers pushed the player out. The soul fire keeps them away.
- Bigger layers or more places: only 5 to 10% more in the calculation, so I left it at this size.

## Materials

| Item | Count | Stacks |
|---|---|---|
| Jungle slabs | 4,606 | 72 |
| Scaffolding | 4,516 | 70.6 |
| Jungle planks | 143 | 2.2 |
| White carpet | 37 | |
| String | 32 | |
| Jungle stairs | 4 | |
| Soul sand (plus flint and steel for the 4 soul fires) | 4 | |
| Hoppers | 4 | |
| Chests | 4 | |
| Rails | 4 | |
| Stonecutter | 1 | |

These are not in the Litematica file:

| Item | Count |
|---|---|
| Minecarts | 96 (480 iron) |
| Hopper minecarts | 4 |
| Shulkers | 3 (1 works about half of the time) |
| Spare stonecutter and a pickaxe | 1 each |
| Dispenser, button, 1 more rail, about 10 dirt, for filling the pits, you get them back | 1 each |
| Lightning rod | 1 |
| Scaffolding for your own towers | about 64 |
| Armor with Protection IV and food | 1 set |

The slabs need 2,303 planks, all wood together about 620 jungle logs. The scaffolding needs about 4,520 bamboo and 753 string. The [bamboo farm](bamboo-farm.md) makes that much bamboo in about an hour.
