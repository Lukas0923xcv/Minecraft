# Wheat farm: how to build it

Four farmers each work a field of wheat. In their free time they throw wheat to a fifth villager in the middle, and hoppers bring it to a double chest outside. You only empty the chest.

It is one floor of the crop farm with one change. A farmer who can use a composter bakes nearly all wheat into bread. Here each composter stands in a ring of walls with one entrance under a closed trapdoor. The farmers get their job from it but never reach it, so the wheat stays wheat.

Size: 21 x 22 blocks, 4 high, 1,007 blocks. Flat ground, nothing to dig, no redstone. Leave the sky above it open.

Directions are those of the Litematica file when you don't rotate it: the chest is in the north.

## Building order

1. Layer 1: the double chest, then the 12 hoppers in a row to the south, starting at the chest. Sneak and click each new one against the one before. Then the 2 side hoppers in the middle, pointing into the row.
2. Layer 1: the 4 slabs with a bucket of water in each, cobblestone, dirt. Hoe the dirt and plant the seeds.
3. Layers 2 and 3, but leave these out for now: the outer ring of cobblestone in layer 3 with the 8 torches on it (put these 8 torches on the posts in layer 3 for the time being), the 4 composters, the 4 fence gates, the torch in the middle of the south side, and one wall block in the outer wall of each field, straight in line with the ring in that field (north wall for the two northern fields, south wall for the two southern ones).
4. The 4 trapdoors go in the upper half of the block and stay closed.
5. The block above the chest must be a wall, not cobblestone. With a full block there, zombies climbed in over the chest in my test.

## The villager in the middle comes first

He walks in over the south side and drops into the middle. You need 16 dirt and one composter.

1. The middle is a hole over the central hopper with 4 openings, each 2 high. North opening: sneak and put the composter in its lower block, on the hopper, and leave the block above it empty. Put 2 dirt on top of that, in layers 4 and 5.
2. West and east opening: fill each with 2 dirt, and put 2 more on top, up to layer 5.
3. South opening: fill it with 2 dirt. Its top is level with the cross wall, and that is the way in.
4. In place of the missing torch on the south side put 1 dirt. Outside in front of it build steps: 2 dirt on top of each other, then 1 dirt.
5. Let one villager without a job out 5 to 14 blocks south of the steps. He runs up, along the wall and drops into the hole. That took 5 to 10 seconds in all tests.
6. Put the north gate in above the composter. In the other three openings swap the upper dirt for a gate, one after the other. Turn the gates as in the file, the farmers must see past them.
7. When all 4 gates are closed, take away the composter, the dirt in the openings, the dirt on top and the steps. Set the torch.

## The 4 farmers

Do one field at a time:

1. Put the composter into the ring of that field.
2. Let a villager without a job out about 6 blocks outside the gap in the outer wall. He was inside after 2 to 5 seconds in 8 of 8 tries.
3. Close the gap with the wall block, then do the next field.

4. When all five villagers are inside, close the outer ring of layer 3: cobblestone on every outer wall block and in place of the 8 outer torches. Then set these 8 torches on top (layer 4).

Don't leave out this ring. Husks and zombies with spears stab over a wall that is only 2 high. In a desert they killed 10 villagers in 60 minutes without the ring and none with it (two runs).

Keep other villagers without a job away meanwhile. In earlier tries a loose one was on the field and the new one ran off. Check the farmland at the gap, a jump can turn a block back to dirt.

## Use

- Put a lightning rod on the ground about 8 blocks away, under open sky: a strike near a villager turns it into a witch (known game rule, not tested here).
- First wheat reaches the chest after 60 to 80 minutes. Then empty it when you like. It holds about 14 hours of wheat. When it is full the farm just waits.
- Now and then a few seeds lie in the chest, about 1 per 50 to 100 wheat.
- Each farmer always keeps 17 to 64 wheat. That is normal, and it must stay so: it holds the slot free that would fill with seeds otherwise. So never throw seeds to a farmer who has no wheat yet.
- The time must run. Farmers work only during the day.
- For more wheat build a second one beside it, 24 blocks further east.

## Rate

About 230 to 250 wheat per hour. That covers the [cow farm](cow-farm.md) with 18 cows (200 per hour). For 28 cows (245 per hour) it is just about enough.

| Test | Wheat per hour and farm |
|---|---|
| Two farms side by side, freshly planted, game days 5 to 11 | 230 |
| Two farms side by side, plants of mixed age, days 3 to 5 | 250 |
| One farm, player 110 blocks away, days 3 to 9 | 255 |

A game day is 20 minutes. Ripe wheat could grow at up to 360 per hour, the farmers are the limit.

## Tested

Local copy of 26.3 with Fabric and Carpet, skipped time.

- No bread in any run. With reachable composters the same farm put almost no wheat into the chest (5 in 4 days for two farms), only some bread.
- Way in: the middle villager in 5 of 5 tests with dirt around the hole, the gate order above in 2 of 2. All 4 farmers came in on their own in both.
- One night on Hard with natural monsters and 12 extra zombies at the wall: nobody was hurt and nothing got in.
- Desert with natural husks, 60 minutes of day and night: 10 villagers dead with the old low wall, none with the ring in two runs. The night test above was done in plains with the low wall, without spears.
- Restart: it went on.
- Full chest: no wheat on the ground after 2 days, and it went on after emptying.
- Other versions: 2 openings instead of 4 and a longer room for the middle villager gave less, and hopper minecarts in the openings gave no more. In these comparisons a test helper dropped some extra wheat on all versions, so only the order counts, and the rates above come from runs without it. 2 farmers per field gave no more in a 3 day test.
- About 1 ms per tick for the test server with one farm.

Not tested: servers with speed mods, a build by a real player, a raid, a run of more than 11 game days, and seeds filling all other slots over many hours in a farm that starts empty. Farmers that started with full slots worked for 9 days.

## Materials

| Item | Count | Note |
|---|---|---|
| Dirt | 288 | 4.5 stacks, becomes farmland. 16 more for the way in, taken away again |
| Wheat seeds | 288 | 4.5 stacks |
| Cobblestone | 286 | 4.5 stacks, 80 of them for the ring on the outer wall |
| Cobblestone wall | 101 | 1.6 stacks |
| Hopper | 14 | 70 iron, 14 chests |
| Torch | 12 | |
| Cobblestone slab | 4 | With water in them |
| Composter | 4 | |
| Jungle trapdoor | 4 | |
| Jungle fence gate | 4 | |
| Chest | 2 | |
| Water bucket | 4 | One is enough if you refill it |

Also a hoe and 5 grown villagers without a job. The [villager breeder](villager-breeder.md) makes them.

Also 1 lightning rod (3 copper ingots), it is not in the Litematica file.
