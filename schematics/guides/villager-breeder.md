# Villager breeder: how to build it

Two villagers farm carrots and have babies. The babies leave the field through a gap that is too low for adults, fall into water and drift to a rail. Press the button and a minecart fetches one grown villager. The only redstone is one button and one redstone block. Nobody has to stand there, but the area must be loaded and the time must run.

Size: 12 x 14 blocks, 5 high, on flat ground. Nothing to dig.

Directions below are those of the Litematica file when you don't rotate it: the field is in the north, the beds in the south, the composters in the west wall, the rail on the east side.

## Building order

1. Build layer 1: planks, dirt, the redstone block. The channel between field and beds stays empty for now.
2. Build layer 2: dirt for the field, planks, then the rails. The last rail at the field end lies on the redstone block. Set the 6 glass blocks beside the rail, also beside the last one: husks with spears stab villagers through a gap there.
3. Pour one bucket of water into the hole in the field, then hoe the dirt.
4. Pour the other 2 buckets into the west end of the channel, side by side. The water flows east to the rail.
5. Set the 12 lower trapdoors above the channel and open them all. They must stay open. Babies walk onto them and fall through.
6. Build the walls and the rest of the glass. Leave a doorway in the west wall between the 2 composters, 2 blocks high.
7. Set the 6 upper trapdoors at the edge of the field. They stay closed, in the upper half of the block. They let babies out and hold the adults back.
8. Set the beds, the torches, the button and the block behind it. Plant the carrots.

## The first two villagers

1. Outside the doorway, build steps from 3 dirt: 1 block, then 2 on top of each other against the wall.
2. Bring 2 grown villagers without a job close to the steps and let them out. They look for the composters and walk in by themselves. In my tests this took between 30 seconds and 2 minutes, and once it wasn't finished after 2 minutes. They can stroll nearly 30 blocks away before.
3. When both are on the field, close the doorway with 2 planks. One of them can walk out again while you wait for the other, so stay close.
4. Take the steps away and throw 64 carrots onto the field. The villagers share them.

## Use

- Put a lightning rod on the ground about 8 blocks away, under open sky: a strike near a villager turns it into a witch (known game rule, not tested here).
- A baby needs 20 minutes to grow up. It waits in the channel. The cart leaves babies there.
- Put a minecart on the rail beside the button and press it. After 2 seconds the cart is back with a grown villager. Break the cart to let it out. An empty cart means that no adult was at the front, so try again later.
- To stop the breeding, break the beds. Otherwise it goes on. 45 villagers in the channel all survived 2 days, but don't let it get that full.

## Joining the [trading hall](villager-trading-hall.md)

Tested with this position: the hall's lowest corner is 11 blocks east and 12 blocks south of the breeder's lowest corner, both not rotated.

1. Take away the button, both blocks behind the station and the station's powered rail with the plank under it.
2. In its place, on the ground, lay a rail that goes up to the plain rail. Then lay one flat rail to the south, and one more that turns east.
3. Take out the hall's fence and plank in that line and lay 2 powered rails there.
4. By day, take out the glass block beside the last rail at the field end, stand east of the breeder and set a minecart on that rail. Put the glass back afterwards. It starts by itself, takes one adult along and stops in the hall's entrance. That took less than 10 seconds.
5. If the cart arrives empty, break it and try again later.

Send the next cart only when the entrance is empty. When you're done, close the hall's fence again, because zombies can use the gap.

## Rate

| Adults | Food | New villagers |
|---|---|---|
| 2 | Own field | 8 in 4.5 game days, about 5 per hour |
| 4 | Own field | 8 in 3.5 game days, about 7 per hour, and falling after the first day |
| 4 | 128 carrots thrown in every 10 minutes | 16 in 3.5 game days, 4 per day, about 12 per hour |

A game day is 20 minutes. I recommend 2 adults: it needs no more work, and fills the trading hall's 10 cells in about 2 hours. For 4 adults you need more patience at the doorway: in 2 minutes only 2 of 4 walked in. I didn't test how few extra carrots are enough. One baby costs 24.

## If you built it before 30.12.2026

Add one glass block beside the last rail at the field end, in the gap of the glass row. Husks with spears stabbed waiting villagers through that gap.

## Tested

Local copy of 26.3 with Fabric and Carpet.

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

Not tested: a build by a real player, other hall positions, and a raid.

## Materials

| Item | Count | Note |
|---|---|---|
| Jungle planks | 198 | 3.1 stacks |
| Dirt | 92 | 3 of them for the steps, taken away later |
| Carrot | 44 | To plant, plus 64 to throw to the villagers |
| Jungle trapdoor | 18 | |
| Glass | 14 | |
| Bed | 8 | Any colour |
| Torch | 8 | |
| Powered rail | 7 | |
| Composter | 2 | |
| Rail | 1 | |
| Redstone block | 1 | |
| Stone button | 1 | |
| Water bucket | 3 | |
| Minecart | 1 | Not in the Litematica file |

Also 2 grown villagers without a job, and a hoe.

To join the trading hall: 2 powered rails and 3 rails more. The powered rail left over from the station can be one of the 2.

Also 1 lightning rod (3 copper ingots), it is not in the Litematica file.
