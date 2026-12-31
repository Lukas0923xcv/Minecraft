# Simple bone meal farm (skeleton spawner)

A room around a skeleton spawner from a dungeon. Water pushes the skeletons into a shaft, they fall into a small lane and wait there. Every 5 minutes you hit their feet through a gap for 10 seconds with a Looting III sword. They can't see you and don't shoot. Each bone makes 3 bone meal. No redstone, no slime.

About 20 parts to place, plus cobblestone where the dungeon or a cave has holes. In three real dungeons 40 to 60 of the 379 wall blocks were missing. You dig up to 400 blocks, less what the dungeon already leaves open. One player. Building effort: 2 of 5.

| File | What it is |
|---|---|
| [`simple-bone-meal-farm_3300-bone-meal-per-hour_medium`](../simple-bone-meal-farm_3300-bone-meal-per-hour_medium.litematic) | everything with all walls, 13 x 13 x 13. Use this one, it also shows what to dig |
| [`skeleton-spawner-farm-without-walls`](../parts/skeleton-spawner-farm-without-walls.litematic) | only the parts, without walls |
| [`bone-crafter`](../parts/bone-crafter.litematic) | 7 blocks, turns bones into bone meal, stands anywhere (the same as in the [big bone meal farm](big-bone-meal-farm.md)) |

## Rate (26.3, measured locally)

| Place | Skeletons per hour | Bones per hour | Bone meal per hour |
|---|---|---|---|
| Dungeon at Y -14, Normal | 482 | 1,130 | 3,390 |
| Dungeon at Y -41, Hard | 468 | 1,106 | 3,320 |

Both runs lasted 30 minutes with natural monsters. You also get about 1,180 arrows, 50 bows and 2,900 XP per hour. Plan with 3,300 bone meal.

Without Looting it would be about 470 bones, 1,400 bone meal (calculated). A spawner can't go faster than this.

| Bone meal from | Per hour | Player | To place | To dig |
|---|---|---|---|---|
| this farm | about 3,300 | 10 seconds of clicking every 5 minutes | about 20, plus 40 to 60 cobblestone | up to 400 |
| the [big bone meal farm](big-bone-meal-farm.md) | about 5,400 | only waits | 2,660, 880 of them slime | none |

One hour here feeds the [nether tree farm](nether-tree-farm.md) (2,400 per hour) for 1 hour 20 minutes or the [oak farm](oak-farm.md) (4,000 per hour) for 50 minutes. The [big bone meal farm](big-bone-meal-farm.md) stays the choice if you want no clicking at all or don't find a skeleton spawner.

## Where to build

At any skeleton spawner, the cage with a small skeleton in it. Don't break it. In two generated areas of about 576 x 576 blocks I found 11 of them (2 and 9), most below Y 0. The spawner must be at Y -50 or higher, the farm goes 9 blocks deeper.

In the full file the spawner is in layer 10 from the bottom, 5th block from the west and 6th from the north. Line it up with the real one. You can turn the file, so that the player's room lies where you want your entrance. I only tested it unturned.

## Building order

Directions as in the file: the lane and the player's room are in the southeast.

1. Put torches on and around the spawner. Skeletons need full darkness, so one torch on each side and one on top stop it (by the game's rules, not tested). Loot the dungeon's chests.
2. Dig the room, layers 8 to 12, 8 x 9 blocks. Then the trench at the south edge, one block deeper (layer 7), and at its east end the shaft down to layer 4. The lane at the bottom is 3 long and 2 high. Close all holes to caves.
3. Take away glow lichen in the walls and the roof. It gives light. A dungeon with two pieces in the roof gave only about half.
4. South of the lane, dig the player's room, 3 long and 2 high (layers 3 and 4), with a tunnel to it.
5. Lower double chest in layer 2, it is the floor of the player's room. Then the hopper beside it, which points to the chest. Sneak while you click.
6. Upper double chest in layer 3 on top of that hopper. Three hoppers under the lane: the outer two point to the middle one, the middle one points to the chest.
7. The 3 slabs above the chest row, all as top slabs, so that a gap half a block high stays open below them. The ladder at the east end of the lane, on the end wall. It keeps the skeletons from crushing each other.
8. One cobblestone on top of the spawner. Without it a skeleton stands there forever.
9. Water with 6 buckets: in the north row of the room (layer 8) one on the 1st, 3rd, 5th, 7th and 8th block from the west, the gaps fill themselves. One in the west end of the trench. The water must reach the edge of the trench and the edge of the shaft but not run over it. If it does, a source is in the wrong place.
10. Take all torches out of the room, the lane and the player's room. Close your tunnel with 2 blocks from inside, no door.

## Using it

Stand in the player's room, on the lower chest, facing the lane. Look almost straight ahead, slightly down, through the gap. Every 5 minutes click for about 10 seconds, with a full sword charge each time (0.65 seconds). Sweeping Edge hits the whole lane. In the tests this was a netherite sword with Looting III, Sweeping Edge III and Sharpness V, a weaker one needs a few more hits.

Don't wait much longer than 5 minutes. From about 47 waiting skeletons on they start to crush each other, and those give nothing. In a good case 80 to 90 waited after 10 minutes, in a bad one only 57.

The spawner works while you are within 16 blocks, so you can do other things close by between two rounds. Farther away than 32 blocks the waiting skeletons may vanish.

The two double chests hold about an hour. Bows don't stack and take half of the space, so throw them out now and then.

For bone meal put the bones into the bone crafter: upper chest bones, lower double chest bone meal. In the crafter's window click 8 of the 9 fields so that they are locked and only the first is open. Not more than 18 stacks of bones at once, then empty the lower chest.

## If something is wrong

- Few skeletons: light in the room. Skeletons need full darkness, one glow lichen or a torch in the player's room is enough to disturb.
- Skeletons stand in the trench: the shaft must be 3 blocks deep below the trench, or the waiting ones hold back the next.
- Skeletons shoot at you: a slab is a bottom slab or missing.

## Tested and not tested

Tested on a local 26.3 server with Carpet, with a fake player and skipped time:
- 30 minutes each at two real spawners as in the table. Two more with 10 minutes between the rounds gave 470 (lane only 2 long) and about 465 skeletons per hour.
- No damage to the player in any run.
- All parts set singly with 6 water buckets: no difference to the file, and it ran.
- A restart with 38 skeletons waiting, all 38 were still there.
- Full chests for 10 minutes: the farm goes on, but the drops are lost. After emptying it works as before.
- 1 to 3 ms per tick for the test server.

On a real server with speed mods, 31.12.2026, this version: 490 skeletons and 1,120 bones per hour.

Not tested: building and digging by hand as a player, a turned file, real mouse clicks, the rate without Looting, and long times on Hard, where more skeletons wear armor.

## Materials

| Item | Number | For |
|---|---|---|
| hopper | 4 | 3 under the lane, 1 between the chests |
| chest | 4 | 2 double chests |
| slab, any stone | 3 | gap for the sword |
| ladder | 1 | end of the lane |
| water bucket | 6 | refill 2 buckets at a water hole, or carry 6. The file counts 9 water blocks |
| cobblestone | 1, plus 40 to 60 | on the spawner, and for holes in the walls |

The full Litematica file lists 379 cobblestone. That is every wall block, and nearly all of them are already there as rock or dungeon walls. Any full block that gives no light works.

Not in the files:

| Item | Number | For |
|---|---|---|
| sword with Looting III and Sweeping Edge III | 1 | Looting gives 2.5 times the bones |
| pickaxe | 1 or 2 | up to 400 blocks to dig |
| torches | about 10 | they stop the spawner while you build, take them all out afterwards |
| shears or an axe | 1 | glow lichen, if there is any |

[`bone-crafter`](../parts/bone-crafter.litematic): 3 chests, 2 observers, 1 crafter, 1 hopper.
