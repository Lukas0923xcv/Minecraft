# Cow farm: how to build it

Two rows of cows stand on open trapdoors, with a lane for you in the middle. You feed them wheat. The calves are small enough to fall through the trapdoors. Water pushes them under the lane, into a room only 1 block high. When a calf has grown up, its head is inside the ceiling, it suffocates and drops leather and raw beef. Hoppers bring everything to a double chest. You never hit a cow.

Size: 7 wide, 12 long, 5 high, 230 blocks. It stands on flat ground, nothing to dig. No redstone.

## Building order

The chest is at the north end, the stairs at the south end. Turn the schematic as you like.

1. Layer 1: the double chest, then the row of 7 hoppers. Start at the chest and sneak, each new hopper goes against the one before it. Then the planks.
2. Layer 2: the outer wall, with the 2 glass blocks above the chest. The middle stays empty.
3. Water: in each of the two rows under the later trapdoors, pour a bucket into blocks 1, 3, 5 and 7, counted from the chest side. The gaps fill by themselves. The water then runs to the middle.
4. Layer 3: the planks. Then stand on the middle strip and place the 14 trapdoors against the outer walls, on the upper half of the wall block. Click each one so that it stands open, upright against the outer wall. Do this now, later the walls are in the way.
5. Layer 4: the four walls, the 4 fences and the 3 gates.
6. Layer 5: at the chest end of each row one block, then the 7 slabs, each against the last one, in the upper half. Without them the cows jump out.
7. The three stairs. Light up the area.

## Filling it with cows

1. Bring about 25 cows to the south end and put a simple fence around them and the farm. They follow wheat from up to 10 blocks away.
2. Go up the middle stairs into the lane, close its gate and open the gate of one row.
3. Stand in the lane, two to three blocks from the gates (level with the fifth or sixth trapdoor from the chest), close to that row, with wheat in your hand. Cows walk up the stairs into the row.
4. After 10 seconds close the gate. You reach it from the lane.
5. Do the same with the other row, and repeat. After about 8 rounds each row has 8 or 9 cows. More don't go in easily.

If you stand further back in the lane, the cows run to the sides of the farm and none comes up. If you leave a gate open for too long, some walk out again.

## Lightning

Put a lightning rod on the ground about 8 blocks away, under open sky. A strike can kill several cows at once. The rod itself was tested for the [chicken farm](chicken-farm.md) and the [big bamboo farm](big-bamboo-farm.md), not here.

## Using it

Every 5 to 6 minutes walk along the lane, hold the right mouse button with wheat and look at each cow over the wall until it has hearts. That takes 10 to 30 seconds. Clicking a cow twice wastes nothing. At night stay 2 blocks away from the gates, mobs on the stairs can hit you over them. In between you can do something else, but stay close enough that the area stays loaded.

The first leather comes 20 minutes after the first feeding. Calves that are already below finish growing without you, as long as the area is loaded.

Now and then a calf stays on the solid block at a gate and grows up in the row. In the tests that was 0 to 3 calves in about 80 minutes. That slowly fills the rows and is useful up to about 14 cows per row. Then replace the two gates of the rows by planks and it stops.

## Rate

| Cows | Calves per hour | Leather per hour | Raw beef per hour | Wheat per hour |
|---|---|---|---|---|
| 18 | 95 | 90 | 185 | 200 |
| 28 | 120 | 125 | 230 | 245 |

Measured with one feeding every 5.3 minutes, over 53 minutes at full rate (two runs with 18 cows, 64 minutes for 28). A calf needs 2 wheat and gives 1 leather and 2 beef on average. The limit is the 5 minutes that a cow must wait before it can breed again. With 28 cows you don't reach all of them, because they stand behind each other.

A sword with Looting III would give about 2.5 times the leather per cow, but you would have to sort the grown cows out by hand. This farm doesn't use it.

## Tested

Local copy of 26.3 with Fabric and Carpet, with a fake player that held wheat and aimed at cows without hearts.

- Built block by block with normal block updates: same as the file. 8 buckets gave all 14 water blocks. The fake player placed and opened one trapdoor on each side as described.
- Filling: 28 and 40 cows on the ground, 17 to 18 were in after 12 rounds, most after 8. The gates were switched by command, and the cows for the rate tests were placed by command.
- No breeder died and no grown cow got stuck in any run of this version.
- Night on Hard with 20 monsters around the farm, then a server restart: all 18 breeders still there, nothing got inside.
- Husks with and without spears on the stairs and around the farm on Hard: they hurt the player directly at the gate, but not 2 blocks away from it.
- Chest and hoppers full: the cows keep dying and their items lie in the room. After emptying the chest it went on.
- 1.2 to 1.6 ms per tick for the whole test server.

Not tested: a real player's mouse, servers with speed mods, and two farms side by side.

## Materials

| Item | Count | Note |
|---|---|---|
| Jungle planks | 161 | 2.5 stacks |
| Jungle trapdoor | 14 | |
| Jungle slab | 14 | |
| Jungle stairs | 9 | |
| Water bucket | 8 | Two are enough if you refill them. Litematica shows 14, the other 6 blocks fill by themselves |
| Hopper | 7 | 35 iron, 7 chests |
| Jungle fence | 4 | |
| Jungle fence gate | 3 | |
| Chest | 2 | |
| Glass | 2 | Must be glass, or the chest doesn't open |

Any other wood works too. For the cows: about 25 cows near the farm to fill it, and 200 wheat per hour of use. No sword needed.

Also 1 lightning rod (3 copper ingots), it is not in the Litematica file.
