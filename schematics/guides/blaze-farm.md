# Blaze farm

A closed room around a blaze spawner in a nether fortress. The blazes sink 6 blocks into a flat lava floor, which doesn't hurt them and pushes them to a hole in the middle. They fall into a small cell. You stand in a room next to it and hit their feet through a gap one block high. They can't see you and don't shoot. No redstone.

Size 9 x 15 x 9 blocks. 387 blocks to place in open air, 377 of them cobblestone, plus up to 430 blocks to dig. Where the fortress stands in solid rock you place far fewer. One player, who clicks. Building effort: 3 of 5. The parts are simple, the digging and the work next to the spawner take the time.

## Rate (26.3, measured locally, with Looting III)

About 430 blazes, 860 blaze rods and 4,300 XP per hour while you keep clicking. That is the mean of 64 minutes in three places:

| Place | Rods per hour |
|---|---|
| Flat test ground | 960 |
| Fortress in solid rock | 760 |
| Fortress in open air | 850 |

You don't have to click all the time. With 15 seconds of clicking every 3 minutes it was still about 760 rods per hour. After 7 minutes without a click about 45 blazes are in the cell and new ones only crush others, which gives nothing.

Without Looting expect about a quarter of the rods (calculated from the drop rules, not measured). The chests hold about 4 hours, and part of the rods lands in your inventory.

## Where to build

At any blaze spawner in a fortress. Don't break the spawner. In the file it is in the middle of the 12th layer from the bottom. Line the file up with it, and turn it so that the entrance to your room is where you want to come in.

You need 11 blocks of space or rock below the spawner. Look for lava there before you dig.

## Building order

The trick is to stop the spawner first. A blaze needs a free space almost 2 blocks high. Two full layers of blocks leave none.

1. Drink a potion of Fire Resistance. Fill a square of 9 x 9 with cobblestone at the height of the spawner, and a second one directly on top. Walls of the fortress inside the square can stay, but swap fences for full blocks. Kill the blazes that are left. In the test nothing spawned in 4 minutes. The outer ring of both layers is already part of the walls.
2. Dig out 7 x 7 below the spawner, from the block under it down to 6 below. Leave the spawner and the two layers alone. Set the walls where there is air. In solid rock the rock is the wall.
3. Set the floor 7 blocks below the spawner. Two blocks in the middle stay open, the hole.
4. Below the hole build the cell, the two hoppers (sneak and click on the chests), the double chest and your room. Leave out the 2 blocks of its entrance, on the side away from the cell. Leave out also the two blocks above the gap between the cell and the chests, they are your way out in step 6.
5. Hang the two signs inside the hole, on its side wall. They must be crimson or warped. They stop the lava, blazes fall through.
6. Drink the second potion. Set one lava bucket in each of the four corners of the pit. Leave through the hole and close the two blocks above the gap from your room. The lava must cover the whole floor and none of it may come through the hole.
7. Build the wall ring one block above the two layers (2 above the spawner). Put the second block of the column on top of the spawner. The column keeps blazes from standing there.
8. Drink the third potion. Take out the inner 7 x 7 of both layers, except the block on the spawner. Start on one side and walk backwards. Then close the roof, 3 blocks above the spawner. Blazes spawn now and shoot, but they sink into the pit.

Don't put light into the room of the spawner. Blazes don't spawn in light above 11. That is also why the lava lies so deep.

## Using it

Close the entrance behind you with 2 cobblestones. No door: the doorway is open at its side, and in the test wither skeletons, piglins and husks with spears killed the player from there. Then stand in the middle of the room at the chest and look at the gap, slightly up. Hit with a fully charged sword, about every 0.65 seconds. Sweeping Edge hits the whole cell.

To stop, walk more than 16 blocks away from the spawner.

## If something is wrong

- Few blazes: light in the spawner room, or a gap in the walls. Blazes also spawn outside if there is free space within 4 blocks of the spawner, so the walls must be exactly where the file has them.
- Blazes pile up on the lava: one of the four lava sources is missing.
- Rods lie in the cell: the chests are full.

## Tested and not tested

Tested on a local 26.3 server with Carpet, with a fake player and skipped time:
- 24 minutes on flat ground (Easy) and 20 minutes each at two real spawners in generated fortresses (Normal, natural mobs on).
- The player took no damage in any of these runs.
- Changed on 29.12.2026: the first version had a door. On Hard, mobs put around the room killed the player through the open side of the doorway. With 2 blocks instead there was no damage from wither skeletons, piglins with golden spears and husks with spears around the room. The fake player closed the entrance from inside, and the farm ran 8 minutes (700 rods per hour, start included).
- 10 minutes without a click, and 24 minutes with a click phase every 3 minutes.
- 7 minutes with full chests, then emptied: the rods from the cell were collected. A restart, then 5 minutes: it ran on.
- Step 8 with half the roof open for 5 minutes, player on the roof on Normal in plain diamond armour: no damage with the potion, 5 damage (2.5 hearts) without.
- The two layers of step 1.
- A hole of one block: blazes got stuck around it (about 310 per hour). The same hole without lava: 72 per hour.
- 1 to 5 ms per tick for the test server.
- 31.12.2026, looking for savings: a pit one layer less deep saves 28 blocks and 49 blocks of digging, but gave 387 instead of 422 blazes per hour (92%), and the light at the spawner is then exactly at the limit. Two layers less: 74%. A roof one layer lower: 76%. So the design stays.

On a real server with speed mods, 30.12.2026: 167 blaze rods in 10 minutes, 155 in the same local test.

Not tested: building it by hand, above all steps 1, 6 and 8, a real player's aim, a sword without Looting, Hard.

## Materials

In the Litematica file (the spawner in it is the one that is already there):

| Item | Number |
|---|---|
| cobblestone | 377 |
| lava bucket | 4 |
| crimson sign | 2 |
| hopper | 2 |
| chest | 2 |

Any full block that doesn't burn works instead of cobblestone. Where the fortress stands in solid rock, the rock is the wall and you need much less. Nether brick and netherrack from the digging are fine too. The signs must be crimson or warped, other wood may burn at the lava.

Not in the file:

| Item | Number | For |
|---|---|---|
| cobblestone | 95 | the two layers that stop the spawner while you build, you get them back |
| potion of Fire Resistance, 8 minutes | 3 | first, lava and last step (the piglin farm gives short ones of 3 minutes) |
| sword with Looting III and Sweeping Edge III | 1 | rods only drop for a player's hit |
| pickaxe | 1 or 2 | up to 430 blocks to dig |
| scaffolding or spare blocks | about 20 | way up out of the pit |
