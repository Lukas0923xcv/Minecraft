# Nether tree farm: how to build and use it

You stand in a small cell, look steeply down and hold both mouse buttons. You plant a crimson fungus, a dispenser grows it with bone meal, you mine the 4 stems, and it starts again. A small field beside it makes the new fungi. The wood is crimson or warped. It gives planks like any other wood (4 per stem), but it doesn't burn, so no charcoal and no fuel.

Why no oak or jungle: those trees need free space around them and their saplings come only from leaves. That would take dozens of pistons. A nether fungus grows in a shaft 1 block wide with a roof at any height.

Size: 19 long, 10 wide, 9 high, 232 blocks. It stands on flat ground, nothing to dig. Ease 3 of 5.

## Building order

Layer numbers are those of the Litematica file. North is where the tree clock lies, the field is in the west. All levers stay off until the end.

1. Layers 1 and 2: double chest, 2 hoppers towards it, rail on the eastern hopper, hopper minecart on the rail. Then the planks around it.
2. Layer 3: the 2 nylium, the plank floors, the dispenser south of the eastern nylium (it faces north, towards the nylium) with its clock. Leave out the observer and the bulb.
3. Layers 4 to 6: the shaft around the fungus spot, the tree clock in the north, the piston in the east. The iron block stands directly in front of the piston, with one empty block between it and the fungus spot. The other iron block closes the gap above.
4. The single dust beside the piston must look like a cross. If it is a dot, right-click it.
5. Layers 6 and 7: hopper, barrel, ladders and trapdoors of the cell. Both trapdoors stay open. Leave out the 2 planks behind the top of the ladder, they are the entrance.
6. Layers 7 to 9: dropper with its clock, the field, the row of 5 hoppers at its east end, the 6 hoppers and 2 barrels at its west end, the flush clock.
7. The observer beside the flush clock, then the observer beside the nylium (layer 3), then the copper bulb behind it.
8. Look at the bulb. It must be dark. If it is lit, break it and place it again. It must be dark before you go on, or the farm stops at the wrong fungus.
9. Fill: water bucket into the dispenser at the west end of the field. Bone meal into the dispenser from step 2 (9 stacks, lasts for many hours), into the barrel in layer 5 and into the 2 barrels under the west end of the field.

Repeaters: in the tree clock (layer 4) one stands on 1 (it leads to the piston) and one on 2, the northernmost. All others in the farm stand on 4.

## Using it

1. Switch on the 3 levers: tree clock (layer 4, north-east), dropper clock (layer 7, north of the shaft), flush clock (layer 9, west end). The upper two need a few helper blocks to reach. The one in layer 7 can stay on for good, the wart blocks may cover it later. Switch off the other two when you stop, or the field goes on using bone meal.
2. Climb the ladder at the south side and look down into the shaft from the entrance. If a mob stands in it, kill it first, it can hit you in the cell. Go in and close the entrance behind you with 2 planks, the lower one first. No door: mobs with spears reach into an open doorway even beside a closed door, and zombies on Hard can break a door. To leave, break the planks. Press against the east wall.
3. Axe in the main hand, 64 fungi in the off hand. Fill the inventory with anything, or let it fill by itself with roots and stems in the first hour. Fungi go to the off hand by themselves.
4. Press F3 and look exactly east (yaw -90) and down at 72 (71 to 73 works, up to 3 degrees sideways too).
5. Hold the right button first. When a fungus stands in front of you, hold the left one as well. Then leave both down.

If it ever stops: let go of the left button, hold the right one until a fungus stands, then press left again. It stops for good when the off hand is empty, so put new fungi there yourself.

The axe also strips most stems. Stripped stems give the same 4 planks.

After the first trees a red (or teal) cap of wart blocks grows around the shaft. That is normal and does no harm. It covers the bone meal barrel in layer 5 and the log barrel in layer 6, so clear their west side when you need them. Don't put other things within 3 blocks of the shaft.

## Rate

About 2,400 stems per hour, which is 9,600 planks. Mean of 2 runs of 24 minutes each: 2,198 with crimson and 2,570 with warped. The difference is luck, both grow with the same chance. The clock allows about 2,600 at most. About 95 to 98% of the mined stems reach the storage.

About 95% go to the double chest, the rest to the barrel in layer 6. The double chest is full after about 1.5 hours.

It uses about 2,400 bone meal per hour, so 1 per stem. The [bone meal farm](bone-meal-farm.md) gives 1,519 per hour. The barrels work as a buffer: refill the one in layer 5 every 1.5 hours, the two at the field every 2 hours. You can also lead hoppers into them.

The stock of fungi stayed between about 45 and 64 in the tests.

## Tested

Local copy of 26.3 with Fabric and Carpet, a fake player as the miner.

- Rate as above, with an axe that wears out.
- Built block by block with normal block updates: same result as the file, and it ran. That is where the lit bulb showed up.
- Server restart during play: it goes on after you start again as in step 5.
- Chest full for 5 minutes, then emptied: it went on.
- Night on Hard: no damage in 8 minutes, with only few mobs around.
- Mobs with spears, changed on 29.12.2026: the first version had a door. No husk reached it from the ground. With extra blocks around the cell to stand on, as wart blocks may lie there, husks killed the player on Hard through the open side of the doorway. With the 2 planks there was no damage from husks and baby husks with spears and from skeletons, put on every free place around the cell. Only a mob inside the shaft can hurt you.
- Climbing the ladder, walking into the cell and closing it from inside. After the change it was built block by block again and ran 6 minutes at the normal rate.
- Aim: 70.5 to 73 degrees down works, 69 and 74 don't.
- About 3 ms per tick for the whole test server.

Not tested: a real player's mouse. The fake player follows the rules of the real client for both buttons, which I read from the 26.3 client code, but lag is not covered. Also not tested: servers with speed mods, and a complete build by a real player.

## Materials

| Item | Count | Stacks | Note |
|---|---|---|---|
| Jungle planks | 106 | 1.7 | Take about 20 more as helper blocks |
| Redstone dust | 31 | 0.5 | |
| Crimson nylium | 27 | 0.4 | From the Nether, needs Silk Touch. For warped wood take 27 warped nylium instead, don't mix them |
| Hopper | 18 | 0.3 | |
| Ladder | 10 | | |
| Repeater | 10 | | |
| Dispenser | 5 | | |
| Barrel | 4 | | |
| Comparator | 4 | | |
| Lever | 3 | | |
| Iron block | 2 | | |
| Jungle trapdoor | 2 | | |
| Observer | 2 | | |
| Chest | 2 | | |
| Sticky piston | 1 | | |
| Copper bulb | 1 | | |
| Dropper | 1 | | |
| Composter | 1 | | |
| Rail | 1 | | |
| Hopper minecart | 1 | | |
| Glass | 1 | | |
| Water bucket | 1 | | Goes into a dispenser |

To run it:
- 64 crimson fungi (or warped fungi) for the start. The farm makes new ones.
- Bone meal, about 2,400 per hour of play. The three barrels and the dispensers hold about 6,900.
- Netherite axe with Efficiency V and Unbreaking III. One lasts about 2 hours.
