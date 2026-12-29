# Guardian farm for prismarine and sea lanterns

A flat box of leaves just under the sea surface, above an ocean monument. Guardians spawn in a thin stream of water inside it. The water carries them through a trench to two soul campfires, where they die. You stand 123 blocks above. No clicking, no redstone, and the monument stays full of water.

Size 19 x 19 blocks, 10 high, plus the scaffolding. 761 blocks, 618 of them jungle leaves. One player. Building effort: 3 of 5. Most of the work is placing leaves under water.

## Rate (26.3, measured locally, in the chests)

| Farm | Prismarine shards per hour | Crystals per hour | Raw cod per hour |
|---|---|---|---|
| One farm, monument 2, night | 2,140 | 700 | 890 |
| One farm, monument 3, day | 2,140 | 880 | 810 |
| One farm, monument 4, night | 1,770 | 770 | 650 |
| Double farm, monument 1, day | 3,260 | 1,210 | 1,340 |

Each run was 8 to 10 minutes. One farm gives material for about 140 to 175 sea lanterns per hour, and the double farm for about 240. The crystals run out first, so shards are left over for prismarine blocks.

There is no XP, because you don't hit the guardians.

## Files

- [`guardian-farm_1770-to-2140-prismarine-shards-per-hour_medium`](../guardian-farm_1770-to-2140-prismarine-shards-per-hour_medium.litematic): one farm with the scaffolding.
- [`guardian-farm-double`](../parts/guardian-farm-double.litematic): two farms side by side with the scaffolding in the middle. Build this one only if you want more, it is the same work twice.
- [`guardian-farm-filler`](../parts/guardian-farm-filler.litematic): the slime blocks that push the sea water out while you build.

## Where to build

Above any ocean monument. The heights are fixed. Check with F3:

| What | Y |
|---|---|
| Lowest corner of the farm file | 53 |
| Lowest corner of the filler file | 58 |
| Top layer of the sea and roof of the farm | 62 |
| Layer where the guardians spawn | 61 |
| Your feet while you wait | 185 |

- The stream layer (15 x 17 inside) must lie fully above the monument's square of 58 x 58 blocks.
- Stay 5 blocks away from the middle of the monument. Its tip reaches Y 60 there and is in the way.
- Point the end with the chests away from the middle, there the water is deeper.
- The filler file goes 1 block further in x and 2 further in z than the farm file (without rotation). It must fill exactly the inside.

## Building order

Kill the three elder guardians first. They give you mining fatigue, and guardians shoot at you while you work. Placing blocks and breaking slime also work with mining fatigue.

1. Swim down and place the floor at Y 60, the trench under it, the walls at Y 61 and the shaft at the end of the trench. All of it is jungle leaves. The shaft reaches up to Y 62 and stays open at the top. Leave the roof out for now. Leaves placed in water fill themselves with water, and that is needed: guardians only spawn with water below them.
2. Fill the inside with slime blocks as in the filler file: the inside at Y 61, the trench and the shaft. Leave the outer row on both long sides (against the walls) and the first block of the trench as they are. They stay natural water and become the sources of the stream. Check that no other water is left inside.
3. Break all slime blocks. Start at the top. Water falls in from above, that is fine.
4. Close the roof at Y 62 with leaves. Put the one jungle plank where the scaffolding will stand, because scaffolding doesn't stand on leaves. Now the water inside changes by itself into a stream from both sides to the trench. The shaft stays dry.
5. Climb into the shaft from above. Place the two hoppers at the bottom so that they point to the chests. Sneak and put a soul campfire on each. They must burn.
6. Outside, in the water: the three double chests with a hopper between each. The upper hopper of the shaft leads into the top one.
7. Close the shaft with two leaves at Y 60.
8. Scaffolding up from the plank, and 8 glass at the top around you.

For the double farm, do steps 1 to 7 twice. The filler goes 18 blocks further in z for the second one.

## Using it

Climb up and wait at Y 185. The height matters a lot:

| Height of your feet | Shards per hour, one farm at monument 1 |
|---|---|
| 177 | about 340 (3 minutes) |
| 181 | 1,190 |
| 183 | 1,690 |
| 187 | 0 |

From too low, guardians in the monument take the places. From too high, the trench is more than 128 blocks away and the guardians vanish.

To empty the chests, dive down at the end of the trench. The upper chest is at Y 57. Three double chests hold about 2.5 to 3.5 hours of one farm. After that new items are lost, and the farm goes on once you empty them.

## Tested and not tested

Tested on a local 26.3 server with Carpet, a fake player and skipped time, above four natural monuments in two worlds: the building steps in this order (blocks set by command), day and night, a server restart, full chests and emptying them, the double farm. A fake player also placed leaves and slime under water, broke slime with mining fatigue and put a soul campfire on a hopper by hand. The waiting player stayed at full health. About 4 ms per tick for the whole test server.

Not tested: a real player building all of it, building while guardians attack, the farm turned by 90 or 180 degrees (nothing in it depends on the direction), more than 15 minutes without a break, and servers with speed mods.

What failed first: the scaffolding fell down because it can't stand on leaves.

## Materials

| Item | One farm | Double farm |
|---|---|---|
| Jungle leaves (cut with shears) | 618 (9.7 stacks) | 1,221 (19.1 stacks) |
| Scaffolding | 122 | 122 |
| Glass | 8 | 8 |
| Chests | 6 | 12 |
| Hoppers | 4 | 8 |
| Soul campfires | 2 | 4 |
| Jungle planks | 1 | 1 |
| Slime blocks, only while building, you get them back | 257 (4 stacks) | 257, used twice |

No water buckets and no sponges. Any full block works in place of the slime blocks, but slime breaks with one hit, also under water.

For the work under water: potions of water breathing or a conduit, armor, and food.
