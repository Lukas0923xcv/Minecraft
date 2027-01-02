# Concrete maker: how to build and use it

You stand in a small cell, look straight ahead and hold both mouse buttons. The right button places concrete powder next to water, where it turns into concrete at once. The left button mines it. An observer sees each block and a dropper throws you one new powder for it, straight into your off hand. The concrete goes to a double chest.

Size: 8 long (west to east), 3 wide, 4 high, 43 blocks. It stands on flat ground, nothing to dig. Ease 1 of 5.

## Building order

Layer numbers are those of the Litematica file. The cell is at the west end, the chest on the north side.

1. Layer 1: the double chest, then the 2 hoppers (west one points east, the other points north into the chest), then the cobblestone. Leave out the 2 blocks at the far west end, one in layer 1 and one in layer 2. They are the entrance.
2. Layer 2: cobblestone, the 2 glass blocks above the chest, the ladder on the south side of the west glass block, the log, the leaves. The place between the ladder and the log stays empty.
3. Use the water bucket on the leaves. The water stays inside them. It also runs into the empty place, that is fine.
4. Layer 3: the dropper faces west, so place it while you look east. The observer looks down, so place it while you look down. Then the 2 hoppers against the sides of the dropper (sneak) and the cobblestone.
5. Layer 4: 2 barrels on the hoppers, 1 cobblestone above the cell, and the 4 dust last.

## Using it

1. Put powder of one colour into the 2 barrels, up to 54 stacks. Keep one stack for yourself.
2. Go in and close the entrance behind you with 2 cobblestones. No door and no fence gate: on Hard, husks with spears reach in through the open side of the doorway, and zombies can break a door.
3. Pickaxe in the main hand, 64 powder in the off hand.
4. Walk east until you stop. Look straight east and level: F3 shows about -90 / 0. Up to 5 degrees off in any direction is fine. At 8 degrees up, 7 degrees to the south or 12 degrees down you mine parts of the machine.
5. Hold the right button first, until a block stands in front of you. Then hold the left button as well and leave both down.

If nothing is placed, you stand too far back. One tenth of a block is enough.

When the powder runs out, you mine the jungle log. That is all that can break, the block behind it is out of reach and the cell stays shut. To go on, take off the block above the log's place, put a log back and close it again. If you stop while there is still powder in your off hand, the log stays.

Change the colour only when the machine is empty, or take the old powder out of the dropper and the 2 hoppers beside it.

About 1% of the concrete lies on the floor in front of you at the end. Reach it by taking out a side wall, or leave it.

## Making the powder

8 powder need 4 sand, 4 gravel and 1 dye. Fill all 9 slots of a crafting table with full stacks and shift-click: 512 powder at once. 7 rounds make a full load. I left out a crafter for this reason. It would need sorted feeding of three items and jams when one of them runs out. The dyes come from the flower farm (number 19), green from the cactus farm (number 20).

## Rate

Items per hour, without any refilling:

| Pickaxe | Per hour |
|---|---|
| Netherite or diamond, Efficiency V | 8,000 |
| Netherite, Efficiency IV | 7,200 |
| Diamond without enchantments | 5,200 |
| Iron without enchantments | 4,500 |

Haste II makes no difference. A full load of 3,456 powder plus the stack in your hand takes about 26 minutes and fills the double chest. Empty it before the next load. A netherite pickaxe with Unbreaking III lasts about 8,000 blocks, so 2 full loads.

Compared with working by hand (calculated from the game's rules, not measured): the same trick with both buttons works at any block next to water, but the off hand is empty after 29 seconds. A full load would need 54 refills. Placing powder in rows and mining it afterwards gives at most about 6,000 per hour of steady clicking. So the machine is worth it for a few hundred blocks or more. For one or two stacks, do it by hand.

## Tested

Local copy of 26.3 with Fabric and Carpet, a fake player as the worker.

- A full load from start to end: of 3,520 powder, 3,494 concrete arrived in the chest and hoppers, the rest lay in the machine. The off hand stayed at 62 to 64 until the barrels were empty.
- Built block by block with normal block updates, water bucket used by the fake player: no difference to the file, and it ran.
- Aim and position: 20 variants, limits as above.
- Chest full for 5 minutes, then emptied, then a server restart: it went on. After a restart you start again at step 5.
- 10 minutes at night on Hard with 8 to 19 undead mobs around: no damage. Also 1 minute each with 8 husks with spears, and with spear and baby husks after the log was gone: no damage.
- A worker twice as fast as the normal one: the dropper still kept up.
- Below 3 ms per tick for the whole test server.

On a real server with speed mods, 30.12.2026: 1,623 concrete in 10 minutes, the same as locally.

Not tested: a real player's mouse. The fake player follows the rules of the real client for both buttons, but lag is not covered. By those rules a real player could be a little faster, up to 9,000 per hour. Also not tested: a complete build by a real player, and colours other than white.

## Materials

| Item | Count | Note |
|---|---|---|
| Cobblestone | 24 | Any solid full block works |
| Hopper | 4 | 20 iron, 4 chests |
| Redstone dust | 4 | |
| Chest | 2 | One double chest |
| Barrel | 2 | |
| Glass | 2 | Above the chest, so that it opens |
| Jungle log | 1 | Take a few spare ones, see the how-to |
| Jungle leaves | 1 | Cut with shears. Any leaves work |
| Water bucket | 1 | Goes into the leaves |
| Ladder | 1 | |
| Observer | 1 | |
| Dropper | 1 | |

To use it: a netherite or diamond pickaxe with Efficiency V and Unbreaking III.

For one full load (3,456 powder): 1,728 sand, 1,728 gravel, 432 dye.
