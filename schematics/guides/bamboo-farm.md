# Bamboo farm

Minecraft 26.3, no bone meal. A flying machine cuts the bamboo, minecarts collect it, and a crafter makes blocks of bamboo.

- [`bamboo-farm_530-bamboo-blocks-per-hour_medium`](../bamboo-farm_530-bamboo-blocks-per-hour_medium.litematic): 46 x 7 x 14 blocks, packs the blocks into shulker boxes. The three lowest layers go into the ground.
- [`bamboo-farm-without-loader`](../parts/bamboo-farm-without-loader.litematic): 42 x 6 x 14 blocks, one double chest. The two lowest layers go into the ground.

Changed on 31.12.2026: 73 powered rails instead of 360, and no long trenches. If your older version stands already, leave it. It makes 3% more.

## Rate

About 530 blocks of bamboo per hour (1,060 planks) is a safe number. In a test of 5 game days without the first one it made 609, and 616 with speed mods. On a real server with speed mods, 31.12.2026, the file without loader made 580 per hour over 9 days.

## Materials (with loader)

| Item | Number |
|---|---|
| Powered rail | 73 |
| Rail | 287 |
| Jungle planks | 199 |
| Hopper (without the 9 for the minecarts) | 22 |
| Jungle leaves | 16 |
| Redstone block | 37 |
| Dirt | 677 |
| Bamboo | 339 |

Also: 9 slime blocks, 9 hopper minecarts, 16 cobblestone, 14 redstone dust, 4 chests, 3 ladders, 3 observers, 2 each of comparator, repeater, daylight detector and sticky piston, 1 each of crafter, dispenser, piston and glass, and empty shulker boxes.

The powered rails take 78 gold ingots, because you craft 6 at a time.

317 of the dirt only holds up rails and redstone. On flat, solid ground you don't need it. The other 360 lie on the rails, under the bamboo.

## Build

Layers are those of the file with loader. Layer 3 is the top layer of the ground.

1. Dig the pit for the loader (3 deep, see the file), the hole for the crafter and its redstone, two holes per lane for the hoppers, and one hole for each redstone block.
2. Place the hoppers, the redstone blocks, the crafter corner and the loader. Sneak while placing hoppers. Both repeaters of the loader are set to 4 (three clicks). Right-click the comparator beside the crafter once, its front torch must be lit. Leave out the loader's jungle plank for now.
3. Keep every redstone block where the file has it. A redstone block beside a hopper locks the hopper.
4. Place the 9 planks at each end of layer 4, then the rails, one lane after the other. Look along the lane while you place them. Powered rails are number 1 to 4, 14, 27, 39 and 40, counted from the hopper end. In the lane next to the crafter number 5 is powered too.
5. Put a hopper minecart on the last rail of each lane, at the end away from the hoppers. They are not in the file. Cover the rails with dirt.
6. Plant the bamboo. Places that are empty in the file stay empty. Build the walls and the leaves.
7. Build the machine: slime blocks and 2 planks, then the 2 sticky pistons, then both daylight detectors, and the 2 observers last. If the detectors come after the observers, the machine can start too early and break the leaves.
8. First shulker box: stand on the ladder, sneak and click the dispenser at the back of the gap with an empty shulker box. Then place the jungle plank in front of it, still sneaking. Put empty shulker boxes into the upper double chest.
9. Torches on the walls and a lightning rod about 8 blocks beside the farm. Don't leave out the torches: in a test without them, rotten flesh got into the hoppers, and one day gave only 118 blocks and loose bamboo.

## Use

- 54 empty shulker boxes last about a week. When they run out, further bamboo is lost: refill them and place the first box by hand again.
- Empty the lower chest in time. When it is full, full boxes disappear.

## Not tested

Building it by hand, and the shulker loader on a real server.
