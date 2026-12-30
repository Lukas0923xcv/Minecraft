# Trading hall: how to build it

A row of 10 villagers, one per cell, with the job block in front. A minecart brings the villagers one at a time. When you open the gate, the villager walks along a corridor above the cells and drops into the open one by itself. There is no redstone circuit. A zombie at the entrance can bite each villager, so you can cure it for lower prices. That part is optional.

Changed on 29.12.2026: a carpet now lies in every cell. Without it a villager can walk out as soon as you break its job block.

Changed on 31.12.2026: 2 more glass blocks at the right end, against husks and zombies with spears. If your hall is already built, put one glass block on top of each of the two fences that are closest to the end wall (between the wall and the fence gate).

Size: 30 long, 8 wide, 6 high, on flat ground. Nothing to dig. Below, "front" is the side with the job blocks. The ramp is at the left end when you look at the front.

## Building order

1. Build the back wall and the dividers. The dividers are 2 planks with a bottom slab on top.
2. Set a bottom slab above every cell, at the same height as the slabs on the dividers. These are the covers. All of them must be there at first.
3. Lay a carpet on the ground in every cell, any colour. It lifts the villager by a few centimetres, so it doesn't fit under the glass when the job block is gone. The carpet must be there before the villager comes. Then set the glass in front in two rows. The row between them stays open.
4. Set the roof slabs. They are top slabs, so there are 2.5 blocks of air above the corridor. With less the villagers don't walk.
5. Build the entrance at the left: slab floor, walls, fence gate, the step in front.
6. Build the ramp: planks, redstone block, then the 6 powered rails from bottom to top.
7. Set the fence with its gate, and the torches. The fence is needed. Without it, zombies outside bit all 10 villagers in one night. Then put a glass block on each of the two fences between the right end wall and the gate. Without them, husks with spears jump there and stab the last villager over the fence.
8. Don't set the job blocks yet.

If you want the zombie, leave out the 3 planks behind the zombie's place (the only column that sticks out at the back).

## Zombie (optional)

Set the world to Hard while you use it. On Normal about half of the villagers die from the bite, on Easy all of them.

Zombies never walk onto rails, so a cart that waits on a rail stays empty. This small trap solves it. It is in [`zombie-trap`](../parts/zombie-trap.litematic) (8 blocks): its first layer stands on the ground, and the 3 planks in a row in the second layer lie directly against the back of the hall, the middle one in the open column.

1. Build the trap: 5 planks at head height, 1 plank on the ground with a lever on its outer side, and the open fence gate at head height. Set the gate on a loose block and take that block away. Switch the lever on.
2. At night, with armour on, climb onto the middle plank next to the hall. Take the block you used as a step away. Let a grown zombie see you. It walks under the gate and stands in the gap below you, where it can't reach you.
3. While it stands in the gap, close the gate from above with a click. Now and then it steps out for a second, so look first.
4. Go down to the side without the lever and stay 2 to 3 blocks away. Through the gap at foot height, put a powered rail on the ground under the zombie, then a normal rail between it and the hall. That one goes up by itself. Give the zombie a name tag, or it can vanish.
5. Break the middle plank next to the hall and at once click a minecart onto the powered rail, through the same gap. The zombie sits in it and rolls into the hall by itself.
6. Take the rail that goes up away and set the 3 planks there at once. The zombie stays in its minecart for good. Remove the trap.

## Bringing in villagers

Start with the cell farthest from the entrance and work back. For each villager:

1. Break the cover above the cell. From the front you can see it under the glass. Then set the job block in front of this cell. A job block at a closed cell confuses the villagers and makes them slow.
2. Close the fence gate in the entrance.
3. Put the minecart on the lowest rails with a grown villager in it. It drives up by itself and tips into the entrance.
4. With the zombie: wait until it has bitten, about 5 to 8 seconds.
5. Stand on the step and break the minecart through the opening. Aim at its upper edge.
6. Open the gate. A villager was in its cell after 2 to 7 seconds. A zombie villager follows you: stand in front of the open cell, about 4 blocks back, and wait until it drops in (7 to 23 seconds).
7. Zombie villager: throw the splash potion of weakness at it, then use the golden apple on it. It takes 3 to 5 minutes, and you can bring in the next one meanwhile.

The covers of filled cells stay away. If you want to replace a villager later, put covers on the open cells in front of it first.

From the villager breeder: lead its rail to the lowest rail of the ramp. Take out the plank and the fence at the left end of the ramp for that. Put them back when you are done, because zombies can use the gap.

## Lightning

Put a lightning rod on the ground about 8 blocks away, under open sky: a strike near a villager turns it into a witch (known game rule). The rod itself was tested for the [chicken farm](chicken-farm.md) and the [big bamboo farm](big-bamboo-farm.md), not here.

## Use

- Trade once with each villager, then it keeps its job. Before that you can break and reset the job block to get other offers. Wait about 10 seconds after you set it. Only do this in cells with a carpet.
- To keep the price low, make only half of the possible sales per refill, for example 8 of 16. If you always sell out, the price doubles within a day.
- Fletchers (sticks), farmers (melons, pumpkins, carrots, potatoes) and masons (clay, stone) are good for emeralds. Librarians sell books.
- Don't put beds in the hall. They aren't needed for restocking, and without them the villagers make no iron golems.
- Longer hall: remove the 3 upper planks of the right end wall, the fence there and the 2 glass blocks on it. Place [`trading-hall-4-more-cells`](../parts/trading-hall-4-more-cells.litematic) so that its first column lies on the old end wall. It can be repeated. I tested up to 14 cells.

## Rate

- Each villager refilled its sold out offers 2 times per Minecraft day (20 minutes), measured over 2 full days with 10 villagers and 8 jobs.
- One fletcher who buys sticks, measured with real purchases over 4 Minecraft days each:

| Sales per refill | Emeralds per hour | Sticks per emerald |
|---|---|---|
| 8 of 16 | 48 | 31 to 32 |
| all 16 | about 86 | 32 at the start, 64 from the second day on |

- After a cure, 32 rotten flesh for 1 emerald became 26, and expensive offers fell by up to 25 emeralds. A price never goes below 1.

## Tested

Local copy of 26.3 with Fabric and Carpet, with a fake player.

- Filling: all 10 cells in one run, 14 of 14 with the longer hall. Every villager took the right job.
- Zombie: a fake player pushed its minecart in. 3 villagers in a row were bitten, walked to their cells and were cured there. Prices were lower for all 3.
- Zombie trap: a fake player did the clicks on gate, rails and cart, the zombie walked by itself. 11 of 12 zombies rode into the hall, the player took no damage while the zombie was in the trap. The 12th had just stepped out when the gate closed. The planks and the lever were placed by command and the name tag was left out. A zombie brought in this way bit both villagers that arrived. What failed first: a waiting cart, a cart from the slope and a pushed cart, 0 of 12.
- Reach: from the front the player broke the minecart, opened the gate, broke a cover and opened the trade window of all 10 villagers.
- Night: 10 zombies outside the fence for 5 minutes on Hard. No villager was bitten.
- 10 husks with spears outside the fence, 2 minutes in front and 2 minutes behind the hall: no villager was hurt. The player is hit through the fence when standing directly at it. 2 blocks away from it there was no damage, so stay close to the villagers at night.
- Longer spear test on Hard, 31.12.2026, 8 to 24 husks at a time at every side: without the 2 glass blocks the last villager was hit 4 times in 29 minutes, for 4 or 5 of its 20 health each. With them, no hit in 34 minutes with 24 husks at that end. Also 10 minutes of desert night with natural monsters: all 10 villagers alive. A mob that is already inside the fence can still hit every villager.
- Purchases: a small test mod clicked an offer and the result, with the same server calls as a real client. All 10 villagers traded.
- Broken job blocks: without the carpet 3 to 6 of 10 villagers were out of their cells within a second. With it none came out in 15 seconds, in two rounds. Filling all 10 cells and 3 cures in a row were repeated with the carpets and worked.
- Restart: all villagers kept their jobs, the zombie stayed.
- No golems in 2 days.

Not tested: Normal and Easy difficulty, more than 3 cures, and servers with speed mods. In the tests a script placed the blocks and put each villager into its minecart.

## Materials

[`villager-trading-hall_10-villagers_medium`](../villager-trading-hall_10-villagers_medium.litematic) (10 cells):

| Item | Number |
|---|---|
| jungle planks | 128 |
| jungle fence | 45 |
| glass | 46 |
| jungle slab | 44 |
| white carpet | 10 |
| torch | 6 |
| powered rail | 6 |
| lectern | 3 |
| jungle fence gate | 2 |
| fletching table | 1 |
| composter | 1 |
| smithing table | 1 |
| blast furnace | 1 |
| grindstone | 1 |
| stonecutter | 1 |
| brewing stand | 1 |
| rail | 1 |
| redstone block | 1 |

Not in the file: 1 minecart for the villagers. The job blocks are an example, use the ones you want.

For lower prices also 1 minecart, 1 name tag, 1 powered rail, 1 rail, the trap (6 planks, 1 fence gate, 1 lever, in [`zombie-trap`](../parts/zombie-trap.litematic)), armour and a zombie, then per villager 1 splash potion of weakness and 1 golden apple.

[`trading-hall-4-more-cells`](../parts/trading-hall-4-more-cells.litematic) (each time you make the hall longer; you get back about 6 fences, planks, 2 glass and a gate from the old end):

| Item | Number |
|---|---|
| jungle planks | 49 |
| glass | 20 |
| jungle slab | 17 |
| jungle fence | 12 |
| white carpet | 4 |
| lectern | 3 |
| torch | 2 |
| fletching table | 1 |
| jungle fence gate | 1 |

Also 1 lightning rod (3 copper ingots), it is not in the Litematica file.
