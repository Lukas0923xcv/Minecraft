# Villager breeder: how to build it

Two villagers farm carrots and have babies. The babies leave the field through a gap that is too low for adults, fall into water and drift to a rail. Press the button and a minecart fetches one grown villager. The only redstone is one button and one redstone block. Nobody has to stand there, but the area must be loaded and the time must run.

Changed on 31.12.2026: the breeder is now sunk into the ground. Your own ground is the field, and the villagers walk in without steps. You place 231 blocks instead of 402 and dig 37. An older breeder works as before, don't rebuild it.

Size: 11 x 14 blocks, 6 high, 2 layers of it in the ground. It needs flat ground of grass or dirt (on sand or stone bring 44 dirt for the field).

Directions below are those of the Litematica file when you don't rotate it: the field is in the north, the beds in the south, the composters in the west wall, the rail on the east side.

## Building order

Layer 2 is the top layer of the ground, layer 1 the one below it.

1. Dig the channel between field and beds: 7 long, 2 wide, 2 deep. Dig the rail trench at its east end: 8 long, 1 deep, and one more block under its north end.
2. Put the redstone block into that last hole and lay the rails on the ground of the trench, the first one on the redstone block. All are powered rails except the second to last.
3. Dig one hole in the middle of the field and pour a bucket of water in, then hoe the field.
4. Pour the other 2 buckets into the west end of the channel, side by side. The water flows east to the rail.
5. Set the 12 lower trapdoors above the channel, level with the ground, and open them all. They must stay open. Babies walk onto them and fall through.
6. Build the walls, 3 high, and set the glass: 6 above the rail, 2 at the end of the channel. Leave a doorway in the west wall between the 2 composters, 2 blocks high.
7. Set the 6 upper trapdoors at the edge of the field. They stay closed, in the upper half of the block. They let babies out and hold the adults back.
8. Set the beds, the torches and the button. The button lies on the ground at the end of the trench. Plant the carrots.

## The first two villagers

1. Bring 2 grown villagers without a job close to the doorway and let them out. They look for the composters and walk in by themselves. In two tests of this version that took 25 seconds and 2 minutes. They can stroll nearly 30 blocks away before.
2. When both are on the field, close the doorway with 2 planks. One of them can walk out again while you wait for the other, so stay close.
3. Throw 64 carrots onto the field. The villagers share them.

## Use

- Put a lightning rod on the ground about 8 blocks away, under open sky: a strike near a villager turns it into a witch (known game rule, not tested here).
- A baby needs 20 minutes to grow up. It waits in the channel. The cart leaves babies there.
- Put a minecart on the last rail beside the button and press the button. After 2 seconds the cart is back with a grown villager. Break the cart to let it out. An empty cart means that no adult was at the front, so try again later.
- To stop the breeding, break the beds. Otherwise it goes on. 45 villagers in the channel all survived 2 days, but don't let it get that full.

## Joining the [trading hall](villager-trading-hall.md)

This is for the hall with cells, not for the simple one in the ground. Tested with this position: the hall's lowest corner is 11 blocks east and 12 blocks south of the breeder's lowest corner, both not rotated. The hall stands on the ground.

1. Take away the button. Make the last two rails of the trench powered rails. The very last one must go up to the south.
2. On the ground behind it lay one flat rail to the south, and one more that turns east.
3. Take out the hall's fence and plank in that line and lay 2 powered rails there.
4. Take out the glass block above the first rail at the field end, stand east of it and set a minecart on that rail. Put the glass back afterwards. It starts by itself, takes one adult along and stops in the hall's entrance. That took less than 10 seconds.
5. If the cart arrives empty, break it and try again later.

Send the next cart only when the entrance is empty. When you're done, close the hall's fence again, because zombies can use the gap.

## Rate

| Adults | Food | New villagers |
|---|---|---|
| 2 | Own field | 6 to 8 in 4.5 game days, about 4 to 5 per hour |
| 4 | Own field | 8 in 3.5 game days, about 7 per hour, and falling after the first day |
| 4 | 128 carrots thrown in every 10 minutes | 16 in 3.5 game days, 4 per day, about 12 per hour |

A game day is 20 minutes. I recommend 2 adults: it needs no more work, and fills the trading hall's 10 cells in about 2 hours. For 4 adults you need more patience at the doorway: in 2 minutes only 2 of 4 walked in. I didn't test how few extra carrots are enough. One baby costs 24.

## If you built it before 30.12.2026

Add one glass block beside the last rail at the field end, in the gap of the glass row. Husks with spears stabbed waiting villagers through that gap.

## Tested

Local copy of 26.3 with Fabric and Carpet.

This version (31.12.2026):

- Rate with 2 adults, 4.5 game days: 6 new villagers in each of 4 breeders, 6 and 7 in two old ones beside them.
- Exit with the button: 5 of 5 waiting adults in 5 trips, babies stayed. Joined to the hall: 3 adults in 3 trips, then the cart came empty although one adult was left, so wait and try again.
- Desert on Hard with up to 160 husks with spears around four breeders with 10 adults each, 17 minutes: nobody lost health.
- Placed block by block with normal block updates, everything came out as in the file.

The older version (same rooms, one layer higher):

- The rates, the 80 babies, the 45 villagers and the distant player were measured just before two last changes: dirt instead of a hollow under the field, and glass beside the rail. Exit, hall, night and restart were tested with the final version.
- Placed block by block with normal block updates. The water, rails and trapdoors came out right.
- 80 of 80 babies fell into the channel and stayed there.
- Exit with the button: every waiting adult was fetched, 6 in 6 trips and 3 in 3 trips. With babies pressed against the rail in front of the adults, an earlier test left 3 of 8 adults behind until the babies are grown.
- Joined to the hall: 4 adults in 4 trips, no babies, no damage. The fake player set the cart by hand.
- One full night and part of a second on Hard with zombies within 12 blocks: nobody was hurt.
- Server restart: breeding went on.
- Player 100 blocks away: it worked as usual.
- No iron golems appeared.
- About 1 ms per tick for the whole test server with few villagers, 2.6 ms with 45.
- 30.12.2026, desert, 18 husks with spears around three breeders with 10 grown villagers each in the channel, 6 minutes: 13 deaths with the old gap in the glass, none with the 6th glass block. The Litematica file has it now.

On a real server with speed mods, 30.12.2026: three breeders with 2 adults each gave 5, 4 and 6 new villagers in 58 minutes, exactly as in the same local test, no deaths in 3 nights.

On a real server with speed mods, 31.12.2026, this version: 6 new villagers in one hour.

Not tested: a build by a real player, other hall positions and a raid.

## Materials

| Item | Count | Note |
|---|---|---|
| Jungle planks | 122 | 1.9 stacks |
| Carrot | 44 | To plant, plus 64 to throw to the villagers |
| Jungle trapdoor | 18 | |
| Bed | 8 | Any colour |
| Glass | 8 | |
| Torch | 8 | |
| Powered rail | 7 | |
| Water bucket | 3 | |
| Composter | 2 | |
| Rail | 1 | |
| Redstone block | 1 | |
| Stone button | 1 | |
| Minecart | 1 | Not in the Litematica file |

Litematica also counts 44 farmland as dirt. That is your own ground, hoed.

Also 2 grown villagers without a job, a hoe and a shovel.

To join the trading hall: 3 powered rails and 2 rails more.

Also 1 lightning rod (3 copper ingots), it is not in the Litematica file.
