# Wheat farm: how to build it

Four farmers each work a field of wheat. In their free time they throw wheat to a fifth villager in the middle, and hoppers bring it to a double chest outside. You only empty the chest.

It is one floor of the crop farm, simplified. A farmer who can use a composter bakes nearly all wheat into bread. Here each composter stands in a ring of walls with one entrance under a closed trapdoor. The farmers get their job from it but never reach it, so the wheat stays wheat.

Changed on 31.12.2026: the farm is now sunk one layer into the ground, so your own grass or dirt is the field and only 20 holes are dug. The walls between the four fields are gone. You place 320 blocks instead of 719, plus the seeds, and the villagers walk in on level ground. An older farm works as before, don't rebuild it.

Size: 21 x 22 blocks, 5 high, the lowest layer is the top layer of the ground. It needs flat ground of grass or dirt. On sand or stone, swap the top layer of the fields for dirt first (309). No redstone. Leave the sky above it open.

Directions are those of the Litematica file when you don't rotate it: the chest is in the north.

If you built it before 30.12.2026 and its outer wall is only 2 high: put one more layer of cobblestone on it, with the torches on top. In a desert, husks with spears killed villagers over the low wall.

## The middle comes first

1. Layer 1, in the ground: dig in the double chest and the 12 hoppers in a row to the south, starting at the chest. Sneak and click each new one against the one before. Then the 2 side hoppers in the middle, pointing into the row.
2. The middle is the spot above the central hopper, with an opening 1 deep on each of its 4 sides. Behind each opening stands a post of 2 cobblestone. Set 3 posts and leave the southern one out for now.
3. North opening: a composter, and 1 dirt on top of it. West and east opening: 2 dirt each. The 4 corners between the openings: 2 dirt each. Now the only way to the composter is from the south.
4. Let one villager without a job out about 10 blocks south of it. He walked in within 4 to 50 seconds in 4 of 4 tests and stops in the southern opening.
5. Walk against him from behind until he stands in the middle. Step back at once and put 2 dirt into the southern opening. Then set the southern post.
6. Swap the upper dirt of each opening for its fence gate, one after the other. Turn the gates as in the file, the farmers must see past them. When all 4 are closed, take away the composter and all the dirt.

## The rest

1. The 4 slabs in the ground with a bucket of water in each. Hoe the ground and plant the seeds.
2. The 4 rings of cobblestone walls around the composters' places. The trapdoors go in the upper half of the block and stay closed. Leave the composters out.
3. The outer wall, 3 cobblestone high, and the 12 torches. Leave a gap 1 wide and 2 high in it for each field, in line with the ring in that field: north wall for the two northern fields, south wall for the two southern ones.

Don't build the outer wall lower. With 2 layers a husk with a spear got through once in a test with about 100 husks, with 3 layers never.

## The 4 farmers

Do one field at a time:

1. Put the composter into the ring of that field.
2. Let a villager without a job out about 6 blocks outside the gap. He was inside after 1 to 6 seconds in 16 of 16 tries.
3. Close the gap with 2 cobblestone, then do the next field.

Keep other villagers without a job away meanwhile, or the wrong one takes the composter. Check the farmland at the gap, a jump can turn a block back to dirt.

## Use

- Put a lightning rod on the ground about 8 blocks away, under open sky: a strike near a villager turns it into a witch (known game rule, not tested here).
- First wheat reaches the chest after 60 to 80 minutes. Then empty it when you like. It holds about 14 hours of wheat. When it is full the farm just waits.
- Now and then a few seeds lie in the chest, about 1 per 50 to 100 wheat.
- Each farmer always keeps 17 to 64 wheat. That is normal, and it must stay so: it holds the slot free that would fill with seeds otherwise. So never throw seeds to a farmer who has no wheat yet.
- The time must run. Farmers work only during the day.
- For more wheat build a second one beside it, 24 blocks further east.

## Rate

About 270 wheat per hour. That covers the [cow farm](cow-farm.md) with 18 or 28 cows (200 to 245 per hour). It goes up and down, single game days gave between 0 and 168.

| Test, plants of mixed age | Wheat per hour and farm |
|---|---|
| This version, 5 farms, game days 3 to 6 | 242 to 332, mean 272 |
| Old version beside it, 2 farms, same days | 249 and 260 |
| Only 3 farmers, 2 farms | 182 and 223 |

A game day is 20 minutes. The farmers are the limit, not the plants.

## Tested

Local copy of 26.3 with Fabric and Carpet, skipped time.

This version (31.12.2026):

- The rates above, all farmers and the middle villager still in place at the end.
- The way in, 4 times from start to end with a fake player who pushed the middle villager. No farmland was lost.
- Desert on Hard with up to 117 husks with spears around four farms, 20 minutes: no villager lost any health. With a wall of 2 layers one was hit once, with the old low wall two farms were hit several times.

The older version (same fields, composters and middle):

- No bread in any run. With reachable composters the same farm put almost no wheat into the chest (5 in 4 days for two farms), only some bread.
- One night on Hard with natural monsters and 12 extra zombies at the wall: nobody was hurt and nothing got in.
- Desert with natural husks, 60 minutes of day and night: 10 villagers dead with the old low wall, none with the ring in two runs. The night test above was done in plains with the low wall, without spears.
- Restart: it went on.
- Full chest: no wheat on the ground after 2 days, and it went on after emptying.
- Other versions: 2 openings instead of 4 and a longer room for the middle villager gave less, and hopper minecarts in the openings gave no more. In these comparisons a test helper dropped some extra wheat on all versions, so only the order counts, and the rates above come from runs without it. 2 farmers per field gave no more in a 3 day test.
- About 1 ms per tick for the test server with one farm.

On a real server with speed mods, 30.12.2026: with the higher wall 197 wheat from two farms in the first 45 minutes, 198 in the same local test, no villager lost.

On a real server with speed mods, 31.12.2026, this version, flat desert, Easy: 134 wheat from one farm in the first 33 minutes with the nights left out, 135 in the same local test, no villager lost.

Not tested: a build by a real player, a raid, this version over more than 6 game days, and seeds filling all other slots over many hours in a farm that starts empty. Farmers that started with full slots worked for 9 days.

## Materials

| Item | Count | Note |
|---|---|---|
| Wheat seeds | 309 | 4.8 stacks |
| Cobblestone | 248 | 3.9 stacks |
| Cobblestone wall | 28 | |
| Hopper | 14 | 70 iron, 14 chests |
| Torch | 12 | |
| Dirt | 19 | Only for the way in, the digging gives it |
| Cobblestone slab | 4 | With water in them |
| Composter | 4 | |
| Jungle trapdoor | 4 | |
| Jungle fence gate | 4 | |
| Chest | 2 | |
| Water bucket | 4 | One is enough if you refill it |

Litematica also counts 309 farmland as dirt. That is your own ground, hoed. Only on sand or stone you have to bring it.

Also a hoe, a shovel and 5 grown villagers without a job. The [villager breeder](villager-breeder.md) makes them.

Also 1 lightning rod (3 copper ingots), it is not in the Litematica file.
