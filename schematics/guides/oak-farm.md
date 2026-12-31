# Oak farm: how to build and use it

You stand in a small cell, look steeply down and hold both mouse buttons. You plant an azalea, dispensers grow it into an oak tree with bone meal, two pistons push the trunk in front of you and you mine it. A moss field beside it makes the new azaleas. The wood is normal oak: 4 planks per log, and it burns, so it also gives charcoal.

Why oak and not jungle: jungle saplings come only from jungle leaves, and few of them. An azalea always grows into an oak and comes from bone meal on moss, so no leaves have to be collected. A tree also accepts logs as walls, so it grows in a shaft 1 block wide.

Size: 27 long (west to east), 9 wide, 9 high, 231 blocks. It stands on flat ground, nothing to dig. Leave 7 blocks free around the shaft. Ease 3 of 5.

Simpler since 31.12.2026: two observers replace one of the three clocks, and scaffolding replaces the ladder. If you already built the older version (251 blocks), it can stay as it is.

## Building order

Layer numbers are those of the Litematica file. The moss field is in the west. North is the side of the two observers at the dropper. Both levers stay off until the end.

1. Layers 1 and 2: double chest, the 3 hoppers, rail, hopper minecart on the rail. The minecart stands under the dirt block.
2. Layers 3 and 4: dirt, the 2 obsidian, the 2 dispensers at the dirt (one north, one east, both face the spot above the dirt), the hoppers that feed them. The repeater stands on 1.
3. Layers 5 to 7: the log walls. Every log in the file must be a log. With planks there no tree grows.
4. The 2 sticky pistons in the east face west. The torch hangs on the north side of the plank beside the upper piston.
5. Piston clock in layer 6: the repeater beside the plank with the torch stands on 1, the two in a row on 4, the one that points back to the comparator on 2.
6. The cell: hopper as floor, barrel under the entrance, both trapdoors open at the west side, 5 scaffolding from the ground up in front of the entrance (click the lowest one each time). Leave out the 2 planks above that barrel, they are the entrance. Behind it the composter, a hopper above it, the sign and the dropper, which points down.
7. Layers 7 to 9: moss field with the hopper row at its east end, 2 dispensers under the moss that point up, dust between them, 2 barrels, water dispenser and flush clock. All 5 repeaters of the flush clock stand on 4.
8. The observer behind the water dispenser, then the two observers at the dropper (layer 8). Place them after everything else: the first against the north side of the dropper while you look north, the second behind it while you look south. They face each other and start to click at once. If they are quiet, break one and place it again. They run for good, take one out if the noise bothers you.
9. Fill: water bucket into the dispenser at the west end of the field, bone meal into the other 4 dispensers (9 stacks each) and into 4 barrels: the 2 at the west end of the field and the 2 in layer 5 that stand beside hoppers in the north-west and south-east. The barrel under the entrance stays empty.

## Using it

1. Switch on the 2 levers: piston clock (layer 6, east end) and flush clock (layer 9, west end). Switch off both when you stop, or the farm goes on using bone meal.
2. Climb the scaffolding at the south side (5 pieces on top of each other, stand inside and hold jump) and look down into the shaft from the entrance. If a mob stands in it, kill it first, it can hit you in the cell. Go in and close the entrance behind you with 2 planks, the lower one first. No door: mobs with spears reach into an open doorway even beside a closed door, and zombies on Hard can break a door. To leave, break the planks. Press into the north-east corner. You stand on the rim of the hopper.
3. Axe in the main hand, 64 azaleas in the off hand. Fill the inventory with anything, or let it fill by itself with logs in the first hours.
4. Press F3 and look at yaw -63, pitch 66 (between east and south-east, steeply down). Yaw -64 to -62 and pitch 65 to 66.7 work.
5. Hold only the right button first. When an azalea or a tree stands in the shaft, your aim is right. Then hold the left button as well and leave both down.

Don't hold the left button before an azalea stands. With a wrong aim you cut the walls.

If the off hand is ever empty, the farm stops for good. Put new azaleas there and start again at step 5. The stock stayed between 43 and 64 in the tests.

No azaleas yet: switch on the flush clock and stand in the cell with an empty inventory. The field gives about 15 plain azaleas per minute. Flowering azaleas grow into the same oak, but they don't stack with the plain ones, so don't mix them.

The axe strips about two thirds of the logs. Stripped logs give the same 4 planks.

After the first trees, leaves and a few logs fill the air up to 6 blocks around the shaft. That is normal. Don't put other things there.

## Rate

About 2,850 oak logs per hour, which is 11,400 planks. Two runs of 24 minutes gave 2,862 and 2,880, a block by block build 2,760 in 5 minutes. About 90% go to the double chest, the rest to the barrel under the entrance. The double chest is full after a bit more than an hour.

It uses about 4,000 bone meal per hour, so 1.4 per log. That is a lot: the [bone meal farm](bone-meal-farm.md) gives 1,519 per hour. With that alone you can run this farm about 23 minutes per hour. The bones from the [mob farm](mob-farm.md) (750 per hour) give 2,250 more. Refill the barrels about every 1.5 hours.

Compared with an axe by hand: a netherite axe with Efficiency V takes 7 ticks per log, so at most 10,300 logs per hour without a single step. I didn't measure real chopping. Someone who works actively on big 2 x 2 jungle trees can probably beat this farm. The farm is worth building for wood while you are away from the keyboard. For jungle wood, chop big jungle trees by hand.

The [nether tree farm](nether-tree-farm.md) gives about 2,400 crimson or warped stems for 2,400 bone meal. It is the better choice if you only need planks and are short of bone meal.

## Tested

Local copy of 26.3 with Fabric and Carpet, a fake player as the miner.

The present version, 31.12.2026: 2,880 logs per hour in 24 minutes, the old one gave 2,862 and 2,880. Side by side for 10 minutes: 2,964 and 3,120. Built block by block with normal updates: no difference to the file, and it ran. A fake player climbed the scaffolding and walked into the cell. After a server restart it went on, the observers too. Not repeated: the full chest, night and spears. The cell itself is unchanged.

The points below are from the versions before:

- Rate as above, with an axe that wears out.
- Built block by block with normal block updates: no difference to the file, and it ran.
- Mobs with spears, changed on 29.12.2026: the first version had a door. No husk reached it from the ground. With extra blocks around the cell to stand on, as leaves may lie there, husks hurt the player on Hard through the open side of the doorway. With the 2 planks there was no damage from husks and baby husks with spears and from skeletons, put on every free place around the cell. Only a mob inside the shaft can hurt you.
- Climbing the ladder, walking in, closing the entrance from inside and pressing into the corner. After the change it was built block by block again and ran 5 minutes at the normal rate.
- 11 aims in the range above, all of them worked.
- Server restart during play: it goes on after you start again as in step 5.
- Chest full for 3 minutes, then emptied: it went on.
- Night on Hard: no damage in 6 to 7 minutes, with 8 to 20 mobs around.
- About 3.5 ms per tick for the whole test server.

Restart, full chest and night were tested with the player 0.3 blocks lower in the hopper and another aim. The farm itself was the same.

On a real server with speed mods, 30.12.2026: 369 logs in 10 minutes, 368 in the same local test.

On a real server with speed mods, 31.12.2026, this version: 2,740 logs per hour.

Not tested: a real player's mouse. The fake player follows the rules of the real client for both buttons, but lag is not covered. Also not tested: a complete build by a real player, and hours without a break.

## Materials

| Item | Count | Stacks | Note |
|---|---|---|---|
| Jungle planks | 78 | 1.2 | Take about 20 more as helper blocks |
| Moss block | 35 | 0.5 | One block is enough to start: bone meal on moss turns stone around it into moss |
| Hopper | 28 | 0.4 | |
| Redstone dust | 21 | 0.3 | |
| Oak log | 23 | 0.4 | Any log works, stripped ones too. It must be logs, not planks |
| Repeater | 10 | | |
| Scaffolding | 5 | | |
| Dispenser | 5 | | |
| Barrel | 5 | | |
| Comparator | 2 | | |
| Lever | 2 | | |
| Obsidian | 2 | | |
| Chest | 2 | | |
| Sticky piston | 2 | | |
| Jungle trapdoor | 2 | | |
| Observer | 3 | | |
| Dropper, composter | 1 each | | |
| Rail, hopper minecart | 1 each | | |
| Redstone torch, jungle sign, dirt | 1 each | | |
| Water bucket | 1 | | Goes into a dispenser |

To run it:
- 64 azaleas (the plain ones, not flowering) for the start. The farm makes new ones.
- Bone meal, about 4,000 per hour of play. The 4 barrels and 4 dispensers hold about 9,200.
- Netherite axe with Efficiency V and Unbreaking III. One lasts about 1.5 hours.
