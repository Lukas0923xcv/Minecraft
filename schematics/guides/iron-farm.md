# Iron farm

9 rooms with 3 villagers, 3 beds and a zombie in a minecart each: 27 villagers and 9 zombies. A timer shows all zombies at the same moment, so all golems appear together. They end in lava at the bottom of two shafts.

Size 48 x 32 x 37 blocks. The file has blocks only, no mobs.

## What changed on 31.12.2026

This version makes as much iron as the first one with far fewer blocks. If you already built the first version, keep it.

| Block | Version 1 | Version 2 |
|---|---|---|
| Full blocks | 4,956 smooth stone | 1,556 cobblestone |
| Slabs | 252 | 1,075 |
| Fence gates | 186 warped | 156 jungle, 30 warped |
| Trapdoors | 27 spruce | 27 jungle |

Everything else is the same.

- The two shafts have no closed walls anymore. Six rows of blocks, each with two free layers in between, are enough because a golem is 2.7 blocks high.
- Floors are top slabs. Golems still spawn on them.
- Blocks behind the villagers that nobody needs are gone.

Don't leave out more. With only a low wall at the bottom, golems landed on top of it and the farm made half as much. Without the side walls of the rooms, golems walked out.

## Materials

1,556 cobblestone, 1,075 cobblestone slabs, 308 glass, 156 jungle fence gates, 30 warped or crimson fence gates, 132 redstone, 33 hoppers, 27 beds, 27 jungle trapdoors, 18 lava buckets, 10 repeaters, 9 rails, 8 chests, 2 comparators, 2 sticky pistons, 1 redstone block. For the mobs: 9 minecarts.

Water: 156 source blocks. In the long rows you can place every second one, the ones between fill in by themselves.

## Building it

- The shaft rows are at layers 8, 11, 14, 17, 20 and 23 of the file. They hang free, so start each one from a pillar and take the pillar away afterwards.
- The 30 fireproof gates are the ones next to the lava at the bottom. All others can be jungle.
- Place floor slabs in the upper half of the block, as in the file.
- Bring the mobs in through the back wall of each room, then close it. The zombie stays in its minecart on the rail and then doesn't despawn.
- Put exactly 50 of one item into one hopper of the clock.
- Glass where the schematic has glass: golems can't spawn on it.
- Build it over 100 blocks away from other villagers and beds.
- The villagers must be able to sleep. With `advance_time false` the farm stops after 20 minutes.

## Tests (31.12.2026, local copy without mods)

| Version | Iron per hour |
|---|---|
| Version 1, three Minecraft days | 2,797 |
| Version 2, four runs of two days | 2,802, 2,847, 2,877, 2,968 |

On a real server with speed mods version 1 made 2,676 per hour and version 2 made 2,730, measured over 10 Minecraft days. Nobody has built version 2 by hand yet.
