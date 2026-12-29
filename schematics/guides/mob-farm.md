# Mob farm for gunpowder, arrows and bones

Three dark floors high in the air. Each has one slit across the middle, lined with open trapdoors. Mobs think an open trapdoor is ground, walk onto it and fall 32 to 38 blocks onto hoppers. You stand on a scaffolding above the farm and do nothing. No water, no redstone, no clicking, no mobs to bring.

Size 21 x 74 x 21 blocks, 2,397 blocks, 1,680 of them cobblestone. One player, who only has to be there. Building effort: 3 of 5. The parts are simple, but there are many blocks and you work high up.

## Rate (26.3, measured locally, in the chests)

| Item | Per hour |
|---|---|
| gunpowder | about 900 |
| rotten flesh | about 820 |
| arrows | about 770 |
| bones | about 720 (2,160 bone meal) |

That is the mean of two ocean worlds over a full day and night each. The four chests hold about 4 hours.

It gives no string and no XP. String comes from spiders, and spiders cling to the walls and block the farm, so the carpets stop them from spawning. The [piglin bartering farm](piglin-bartering-farm.md) gives about 1,000 string per hour. For XP use the [enderman farm](enderman-farm.md).

## Where to build

Above an ocean, at least 130 blocks away from land. On land the rate falls to about 700 items per hour at night, if hills nearby reach into your range. In one test on plains the mean over a day and night was 2,170 items per hour instead of 3,150. By day it was the same as over the ocean.

Put the lowest layer of the file at Y 123, so that your feet are at Y 194 at the top. Everything down at the sea is then more than 128 blocks away from you, and no mobs spawn there or in the caves while you wait. If you build lower, those mobs take the farm's places.

Don't build much higher either. The higher the farm, the fewer mobs spawn.

## Building order

1. Build a scaffolding column from the ground up to the height of the roof. It stands beside the farm and is your way up. The farm hangs on it. On water, start with a block on the sea floor.
2. The storage: four double chests above each other, with a hopper between them. Each hopper points down.
3. The hopper floor, 3 x 18. Start with the middle row at the chest. All middle hoppers point to the chest, the two outer rows point to the middle row. Sneak and click on the hopper it should point to.
4. The first floor, 32 blocks above the hoppers. The slit is one block wide and stays open. Then the outer wall, 2 blocks high, then the next floor. All three floors are the same. [`bone-arrow-farm-one-floor`](../parts/bone-arrow-farm-one-floor.litematic) has one floor alone, you need 3.
5. The trapdoors: click on the side of the southern edge of the slit, then open each one. They must hang open along the edge. Upper or lower half doesn't matter.
6. The carpets, 36 per floor, in every third block as in the file. If one is missing, spiders come.
7. The roof of bottom slabs, with one full block in the middle. Mobs spawn on full blocks and top slabs, so use bottom slabs only.
8. The upper scaffolding, 23 high, on the full block in the middle of the roof. The 4 blocks at the top keep phantoms away, they only come when you stand under open sky.
9. Remove all torches inside. The farm starts when you are at the top.

Put torches on each floor while you build. A fall is death here, so wear Feather Falling boots or carry a water bucket.

## Using it

Climb to the top of the upper scaffolding and stay there. Any other spot is worse: closer than 24 blocks nothing spawns, and further than 32 blocks the mobs stop walking.

To empty the chests, climb down the lower scaffolding. All four can be opened from it. If the chests and hoppers are full, new items are lost after 5 minutes, but the farm keeps running and recovers when you empty it.

If skeletons gather at the slits by day, light gets in from above. Look for a gap in the roof.

## Tested and not tested

Tested on a local 26.3 server with Carpet, on Hard, with an idle fake player and skipped time:
- Two ocean worlds, 24 minutes each, day and night: 3,110 and 3,220 items per hour.
- One plains world, 24 minutes: 2,170 items per hour, see above.
- A flat world: 3,170 per hour at noon, 3,390 at night.
- A server restart, full chests and hoppers, then emptying them.
- 5 minutes at the chests in survival with the farm running: no damage. No block was damaged by creepers.
- Wide slits, a cross of slits, 4 floors and wider floors. None gave clearly more for the extra work.
- 2 to 5 ms per tick for the test server.

Not tested: building it by hand, the climb, phantoms, Easy and Normal, and servers with speed mods.

## Materials

In the Litematica file:

| Item | Number | Stacks |
|---|---|---|
| cobblestone | 1680 | 26.2 |
| cobblestone slab | 419 | 6.5 |
| white carpet | 108 | 1.7 |
| scaffolding | 71 | 1.1 |
| hopper | 57 | 0.9 |
| jungle trapdoor | 54 | 0.8 |
| chest | 8 |  |

The cobblestone and slabs together take 1,890 cobblestone (30 stacks). The trapdoors take 162 jungle planks (41 logs). The hoppers and chests take 285 iron ingots and 520 planks (130 logs). The carpets take 72 wool. Any carpet colour works.

Not in the file:

| Item | Number | For |
|---|---|---|
| scaffolding | about 60 plus the depth of the water | from the sea floor up to the lowest chest |
| torch | about 10 | light while you build, removed at the end |
