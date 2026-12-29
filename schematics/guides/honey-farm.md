# Honey and honeycomb farm: how to build it

A closed glass garden with flowers lies between two rows of hives. The 9 hives in the north are sheared by dispensers and give honeycombs. The 5 hives in the south fill glass bottles, and 4 honey bottles make 1 honey block. Hoppers bring everything to two double chests. No player is needed, but the area must be loaded.

Size: 11 long (east to west), 10 wide, 4 high, 261 blocks. It stands on flat ground, nothing to dig.

## Building order

South side first, because its dispensers are placed from below.

1. South side (the 5 comparator lines): the planks and the 5 pieces of glass inside the lines. Leave the row of the hives and hoppers empty.
2. South dispensers, they face down: stand on the ground where the hopper will be, look steeply up at the plank behind the dispenser's place and click it.
3. Comparators: stand in the same spot, look south and place each one. Its two torches point away from the hive. Don't click it again. Then the dust.
4. Both chests, then the two rows of hoppers. Start at the chests and sneak, each new hopper goes against the one it feeds.
5. The dirt, and the row of planks on the ground along the north side.
6. North dispensers: stand in the garden, look north and click the top of the planks. They face you.
7. All hives: stand in the garden and place them on the hoppers while sneaking. The openings face the garden.
8. Observers: stand on the next hive, look steeply down and place each one on its hive. The face looks at the hive.
9. The two rows of planks above that and the line of dust.
10. Flowers, the 2 torches, the glass. The torches keep monsters from spawning inside. Leave two blocks of glass open at one end until the bees are in.

## Filling it

- North dispensers: at least 1 pair of shears each. One pair lasts about 20 hours of full work. More pairs in the same dispenser are used too.
- South dispensers: glass bottles in all 9 slots, at least 16 in each. They must be glass bottles only.
- Bees: bring them in a hive or nest taken with Silk Touch and place it as one of the hives. Look past the flower in front of it, or the click hits the flower. Or lead wild bees: walk into the garden through the open glass with a flower in your hand, they follow you in.
- Close the glass and breed them: click two bees with a flower, again after 5 minutes. They spread to the free hives by themselves, 3 bees per hive.
- Leave at night, when all bees are in their hives. Open the two blocks of glass, go out and close them.

## Lightning

In the Overworld, put a lightning rod on the ground about 8 blocks away, under open sky. A strike can kill bees, also through the glass. The rod itself was tested for the [chicken farm](chicken-farm.md) and the [big bamboo farm](big-bamboo-farm.md), not here.

## Using it

Refill the south dispensers before any slot is down to one bottle. With 64 per slot that is after about 30 hours of full work, with 16 per slot after about 5. When a slot runs empty, a honey bottle stays in the dispenser and that hive can stop. To restart it: take the honey bottles out, fill all slots, then break the last dust next to that dispenser and place it again.

Crafting honey blocks gives the glass bottles back.

A few items miss the hopper, roughly 1 in 12. They lie in the garden or beside the chests and vanish after 5 minutes. The rates below count only what is in the chests.

## Rate

| Where | Honeycombs per hour | Honey bottles per hour |
|---|---|---|
| Overworld, always day, no rain | 300 | 60 (15 honey blocks) |
| Overworld with normal nights, no rain | 138 | 25 (6 honey blocks) |
| Nether, any time | 276 | 60 (15 honey blocks) |

Bees stay in their hives at night and while it rains. In rain the farm gave nothing at all, also in a desert. So it is worth building in the Nether if you want the full rate in a normal world.

For more, build it again and leave a free row in between.

## Tested

Local copy of 26.3 with Fabric and Carpet, all 14 hives full.

- Rate: always day 1 hour of game time, normal days 3 days, Nether 30 minutes.
- Built block by block with normal block updates: every block came out as in the file, and it ran.
- A fake player placed one of each awkward part (both dispensers, comparator, both hives, observer) from the spots named above, all came out right.
- 6 bees, set to breed by command, grew to about 38 in one hour and moved into 13 of the 14 hives.
- Bees by hand, with a fake player: 4 of 4 wild bees followed a flower from about 10 blocks outside into the garden. Two hives with 3 bees each were placed, and 6 bees became 16 in five rounds of clicking with flowers. None was lost, also not when the player left through the glass at night.
- Night on Hard with 77 monsters around it: no bee lost, none inside. After a server restart all 42 bees were there and it went on.
- Chests full, then emptied: it went on.
- South dispensers with only 2 bottles per slot: they jam as described above, and the restart works.
- About 2 ms per tick for the whole test server.

Not tested: servers with speed mods, a complete build by a real player, taking a nest with Silk Touch, two farms side by side, and Nether monsters around the farm.

## Materials

| Item | Count | Note |
|---|---|---|
| Jungle planks | 57 | |
| Glass | 52 | |
| Redstone dust | 34 | |
| Dirt | 27 | |
| Dandelions | 25 | Any small flower works except wither roses and eyeblossoms |
| Hopper | 18 | 90 iron, 18 chests |
| Beehive | 14 | 42 honeycombs and 84 planks. Bee nests taken with Silk Touch work too |
| Dispenser | 14 | |
| Observer | 9 | |
| Comparator | 5 | |
| Chest | 4 | |
| Torch | 2 | |

For running it: 9 shears (18 iron), better 27. 45 stacks of glass bottles fill the honey side completely, 720 bottles (16 per slot) are enough to start.

For the bees: 42 bees fill all hives. 2 are enough to begin, then you need flowers to breed them.

Not enough honeycombs yet? Build the farm with fewer hives and close the gaps with planks. Start with the north side, its combs make the next hives.

Also 1 lightning rod (3 copper ingots), it is not in the Litematica file.
