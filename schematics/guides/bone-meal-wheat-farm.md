# Bone meal wheat farm: how to build and use it

You stand beside one wheat plant and hold the right mouse button. You plant a seed, three dispensers make it ripe with bone meal, a piston pushes a fence gate into it, and the wheat falls at your feet. This repeats every 1.8 seconds.

About 2,000 wheat per hour. One load of bone meal gives about 570 wheat in 17 minutes. That feeds the [big cow farm](big-cow-farm.md) for about 1 hour 25 minutes, or the [cow farm](cow-farm.md) for almost 3 hours.

Size: 8 x 4 blocks, 3 high plus one layer in the ground, 25 blocks. Ease 1 of 5. No villagers.

## This one or the wheat farm without a player

| | This farm | The [wheat farm](wheat-farm.md) |
|---|---|---|
| Wheat per hour | 2,000 while you stand there | 230 to 250 |
| Player | holds the right button | none |
| Uses | 2.4 bone meal per wheat | nothing |
| Blocks | 25 | 927 and 5 villagers |

If you have bone meal, build this one. If you want wheat without doing anything for it, build the [wheat farm](wheat-farm.md).

One load needs about 1 hour of the [bone meal farm](bone-meal-farm.md) fed on its own, 1 hour 45 minutes of the [bone meal farm](bone-meal-farm.md) under the crop farm, or 16 minutes of the [big bone meal farm](big-bone-meal-farm.md) (about 470 bones).

## Where to build

Flat ground, best inside a lit room, because you stand still for 17 minutes. The spot for the plant must be dirt or grass.

## Building order

Directions are those of the Litematica file when you don't rotate it. You stand in the west and look east at the plant. North is on your left. Layer 1 is the ground.

1. Layer 1: the water goes into a hole in the ground, right of where you stand. Leave the farmland for step 6.
2. Layer 2: the 2 planks, then the lever on top of the eastern one. Switch it on now. Lever on means the farm is off.
3. Layer 2: the 2 dispensers left and right of the plant, with their openings towards the plant. Then the sticky piston, its face to the west, and the fence gate between piston and plant.
4. The upper dispenser hangs over the plant and must face down. Put 2 dirt on top of the northern dispenser and a third dirt on the side of the upper one, so that it is above the place of the dispenser. Stand on your spot, walk east until you stop, sneak, look up at about 55 degrees and click the bottom of that dirt. Take the 3 dirt away.
5. The torch on the south side of the eastern plank, the 4 repeaters, the dust. Click each repeater three times, so that it is on 4. The dust runs up over the northern dispenser, the upper one and down to the southern one.
6. Hoe the ground in the plant's place.

The gate must stay a fence gate. In my first version the piston cut the wheat directly, and its head turned the farmland back into dirt within seconds. A fence gate doesn't do that.

## Use

1. Fill the dispensers from your spot: 9 stacks in the southern and 9 in the upper one, 4 in the northern one. The northern one only has to help when the plant isn't ripe yet, so it uses less than half.
2. Take an otherwise empty inventory. A load gives about 9 stacks of wheat and 15 stacks of seeds.
3. Take wheat seeds in your main hand, 10 are enough. The farm gives more back than you plant.
4. Walk east until you stop and look down at the farmland: F3 shows about -90 / 70. From 68 to 78 down works, and up to 40 degrees to either side.
5. Hold the right mouse button, then switch the lever off, or switch it off first and then go to your spot. With "Use Item/Place Block: Toggle" in the controls you don't have to hold it.
6. Stop when no more wheat comes, after about 17 minutes. Two dispensers are empty then. The third would go on using its rest for nothing.

If you look too high, you open a dispenser. If you stand 15 cm too far back, 70 degrees still works, at 30 cm it doesn't.

When you let go of the button, nothing is used up. Switch the lever on when you leave, it stops the noise.

## Rate

| Test | Result |
|---|---|
| The finished file, 3 copies, 22 stacks each | 564 to 570 wheat in 17.5 minutes, 1,980 per hour |
| 9 stacks in all three dispensers, 3 copies | 568 to 572 wheat, the northern one had 5 stacks left when the wheat stopped |
| Bone meal per wheat | 2.4 |

The clock allows 2,000 per hour. A quicker clock (two repeaters on 3) gave 2,250, or 2,500 with a different pair, but leaves less time to plant when the server lags. So I kept all on 4.

## Tested

Local copy of 26.3 with Fabric and Carpet, skipped time. The player was a fake player who clicks every 4 ticks, as the game does when you hold the button.

- Slow clicks, every 5, 7 and 9 ticks: no loss.
- Lever, switched by a player: off and on 4 times, 4 copies, it stopped and started every time.
- Server restart at 4 different moments, 4 copies: it went on at full rate.
- Nobody clicks for 5 minutes with the clock running: no bone meal used, the farmland stayed.
- Placing the upper dispenser by hand as described: worked from 45 to 65 degrees.

On a real server with speed mods, 30.12.2026: 300 wheat in 10 minutes, 290 to 308 in the same local test.

Not tested: a real mouse and a real connection, monsters around the player, the other building steps by hand.

## Materials

| Item | Count | Note |
|---|---|---|
| Redstone dust | 10 | |
| Repeater | 4 | All on 4 |
| Dispenser | 3 | Each needs a bow |
| Jungle planks | 2 | Any full, solid block works |
| Jungle fence gate | 1 | Any wood |
| Sticky piston | 1 | |
| Redstone torch | 1 | |
| Lever | 1 | |
| Water bucket | 1 | Bucket comes back |
| Dirt | 1 | Only if the ground is not dirt or grass |

25 blocks in the file. Also a hoe, 3 spare dirt for building, a few wheat seeds, and per load 22 stacks of bone meal (1,408).
