# Big honey farm: how to build it

A garden lane 14 long and 1 wide runs between two walls of beehives, two hives high. Behind every hive is a dispenser. A hopper minecart runs under the dirt and collects everything through it into one double chest. No player is needed, but the area must be loaded.

There are two files, pick one:

- [`big-honey-farm_300-honeycombs-and-62-honey-bottles-per-hour_medium`](../big-honey-farm_300-honeycombs-and-62-honey-bottles-per-hour_medium.litematic): north wall honeycombs, south wall honey bottles. 310 blocks.
- [`big-honeycomb-farm_580-honeycombs-per-hour_medium`](../big-honeycomb-farm_580-honeycombs-per-hour_medium.litematic): honeycombs only, simpler. 307 blocks.

Size: 18 long (east to west), 7 wide (5 for combs only), 6 high, and 5 holes in the ground 1 deep.

Build it in the Nether. Bees never rest there. In the Overworld they stay at home at night and in rain, and the farm gives a bit more than a third over a day, and nothing in rain (measured with the [honey farm](honey-farm.md)).

## Rate

Items per hour in the chest.

| Where | Honey and combs | Combs only |
|---|---|---|
| Nether, any time | 773 combs and 142 honey bottles (35 honey blocks) | 1,560 combs |
| Overworld, always day, no rain | 786 combs and 168 honey bottles (42 honey blocks) | 1,576 combs |
| Overworld with normal nights, no rain | 297 combs and 62 honey bottles (15 honey blocks) | 579 combs |

For comparison, the [honey farm](honey-farm.md) has 288 blocks and gives 320 combs and 64 honey bottles in the Nether.

## Building order

The lowest layer of the file lies in the ground.

1. Dig 5 holes at the lowest layer: 2 for the hoppers, 2 for the double chest, 1 for the redstone block in the middle. Place them. Both hoppers point into the chest. Leave the space above the chest open, that is where you open it.
2. The powered rails, with the block at each end and the cobblestone beside them.
3. Put the hopper minecart on the rail at one end, beside the end block. It starts by itself and must run back and forth. In the middle of the track it doesn't start.
4. The dirt on top of the rails. You stand on it for the next steps. The lane is the inside.
5. Dispensers, from the lane. Put one temporary block behind the hives' place to start the lower row, then click the side of the last dispenser. The upper ones go on top of the lower ones. Look at the wall straight on, all must face you. Sneak while you click.
6. The dispensers can be filled now or later from outside (next section).
7. Hives, from the lane, sneaking, against the dispensers. The openings face you.
8. Flowers on the dirt and one button on each upper hive of the north wall, above every flower. The buttons keep monsters from spawning on the dirt. Torches don't do that in the Nether.
9. Observers: stand on the ground outside the end, look up at the upper hive of the end and click its side. The face looks at the hive.
10. The other blocks at the ends, the glass above the hives and over the lane, and the dust on the upper dispensers. Leave two blocks of glass open at the west end, at the height of the hives, until the bees are in.
11. Only for the honey file, at the south east corner. Comparator: stand on the glass above the last hive, look east and down, and click the block beside the hive. Its two torches point away from the hive. Don't click it again. Repeater: stand on the block south of it and look north. Don't click it again. Then the dust.

## Filling it

- North wall: at least 1 pair of shears in each dispenser. For combs only, both walls.
- South wall in the honey file: glass bottles, best the same number in all 9 slots. Exception: the upper dispenser at the east end, next to the comparator, gets shears. It must never run empty, because its hive gives the signal for the whole wall.
- With only one stack of 64 in one slot per dispenser, the wall gave 80 honey bottles per hour instead of 147 in the same test.

## Bees

1. Bring bees in a hive or nest taken with Silk Touch, at night when all are home. It can go through a portal, the bees stay in the item.
   - Put all hives of the lower rows in first. A free place in a lower row is a hole to the outside, and bees leave through it.
   - Leave one or two places free in the upper row of the south wall for the nests.
   - Walk in, close the glass behind you, then place the nest there. In the Nether the bees fly out at once.
   - Or lead wild bees in with a flower in your hand.
2. Breed the bees: click two of them with a flower, again after 5 minutes. They find the free hives by themselves, 3 per hive. From 24 bees to a full farm took about one hour with steady feeding. More bees than 168 did no harm (tested up to 342).
3. Bring at least some bees into the upper hives at the ends. When all hives are full this is done by itself.
4. Going out: in the Overworld go at night, all bees are home then. In the Nether some always fly. When the glass was open for 3 seconds, 2 to 14 bees got out. So leave quickly and breed a few more than you need, or wait until few are near that end.

## Using it

- Empty bottles come back into the chest too, about 100 to 130 per hour. The south wall fires all at once, and hives that aren't full only throw their bottle out. Put them back into the dispensers.
- An empty dispenser jams nothing. Fill it again when you like.
- Crafting honey blocks gives the glass bottles back.
- A full chest breaks nothing. It goes on when the chest has space.

In the Overworld, put a lightning rod on the ground about 8 blocks away. Lightning can kill bees and destroy the minecart.

For more, build it again with a free row in between.

## Tested

Local copy of 26.3 with Fabric and Carpet, all hives full of bees at the start.

- Rates: 30 to 40 minutes of game time after a start phase of 7 minutes, with nights 3 full days. Nether on Hard with about 100 mobs around.
- Monsters in the Nether: with buttons none spawned in the lane in 700 seconds, without them 14. Everything else was removed each second, so there was always room for new ones.
- Both files built block by block with normal block updates: every block came out as in the file, and both ran.
- A fake player placed each awkward part from the spots named above (dispensers, hives, button, flower, observers, comparator, repeater), 14 of 14 came out right.
- A fake player placed two hives with 3 bees each and bred them to 22 bees in five rounds of clicks. None was lost when it left at night.
- Bees through a portal, with a fake player: two nests taken with Silk Touch at night, 5 bees in them, carried to the Nether and placed in the upper row of the south wall. All 5 were still there and became 11 in three rounds of clicking.
- With a free place in the lower row at least one bee got out in 25 of 25 tries, without one in 0 of 25.
- Full chest for 22 minutes and a server restart: all bees and the minecart were there, and it went on after the chest was emptied.
- South wall with 1 bottle per slot: it slowed down but didn't jam, and went on after a refill.
- Up to about 5 ms per tick for the whole test server in the Nether, about 1.5 in the flat world.

Not tested: servers with speed mods, a complete build by a real player, the lightning rod at this farm, and two farms side by side.

## Materials

| Item | Honey and combs | Combs only | Note |
|---|---|---|---|
| Beehive | 56 | 56 | 168 honeycombs and 336 planks. Bee nests taken with Silk Touch work too |
| Dispenser | 56 | 56 | 56 bows, 392 cobblestone, 56 redstone dust |
| Glass | 50 | 50 | |
| Cobblestone | 43 | 40 | Any full block works |
| Redstone dust | 40 | 40 | |
| Powered rail | 14 | 14 | |
| Dirt | 14 | 14 | |
| Dandelion | 14 | 14 | Any small flower works except wither roses and closed eyeblossoms |
| Jungle button | 14 | 14 | Any button works |
| Observer | 2 | 4 | |
| Hopper | 2 | 2 | |
| Chest | 2 | 2 | |
| Comparator | 1 | 0 | |
| Repeater | 1 | 0 | |
| Redstone block | 1 | 1 | |

Not in the Litematica files: 1 hopper minecart, and in the Overworld 1 lightning rod.

For running it:
- Shears, at least 1 for each dispenser that shears: 29 with honey, 56 for combs only. One pair lasts about 25 hours of full work, several pairs in one dispenser are used one after the other.
- Glass bottles for 27 dispensers (honey file only). 16 in every slot is 3,888 bottles and lasts more than half a day. You can start with far fewer, see the how-to.

Bees: 168 fill all hives. 4 to 6 are enough to begin, plus flowers to breed them.

Not enough honeycombs for 56 hives? The [honey farm](honey-farm.md) gives them in an hour or less in the Nether. Or start with fewer hives and close the gaps with any block. The upper hives at the ends with an observer or the comparator must be there and must have bees.
