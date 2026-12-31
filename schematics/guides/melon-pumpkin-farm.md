# Melon and pumpkin farm: how to build it

A 9 x 9 checkerboard of stems and empty dirt. Every empty spot has up to 4 stems around it and a piston above it. 10 observers watch 10 of the stems. When one of those stems changes, all 40 pistons strike once and break whatever has grown. A hopper minecart drives back and forth under the soil on a winding track and brings everything to one double chest. No player is needed, but the area must be loaded.

Changed on 31.12.2026: one minecart on rails replaces 78 of the 81 hoppers. That saves about 340 iron and 150 logs, the rate is the same. An older farm with the hopper floor keeps working, don't rebuild it.

Size: 11 long, 11 wide, 6 high, the lowest layer is in the ground: 16 single holes. The rest stands on flat ground. It needs open sky, because the stems get their light through the glass. No torches needed.

## Close the track first

**Spiders can stop this farm.** The track lies in a gap 1 block high that is open to the sides. If a spider walks in, it can stop the minecart, and then nothing is collected until you remove the spider and set the cart on the end of the track again. It happened on a real server and in three local runs.

The file doesn't have the fix yet. When everything runs, close the gap on all four sides: a ring of 38 full blocks in layer 2, directly below the ring of planks. Take 36 planks or cobblestone and 2 glass, and put the glass above the double chest so that it still opens. To reach the chest, dig away the ground in front of it, on the south side. With the ring the farm ran for three Minecraft days with nights and nothing got in. The digging is my suggestion and wasn't part of that test.

## Building order

Layer numbers are those of the Litematica file. Layer 1 is the top layer of the ground, layer 2 stands on it. The chest is on the south side. Row 1 is the northern row. You work from north to south, walking backwards.

1. Layer 1, in the ground: dig the 16 holes. Set the 11 redstone blocks, the double chest and the 3 hoppers in row 9. Two hoppers point west, the last one points south into the chest. No redstone block may touch a hopper, it would lock it.
2. Layer 2: the 2 planks at both ends of the track, then the rails. Start in row 1 at the west end and follow the track to its end in row 9, one rail after the other, then the curves form by themselves. Powered rails go where Litematica shows them: one at each end and two in every row.
3. Layer 4, the ring of planks: stack 3 blocks at a corner, go around the north, west and east side from there, then remove the lower helper blocks. Leave the south side open for now.
4. Now row by row, starting at the north. Stand on the rails of the next row.
   - Place the dirt (layer 3). In the middle of row 5 comes a bottom slab with a bucket of water in it. Hoe only the blocks that carry a stem, and plant them. Pumpkins go in rows 2, 4, 6 and 8, melons in rows 1, 3, 5, 7 and 9.
   - Close the roof above this row (layer 5). For the first block put a helper block on the northern ring. Place the glass and planks first, then the pistons between them.
   - Pistons must point down. Stand close and look steeply up at the side of the neighbouring block, then they do.
   - Rows 4 and 6 have 5 observers each. Put planks there for now.
   - For row 9 you stand on the ground outside. Before its last dirt goes in, set the hopper minecart on the last rail at the east end, beside the plank. It starts by itself. In the middle of the track it doesn't start.
5. Close the south side of the ring.
6. Climb onto the roof. Break the 10 helper planks in rows 4 and 6 and put an observer into each hole while you look down. Its face must point down at the stem.
7. Place the 47 redstone dust on the roof. The pistons strike a few times, that is normal.

If a stem is missing later, take off the glass above or beside it and plant again from the roof.

## More than one

Build the same file again 10 blocks further east. The two modules share one wall of the ring, and each keeps its own chest. Don't stack them on top of each other, the lower one would get no light.

## Rate

One module gives about 900 melon slices and 175 pumpkins per hour, once all stems are full grown. That is the mean of 12 farms in one run of an hour (slices, 768 to 972). In a direct comparison two farms of this version gave 821 and 911 slices and 173 and 164 pumpkins, two old ones 899 and 931 slices and 184 and 181 pumpkins, so about 94%. The rest is lost because a grown fruit waits about half a minute for the next strike.

Farmers buy whole melons, so craft 9 slices into 1. The hour's harvest is then 100 melons and 175 pumpkins, worth about 54 emeralds at 4 melons or 6 pumpkins each.

From seeds it starts slowly: a few fruits in the first 20 minutes, about two thirds of the full rate after 30 to 40 minutes. Bone meal on the stems shortens that.

The double chest holds a bit more than 3 hours. When it is full, the minecart fills up and later fruit is lost, but nothing breaks. After you empty it, it goes on.

## Tested

Local copy of 26.3 with Fabric and Carpet.

This version (31.12.2026):

- 14 farms for one hour, 13 of them built block by block with normal block updates: no block differed from the file and no cart stood still.
- A full cart, which rolls worse: it kept going for 20 minutes. With only 4 powered rails in the whole track it got stuck, so don't leave any out.
- Chest full for 30 minutes, then emptied, then a server restart: it went on.

The old version with the hopper floor, same soil, pistons and roof:

- Rate: 4 runs of 72,000 ticks. Nothing stayed on the ground, no stem was lost.
- A fake player placed one piston from below and one observer from above, both came out right.
- Chest full for 20 minutes, then emptied, then a server restart: it went on.
- 3 Minecraft days on Hard with over 70 mobs around it: no damage, normal rate.
- Two modules side by side with the time frozen: normal rate per module. So it also runs on a server with frozen time.
- About 2 ms per tick for the whole test server.

On a real server with speed mods, 30.12.2026: 183 slices and 52 pumpkins in 10 minutes, 107 and 38 in the same local test (growth is random).

On a real server with speed mods, 31.12.2026, this version: 730 melon slices and 180 pumpkins per hour, until a spider stopped the minecart at night (see the warning at the top).

Not tested: a complete build by a real player, bone meal on the stems, and selling to farmers.

## Materials

| Item | Count | Stacks | Note |
|---|---|---|---|
| Dirt | 80 | 1.3 | 40 of them become farmland, 16 come from the digging |
| Rail | 61 | 1.0 | 24 iron |
| Jungle planks | 56 | 0.9 | Take 15 more as helper blocks |
| Redstone dust | 47 | 0.7 | |
| Piston | 40 | 0.6 | Normal ones, not sticky |
| Powered rail | 20 | 0.3 | 24 gold ingots (6 per 6 rails) |
| Melon seeds | 20 | 0.3 | |
| Pumpkin seeds | 20 | 0.3 | |
| Glass | 17 | 0.3 | |
| Redstone block | 11 | 0.2 | 99 dust |
| Observer | 10 | 0.2 | |
| Hopper | 3 | | |
| Chest | 2 | | |
| Slab, any | 1 | | Holds the water |
| Water bucket | 1 | | |
| Minecart with hopper | 1 | | Not in the Litematica file |

Tools: hoe, axe, shovel.
