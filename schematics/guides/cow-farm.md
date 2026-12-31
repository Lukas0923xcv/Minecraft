# Cow farm: how to build it

Two rows of cows stand on open trapdoors, with a lane for you in the middle. You feed them wheat. The calves are small enough to fall through the trapdoors. Water pushes them under the lane, into a room only 1 block high. When a calf has grown up, its head is inside the ceiling, it suffocates and drops leather and raw beef. Hoppers bring everything to a double chest. You never hit a cow.

Changed on 31.12.2026: the lower half now lies in the ground. That saves 94 of 238 blocks and all stairs, and the cows walk in at ground level. The rate is the same.

Size: 7 wide, 11 long, 3 layers in the ground and 3 above it, 144 blocks. The third layer of the schematic is level with the ground. No redstone.

## Building order

The chest is at the north end, the gates at the south end. Turn the schematic as you like.

1. Dig a pit 5 wide, 7 long and 2 deep. In its middle dig a trench 1 deeper and 8 long, it reaches 1 block under the north edge. North of that dig a hole for the double chest, 1 wide, 2 long, 3 deep. It stays open at the top, that is how you reach the chest. Keep natural ground around the pit, fill holes in its walls.
2. The double chest, then the row of 8 hoppers. Start at the chest and sneak, each new hopper goes against the one before it.
3. Water: in each of the two outer rows of the pit, pour a bucket into blocks 1, 3, 5 and 7, counted from the chest side. The gaps fill by themselves. The water then runs to the middle.
4. The lane floor: 3 rows of planks over the middle, level with the ground. Then stand on it and place the 14 trapdoors against the outer edges of the pit, on the upper half of the block. Click each one so that it stands open, upright against the outer edge.
5. First layer above the ground: the four walls and the north wall, then the 4 fences and the 3 gates.
6. Second layer: the planks on the north wall. Over each row of cows 7 slabs in the upper half, each against the last one. Without them the cows jump out. On both outer walls slabs in the lower half, 8 on each side. They make the wall 1.5 high, so that no monster can jump on it.
7. Light up the area. Put one torch on the roof of each row, on the fourth slab from the chest end.
8. Leave out the 6 planks above the gates and fences until the cows are in. Cows don't fit under them.

## Filling it with cows

1. Bring about 25 cows to the south end and put a simple fence around them, joined to the south corners of the farm. They follow wheat from up to 10 blocks away.
2. Go into the lane, close its gate and open the gate of one row.
3. Stand in the lane, two to three blocks from the gates, close to that row, with wheat in your hand. The cows walk into the row.
4. After 10 seconds close the gate. You reach it from the lane.
5. Do the same with the other row, and repeat until each row has 8 or 9 cows.
6. Put the 6 planks on the four fences and on the two gates of the rows. Leave the gate of the lane free. Lure the cows a few steps away from the gates with wheat first, a plank can't be placed where a cow stands. Start on top of a fence, the plank on a gate goes against the side of the one next to it. Without these planks a husk with a spear that wants you stabs the cow next to the gate. To add cows later, take the two planks above the gates off again.

## Lightning

Put a lightning rod on the ground about 8 blocks away, under open sky. A strike can kill several cows at once. The rod itself was tested for an older chicken farm and the [big bamboo farm](big-bamboo-farm.md), not here.

## Using it

Every 5 to 6 minutes walk along the lane, hold the right mouse button with wheat and look at each cow over the wall until it has hearts. That takes 10 to 30 seconds. Clicking a cow twice wastes nothing. At night stay 2 blocks away from the gates, mobs outside can hit you over them. In between you can do something else, but stay close enough that the area stays loaded.

The first leather comes 20 minutes after the first feeding. Calves that are already below finish growing without you, as long as the area is loaded.

Now and then a calf stays on the solid block at a gate and grows up in the row. In the tests without the planks that was 0 to 3 calves in about 80 minutes. That slowly fills the rows and is useful up to about 14 cows per row. Then replace the two gates of the rows by planks and it stops.

## Rate

| Cows | Calves per hour | Leather per hour | Raw beef per hour | Wheat per hour |
|---|---|---|---|---|
| 18 | 95 | 90 | 185 | 200 |
| 28 | 120 | 125 | 230 | 245 |

Measured with one feeding every 5.3 minutes, over 53 minutes at full rate (two runs with 18 cows, 64 minutes for 28). A calf needs 2 wheat and gives 1 leather and 2 beef on average. The limit is the 5 minutes that a cow must wait before it can breed again. With 28 cows you don't reach all of them, because they stand behind each other.

A sword with Looting III would give about 2.5 times the leather per cow, but you would have to sort the grown cows out by hand. This farm doesn't use it.

## Tested

Local copy of 26.3 with Fabric and Carpet, with a fake player that held wheat and aimed at cows without hearts.

This version, 31.12.2026:

- Rate with 18 cows, 53 minutes at full rate: 89 leather, 170 beef, 192 wheat per hour. This was measured before the slabs on the outer walls and the planks on the north wall were added, they don't touch the cows.
- Built with normal block updates: same as the file. 8 buckets gave all 14 water blocks.
- Night on Hard with 43 monsters around the farm, then a server restart: all 18 cows alive, nothing got inside.
- Chest and hoppers full, then emptied: it went on.
- Filling: 25 cows in a fence pen in front of the gates, 12 were in after 8 rounds and 16 after 12. The gates were switched by command.
- Angry husks with spears in front of the gates and along both sides, the player in the lane: nobody was hurt in 4 rounds of 30 seconds. A first version with a lower outer wall let them climb in, that is why the slabs are there. A mob that drops onto the roof from a hill beside the farm still gets into the lane.

The older version above the ground also gave the 28 cow numbers. It ran on a real server with speed mods on 30.12.2026: 37 leather and 102 beef in the first 48 minutes, 42 and 98 in the same local test.

On a real server with speed mods, 31.12.2026, this version: 92 leather and 140 beef per hour. At night a skeleton shot the player in the open lane, so stay there only by day or wear armor.

Not tested: placing the 6 planks by hand with cows in the rows, a real player's mouse and two farms side by side.

## Materials

144 blocks.

| Item | Count | Note |
|---|---|---|
| Jungle planks | 67 | 1 stack |
| Jungle slab | 30 | |
| Jungle trapdoor | 14 | |
| Water bucket | 8 | Two are enough if you refill them. Litematica shows 14, the other 6 blocks fill by themselves |
| Hopper | 8 | 40 iron, 8 chests |
| Jungle fence | 4 | |
| Jungle fence gate | 3 | |
| Chest | 2 | |
| Torch | 2 | On the roof |

Any other wood works too. You dig about 80 blocks. For the cows: about 25 cows near the farm to fill it, and 200 wheat per hour of use. No sword needed.

Also 1 lightning rod (3 copper ingots), it is not in the Litematica file.
