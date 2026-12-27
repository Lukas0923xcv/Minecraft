# Oozing slime farm

Size: 20 by 27 blocks, 34 high. Minecraft 26.3. The schematic has blocks only, no golem and no potions.

## Look at it
On Load Balancing: `/function oozefarm:go` puts you in the player's spot, looking the right way. It stands at 1400 55 1000.
`/function oozefarm:place` rebuilds it with golem and potions, and everything in its barrels is deleted. `/function oozefarm:remove` takes it away.

## How it works
- Mobs spawn in two dark rooms at the top and fall onto a floor of 32 trapdoors.
- Every 72 seconds a timer throws one splash potion of Oozing at them, then opens the floor. The fall of 23 blocks kills most of them.
- Each mob with Oozing leaves 2 medium slimes. They split into small ones, and those drop the slime balls.
- The slimes hunt the iron golem behind the low wall, so they all come to your window. You hit them through a slit that no slime fits through.
- Hoppers under the window bring the slime balls to the two barrels in the ground outside the door.

## Using it
- Stand in the small room, walk against the front wall and look at yaw 180, pitch 24 (F3 shows it). Hit every 13 ticks (0.65 s) with a Looting III sword that has Sweeping Edge III.
- Potions go into the barrel at the top. The ladder is on the back of the shaft. The barrel holds 27, enough for 32 minutes. The hoppers and the dispenser behind it hold up to 39 more.
- Mob drops such as gunpowder and arrows land in the same barrels.

## Building it in survival
- Blocks: 2,377 of any solid block, 400 slabs, 76 trapdoors, 57 redstone, 30 hoppers, 25 repeaters, 24 ladders, 3 comparators, 3 barrels, 2 sticky pistons, 2 glass, 1 dispenser, 1 redstone block, 1 door, 1 iron golem.
- Put 90 of one item into one hopper of the timer (64 and 26). More items make bigger batches, so fewer potions for the same slime.
- Build the golem inside its room (it needs 3 blocks of height) or push it in before you close the roof.
- Both dark rooms need to be completely dark. Light up or slab the ground and caves around the farm, or mobs spawn there instead.
- Stay in the room: mobs only walk to the edge when you are within 32 blocks.
- Splash potion of Oozing: slime block into an awkward potion, then gunpowder.

## Test on Load Balancing, 27.12.2026, 19:20 to 19:30 Zurich
- 8 potions, 10 minutes: 1,090 slime balls. That is 136 slime balls (15 slime blocks) per potion, and about 6,450 slime balls (717 blocks) per hour.
- 20 TPS, 2.5 ms per tick. The golem and the player took no damage.
- The hit was a fake player with Looting III, Sweeping Edge III and Sharpness V, one hit every 13 ticks.
- Nearly everything lands in one of the two barrels. It is full after about 15 to 20 minutes, so connect your storage there.
