# Melon and pumpkin farm: how to build it

A 9 x 9 checkerboard of stems and empty dirt. Every empty spot has up to 4 stems around it and a piston above it. 10 observers watch 10 of the stems. When one of those stems changes, all 40 pistons strike once and break whatever has grown. Hoppers under the soil bring everything to one double chest. No player is needed, but the area must be loaded.

Size: 11 long, 11 wide, 5 high. It stands on flat ground, nothing to dig. It needs open sky, because the stems get their light through the glass. No torches needed.

## Building order

Layer numbers are those of the Litematica file, layer 1 stands on the ground. The chest is on the south side. Row 1 is the northern row. You work from north to south, walking backwards.

1. Layer 1: place the double chest, then the hoppers. All point west, only the western column points south towards the chest. Sneak while you place them, and start at the chest: each new hopper goes against the one it feeds.
2. Place 4 dirt around the middle hopper (layer 2) and pour the water in between. Sneak, or the hopper opens. Do this before you plant anything. In one test the water missed the hole and washed away the plants.
3. Layer 3, the ring of planks: stack 3 blocks at a corner, go around the north, west and east side from there, then remove the lower helper blocks. Leave the south side open for now.
4. Now row by row, starting at the north. Stand on the hoppers of the next row.
   - Sneak and place the dirt. Hoe only the blocks that carry a stem, and plant them. Pumpkins go in rows 2, 4, 6 and 8, melons in rows 1, 3, 5, 7 and 9.
   - Close the roof above this row (layer 4). For the first block put a helper block on the northern ring. Place the glass and planks first, then the pistons between them.
   - Pistons must point down. Stand close and look steeply up at the side of the neighbouring block, then they do.
   - Rows 4 and 6 have 5 observers each. Put planks there for now.
   - For row 9 you stand on the ground outside.
5. Close the south side of the ring.
6. Climb onto the roof. Break the 10 helper planks in rows 4 and 6 and put an observer into each hole while you look down. Its face must point down at the stem.
7. Place the 47 redstone dust on the roof. The pistons strike a few times, that is normal.

If a stem is missing later, take off the glass above or beside it and plant again from the roof.

## More than one

Build the same file again 10 blocks further east. The two modules share one wall of the ring, and each keeps its own chest. Don't stack them on top of each other, the lower one would get no light.

## Rate

One module gives about 900 melon slices and 195 pumpkins per hour, once all stems are full grown. The mean of 4 test runs of one hour each, which ranged from 844 to 958 slices and 173 to 216 pumpkins. Growth alone would allow about 430 fruits per hour, about 375 arrive. The rest is lost because a grown fruit waits about half a minute for the next strike.

Farmers buy whole melons, so craft 9 slices into 1. The hour's harvest is then 100 melons and 195 pumpkins, worth about 57 emeralds at 4 melons or 6 pumpkins each.

From seeds it starts slowly: a few fruits in the first 20 minutes, about two thirds of the full rate after 30 to 40 minutes. Bone meal on the stems shortens that.

The double chest holds a bit more than 3 hours. When it is full, the hoppers fill up and later fruit is lost, but nothing breaks. After you empty it, it goes on.

## Tested

Local copy of 26.3 with Fabric and Carpet.

- Rate: 4 runs of 72,000 ticks. Nothing stayed on the ground, no stem was lost.
- Built block by block with normal block updates in the order above, from seeds on dry soil. Hoppers, roof and dust came out as in the file, and it ran. A fake player poured the water, placed one piston from below and one observer from above, and all three came out right.
- Chest full for 20 minutes, then emptied, then a server restart: it went on.
- 3 Minecraft days on Hard with over 70 mobs around it: no damage, normal rate.
- Two modules side by side with the time frozen: normal rate per module. So it also runs on a server with frozen time.
- About 2 ms per tick for the whole test server.

Not tested: servers with speed mods, a complete build by a real player, bone meal on the stems, and selling to farmers.

## Materials

| Item | Count | Stacks | Note |
|---|---|---|---|
| Hopper | 81 | 1.3 | 405 iron, 81 chests |
| Dirt | 80 | 1.3 | 40 of them become farmland |
| Jungle planks | 54 | 0.8 | Take 15 more as helper blocks |
| Redstone dust | 47 | 0.7 | |
| Piston | 40 | 0.6 | Normal ones, not sticky |
| Melon seeds | 20 | 0.3 | |
| Pumpkin seeds | 20 | 0.3 | |
| Glass | 17 | 0.3 | |
| Observer | 10 | 0.2 | |
| Chest | 2 | | |
| Water bucket | 1 | | |

Tools: hoe, axe.
