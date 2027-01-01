# Dark hexagon megabase

Litematica files for Minecraft 26.3. The whole base is 301 x 301 blocks and 207 high, 798,239 blocks with walls one block thick. Items are in [materials.md](materials.md).

| File | What | Blocks |
|---|---|---:|
| hexagon-base-complete | everything | 798,239 |
| hexagon-base-1-storage-hall | storage below sea level | 44,628 |
| hexagon-base-2-island-base | foot of the island, below sea level | 59,570 |
| hexagon-base-3-island | island with crop hall | 378,293 |
| hexagon-base-4-sphere | the five storeys | 155,350 |
| hexagon-base-5-towers | towers and greenhouses | 160,398 |

## Placing

All files have the same box, so load any of them at the same origin. Use an ocean and set the origin to Y 43. The water surface is then at the right height, between layers 19 and 20 of the file. Where the sea floor is higher than Y 43, dig it out only for the storage hall and the shell around it.

Build the storage hall first. It lies below sea level, so wall it in and drain it before you place anything inside. The hollow part of the island outside the hall can stay full of sea water.

The torches inside the hollow walls stop mobs from spawning there. Place them before you close a wall.

## Storage

One line of hoppers runs past 192 filters, and each filter has five double chests. It moves about 9,000 items per hour.

1. Fill the filters before you put the gray glass in front of them (file layer 9, Y 52). Put 41 of the item in the first slot and one renamed stick in each of the other four slots. Only items that stack to 64 work.
2. Put the glass in, then the item frame with the same item. The items in the frames of the file are only examples.
3. Drop items into the row of double chests at the end of the south-east block, beside the beacon.
4. Everything without a filter, and everything whose chests are full, ends in the double chests at the end of the north-east block.

Don't drop anything in before all 192 filters are filled. An empty filter takes every item.

Shulker boxes are unloaded by hand. There is a wall of boxes for spare ones, but no unloader.

## Water lifts

There are four, from the storage hall to the garden. White light over the door means up, purple light means down. The signs in the doorways hold the water back. Every block of a lift column must be a water source (place kelp from the bottom to the top, then break it). The eight small item lifts in the storage blocks need the same. Hold sneak at the bottom of a down lift, because it ends on magma.

## Waterfalls and portals

Place the water on the steps of the four waterfalls, the falling part comes by itself. Light the two portals through the round hole. The frame behind it is 15 x 15 obsidian.

## Checked

The complete base was placed on a local vanilla 26.3 server and every block was updated: nothing fell off, no water or lava ran into a room, both kinds of lifts worked. The storage machinery was tested on its own with 198 kinds of items, 3,398 pieces: all of them ended in the right chests. The files were read back and match, but they have not been opened in Litematica itself.
