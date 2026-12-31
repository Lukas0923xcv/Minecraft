# Honey and honeycomb farm: how to build it

Changed on 31.12.2026: a new, smaller design with 127 blocks instead of 288 and about the same rate. It is the [big honey farm](big-honey-farm.md) at a length of 6. Instead of 9 observers, 5 comparators and 18 hoppers it has 1 observer, 1 comparator, 2 hoppers and a hopper minecart. It needs 24 hives instead of 14.

A lane 6 long and 1 wide runs between two walls of beehives, two hives high. Behind every hive is a dispenser. The north wall is sheared and gives honeycombs, the south wall fills glass bottles, and 4 honey bottles make 1 honey block. A hopper minecart runs under a floor of cherry leaves and collects everything through it into one double chest. No player is needed, but the area must be loaded.

Size: 10 long (east to west), 7 wide, 6 high, and 5 holes in the ground 1 deep.

Build it in the Nether if you want the full rate in a normal world. Bees never rest there. In the Overworld they stay at home at night and in rain.

## Rate

| Where | Honeycombs per hour | Honey bottles per hour |
|---|---|---|
| Nether, any time | 328 (old version, measured earlier: 320) | 68 (17 honey blocks) |
| Overworld, always day, no rain | 328 (old version in the same test: 352) | 65 (old version: 65) |

With normal nights the old version gave a bit less than half of that, and nothing in rain.

## Building order

The lowest layer of the file lies in the ground.

1. Dig 5 holes at the lowest layer: 2 for the hoppers, 2 for the double chest, 1 for the redstone block in the middle. Place them. Both hoppers point into the chest. Leave the space above the chest open, that is where you open it.
2. The powered rails, with one cobblestone at each end.
3. Put the hopper minecart on the rail at one end, beside the end block. It starts by itself and must run back and forth. In the middle of the track it doesn't start.
4. The leaves on top of the rails: click the top of a rail with cherry leaves, taken with shears from a cherry tree. Flowering azalea leaves work the same. Other leaves don't, bees ignore them. You stand on them for the next steps. The lane is the inside.
5. Dispensers, from the lane. Put one temporary block behind the hives' place to start the lower row, then click the side of the last dispenser. The upper ones go on top of the lower ones. Look at the wall straight on, all must face you. Sneak while you click.
6. The dispensers can be filled now or later from outside (next section).
7. Hives, from the lane, sneaking, against the dispensers. The openings face you.
8. Observer: stand on the ground outside the west end, look up at the upper hive of the end and click its side. The face looks at the hive.
9. The other blocks at the ends, the glass above the hives and over the lane, and the dust on the upper dispensers. Leave two blocks of glass open at the west end, at the height of the hives, until the bees are in.
10. At the south east corner. Comparator: stand on the glass above the last hive, look east and down, and click the block beside the hive. Its two torches point away from the hive. Don't click it again. Repeater: stand on the block south of it and look north. Don't click it again. Then the dust.

## Filling it

- North wall: at least 1 pair of shears in each dispenser.
- South wall: glass bottles, best the same number in all 9 slots. Exception: the upper dispenser at the east end, next to the comparator, gets shears. It must never run empty, because its hive gives the signal for the whole wall.

## Bees

1. Bring bees in a hive or nest taken with Silk Touch, at night when all are home. It can go through a portal, the bees stay in the item.
   - Put all hives of the lower rows in first. A free place in a lower row is a hole to the outside, and bees leave through it.
   - Leave one or two places free in the upper row of the south wall for the nests.
   - Walk in, close the glass behind you, then place the nest there. In the Nether the bees fly out at once.
   - Or lead wild bees in with a flower in your hand.
2. Breed the bees: click two of them with a flower, again after 5 minutes. They find the free hives by themselves, 3 per hive. 72 bees fill the farm.
3. Bring at least some bees into the upper hives at the ends. When all hives are full this is done by itself.
4. Going out: in the Overworld go at night, all bees are home then. In the Nether some always fly. When the glass was open for 3 seconds, 2 to 14 bees got out. So leave quickly and breed a few more than you need, or wait until few are near that end.

## Using it

- Empty bottles come back into the chest too, about 45 per hour. The south wall fires all at once, and hives that aren't full only throw their bottle out. Put them back into the dispensers.
- An empty dispenser jams nothing. Fill it again when you like.
- Crafting honey blocks gives the glass bottles back.
- A full chest breaks nothing. It goes on when the chest has space.

In the Overworld, put a lightning rod on the ground about 8 blocks away. Lightning can kill bees and destroy the minecart.

For more, build it again with a free row in between.

## Tested

Local copy of 26.3 with Fabric and Carpet, 31.12.2026, all 24 hives full of bees at the start.

- Rates: 45 minutes of game time in constant day beside the old version, 37 minutes in the Nether on Hard with about 115 mobs around. Before that a start phase of 7 minutes.
- Monsters in the Nether, all others removed each second so that there was always room for new ones: none in the lane in 700 seconds, 5 in a lane with dirt and flowers beside it.
- The 14 long version of the same farm was built with normal block updates and came out as in the file.
- Bees by hand, bees through a portal, full chest and restart were tested with the older versions of this farm and the [big honey farm](big-honey-farm.md).
- About 1 ms per tick for the whole test server.

On a real server with speed mods, 31.12.2026, this version, flat desert, Easy: 162 honeycombs and 31 honey bottles in the first 33 minutes, always day, 165 and 34 in the same local test.

Not tested: nights and rain with this version, a complete build by a real player, and two farms side by side.

## Materials

127 blocks.

| Item | Count | Note |
|---|---|---|
| Beehive | 24 | 72 honeycombs and 144 planks. Bee nests taken with Silk Touch work too |
| Dispenser | 24 | 24 bows, 168 cobblestone, 24 redstone dust |
| Glass | 24 | |
| Redstone dust | 21 | |
| Cobblestone | 14 | Any full block works |
| Powered rail | 6 | |
| Cherry leaves | 6 | Taken with shears. Flowering azalea leaves work too, other leaves don't |
| Hopper | 2 | |
| Chest | 2 | |
| Observer | 1 | |
| Comparator | 1 | |
| Repeater | 1 | |
| Redstone block | 1 | |

Not in the Litematica file: 1 hopper minecart, and in the Overworld 1 lightning rod.

For running it:
- 13 shears, one for each dispenser of the north wall and one for the upper dispenser at the east end of the south wall.
- Glass bottles for the other 11 dispensers. 16 in every slot is 1,584 bottles. You can start with far fewer.

Bees: 72 fill all hives. 4 to 6 are enough to begin, plus flowers to breed them.

Not enough honeycombs for 24 hives? Start with fewer and close the gaps with any block. The upper hive at the west end of the north wall and the upper hive at the east end of the south wall must be there and must have bees.
