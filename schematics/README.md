# Farm schematics

Litematica files for Minecraft Java 26.3. The file name says what the farm makes, how much per hour and how hard it is to build.

To download one, click the file and then the download button at the top right ("Download raw file"). Put it into the `schematics` folder of your Minecraft folder and load it with the [Litematica](https://modrinth.com/mod/litematica) mod.

| Farm | Makes per hour | Difficulty | Size (x, height, z) | Player | File |
|---|---|---|---|---|---|
| Wool | 1,100 wool, up to 16 colours | easy | 39 x 7 x 4 | nearby | [Download page](wool-farm_1100-wool-per-hour_easy.litematic) |
| Bone meal | 1,500 bone meal | easy | 1 x 5 x 2 | nearby | [Download page](bone-meal-farm_1500-bone-meal-per-hour_easy.litematic) |
| Piglin bartering | 19,700 items from 3,600 gold ingots | easy | 4 x 11 x 6 | nearby | [Download page](piglin-bartering-farm_19700-items-per-hour_easy.litematic) |
| Enderman | 34,000 XP and 3,200 ender pearls | easy | 46 x 5 x 20 | one, hits | [Download page](enderman-farm_34000-xp-and-3200-pearls-per-hour_easy.litematic) |
| Bamboo with bone meal | 4,200 bamboo in 7 minutes from 2,880 bone meal | easy | 8 x 7 x 3 | refills it | [Download page](bamboo-farm-with-bone-meal_4200-bamboo-in-7-minutes_easy.litematic) |
| Bamboo with shulkers of bone meal | 1,000 blocks of bamboo (2,000 planks), in shulker boxes | medium | 7 x 12 x 6 | nearby | [Download page](bamboo-farm-with-bone-meal-shulkers_1000-bamboo-blocks-per-hour_medium.litematic) |
| Bamboo | 530 blocks of bamboo (1,060 planks), in shulker boxes | medium | 46 x 9 x 14 | nearby | [Download page](bamboo-farm_530-bamboo-blocks-per-hour_medium.litematic) |
| Melon and pumpkin | 900 melon slices (100 melons) and 195 pumpkins | medium | 11 x 5 x 11 | nearby | [Download page](melon-pumpkin-farm_900-melon-slices-and-195-pumpkins-per-hour_medium.litematic) |
| Creeper | 15,000 gunpowder, high above an ocean | medium | 24 x 149 x 19 | one, hits | [Download page](creeper-farm_15000-gunpowder-per-hour_medium.litematic) |
| Villager crops | 7,900 crops, half potatoes, half carrots | medium | 21 x 44 x 21 | nearby | [Download page](villager-crop-farm_7900-potatoes-and-carrots-per-hour_medium.litematic) |
| Iron | 2,700 iron ingots | medium | 48 x 32 x 37 | nearby | [Download page](iron-farm_2700-iron-per-hour_medium.litematic) |
| Slime | 6,400 slime balls | medium | 20 x 34 x 27 | one, hits | [Download page](slime-farm_6400-slime-balls-per-hour_medium.litematic) |
| Automatic slime | 5,400 slime balls, as 600 slime blocks | hard | 23 x 19 x 17 | nearby | [Download page](automatic-slime-farm_5400-slime-balls-per-hour_hard.litematic) |
| Sugar cane | 550 sugar cane, enough for 550 paper | medium | 49 x 16 x 14 | nearby | [Download page](sugar-cane-farm_550-paper-per-hour_medium.litematic) |
| Super smelter | smelts 23,000 items | medium | 51 x 8 x 8 | nearby | [Download page](super-smelter_23000-items-per-hour_medium.litematic) |
| Gold | 685,000 gold ingots | very hard | 37 x 127 x 98 and 272 x 6 x 272 | two, one hits | [Overworld](gold-farm_685000-ingots-per-hour_very-hard_part-1-overworld.litematic), [Nether](gold-farm_685000-ingots-per-hour_very-hard_part-2-nether.litematic) |
| Villager breeder | 5 villagers, or 12 with extra carrots | medium | 12 x 5 x 14 | nearby | [Download page](villager-breeder_5-to-12-villagers-per-hour_medium.litematic) |
| Villager trading hall | 10 villagers to trade with | medium | 30 x 6 x 8 | trades | [Download page](villager-trading-hall_10-villagers_medium.litematic) |

"Nearby" means that somebody has to be close enough to keep the farm loaded. The rates were measured in test worlds at 20 ticks per second, with the farms placed by command. Most have not been built by hand yet.

- Easy: few blocks, little or no redstone.
- Medium: many blocks, some redstone, or villagers to move.
- Hard: exact redstone, or a long preparation.
- Very hard: a project for weeks.

## What to know before you build

Litematica shows the blocks. Mobs and most items in chests, hoppers and dispensers you have to add yourself.

### Wool farm

16 sheep in a row, one per cell. An observer sees when a sheep eats grass, and a dispenser shears it.

- Add 16 sheep, shears in each of the 16 dispensers, and a hopper minecart on the last rail, at the end away from the chest.
- Dye the sheep if you want colours.
- The third layer from the bottom is the grass at ground level.

### Bone meal farm

Turns spare crops into bone meal, about 10 crops for 1. It reaches the full rate only while the input chest at the top has crops in it. Poisonous potatoes don't work.

### Piglin bartering farm

Build it in the Nether. You put in gold ingots, the piglins trade them. Per hour that gives for example 1,260 quartz, 311 obsidian and 234 ender pearls.

- Lure in 6 to 8 grown piglins with gold and give each one a golden helmet, so it doesn't despawn.
- The ninth layer from the bottom is ground level.

### Enderman farm

Build it in the End, with the lowest corner of the file at 298 48 -10. Reach it over a bridge of bottom slabs from the arrival platform, so no endermen spawn on the way.

- Put an endermite with a name tag into a boat on the roof. The endermen run to it.
- Stand at x 300, z 0 and hit with a Sweeping Edge III sword.

### Bamboo farm with bone meal

Five small modules. Dispensers grow the bamboo with bone meal, and pistons break it. One bone meal gives about 1.5 bamboo.

- Fill the 5 dispensers with bone meal. That is 2,880 for all of them, 9 stacks each.
- Lever off means running. Click the lever on and off once after building. Do the same if the farm ever stands still.
- Wait about 7 minutes between two fills, and empty the barrels in between.
- Keep the cobblestone roof and the repeater, or about 16% of the bamboo gets lost.

### Bamboo farm with shulkers of bone meal

You put in shulker boxes full of bone meal and get shulker boxes full of blocks of bamboo. The emptied boxes are filled again. 7 boxes of bone meal gave 1,989 blocks in about 2 hours.

- Set the two lowest repeaters (layer 3) to 4, all others stay at 1.
- Before you place the jungle plank in layer 3, sneak and click the dispenser at the back of the gap with an empty shulker box. Then place the plank.
- Put only shulker boxes of bone meal into the top chest. Then click the lever on, wait a second and click it off. Off means running. Do the same if the farm ever stands still.
- The full boxes are in the lowest double chest. The last one, not full yet, stays in the gap behind the plank.
- Emptied boxes fall out now and then (1 of 81 in the test).

### Bamboo farm

Works without bone meal. A flying machine cuts the bamboo, minecarts collect it, a crafter makes blocks of bamboo, and a loader packs them into shulker boxes.

- Put 9 hopper minecarts on the rails, one on the last rail of each lane, at the end away from the loader.
- Every rail has dirt under it in the file. Where the ground is already solid, you can leave that dirt out.
- The front torch of the comparator beside the crafter must be lit. If it is not, right-click the comparator once.
- The four lowest layers go into the ground.
- Place the two daylight sensors last.
- Before you place the jungle plank in front of the piston gap, stand on the ladder, sneak and click the dispenser at the back of the gap with an empty shulker box. Then place the plank.
- Put empty shulker boxes into the upper double chest. 54 last about a week. When they run out, further bamboo is lost: refill them and place the first box by hand again.
- Empty the lower chest in time. When it is full, full boxes disappear.

### Melon and pumpkin farm

Pistons break the melons and pumpkins as soon as they grow, and hoppers collect them. It needs open sky.

- Pour the water in the middle before you plant. If the stems don't come with the file, plant the seeds by hand.
- The first 30 to 40 minutes are slow, until the stems are grown.
- For more, build several side by side, each one 10 blocks further east.

### Villager breeder

Works by itself with 2 grown villagers and makes about 5 new ones per hour. With 4 grown villagers and 128 carrots thrown in every 10 minutes it makes about 12.

- Bring in 2 grown villagers without a job and give them 64 carrots to start.
- Pour one bucket of water into the field and two into the channel.
- Open the 12 lower trapdoors and keep the 6 upper ones closed.
- Bring one minecart for every villager you fetch. The breeder can be joined to the trading hall.

### Villager trading hall

10 cells, each with its own job block. Villagers refill their trades twice per Minecraft day.

- Bring in 10 villagers. Place each job block only when you open its cell, or the wrong villager takes the job.
- A zombie for curing villagers is optional.

### Gold farm

Zombified piglins, for two players. One stands in the Nether half, the other hits in the overworld half. The two files belong together.

- It only works in the corner of the world border. Lowest corner of the overworld half: 29999931 56 29999873. Of the Nether half: 3750064 0 3750064. The area in the Nether has to be nether wastes.
- About 104,000 bedrock blocks and 0.8 to 1.4 million other blocks have to go in the Nether, and about 1,200 portals have to be lit.
- All 480 item filters have to be filled by hand: 28 with gold ingots and 452 with gold nuggets, plus four renamed papers or sticks as blockers in the two upper hoppers.
- The hitting player needs Smite V, Sweeping Edge III and Looting III, a golden helmet, Strength II from the beacon, and an armor stand on the floor in front of them. Hit it every 0.6 seconds.
- Set the simulation distance to 8. The rate was measured on a fast server with optimization mods. A normal server slows down and makes less.

### Creeper farm

33 floors with one snow golem each. No cats. The design follows Abfielder's 32k creeper farm.

- The place decides how much you get. Build it over an ocean, about 150 blocks from land, with the lowest layer at y 130. There it made 14,200 to 15,400 gunpowder per hour.
- At sea level on an ocean it made only 800 to 2,300, and on land with unlit caves 500 to 1,100. A flat world without caves gave 17,100 to 19,100.
- Don't build it in a desert, savanna, badlands or the Nether, because snow golems melt there.
- Build one snow golem in the glass cell of every floor.
- Stand in the killing room at the bottom and hit every 0.65 seconds with a Looting III and Sweeping Edge III sword. Bring food.
- High above an ocean, leave out the six torches in the lowest layer. On a flat world, place them on the ground under the farm, otherwise other mobs gather there.
- The trapdoors can be any wood. Don't put glass into the outer walls, because daylight stops the spawning.
- Put empty shulker boxes into the top chest of each of the three box fillers, and one by hand into the gap under each piston before the first gunpowder arrives.
- Don't eat the cakes in the box fillers. They set when a full box is swapped, at 1,604 gunpowder.
- Empty the chests with the full boxes in time. Each filler has room for 54.
- If a filler stops, open its box and take out everything that isn't gunpowder.

### Villager crop farm

5 floors of carrots below, 5 floors of potatoes on top. Based on the 4-crop villager farm by Digiklone.

- It needs 50 villagers: 4 farmers and 1 villager without a job on each floor. It also needs 40 hopper minecarts.
- Trade once with every farmer. Otherwise some become fishermen, because of the barrel in the middle, and stop harvesting.
- For a smaller farm, build fewer floors. One floor makes about 790 crops per hour.

### Iron farm

9 rooms with 3 villagers, 3 beds and a zombie in a minecart each: 27 villagers and 9 zombies. A timer shows all zombies at the same moment, so all golems appear together.

- Put exactly 50 of one item into one hopper of the timer.
- Use glass where the file has glass, because golems can't spawn on it.
- Build it more than 100 blocks away from other villagers and beds.

### Slime farm

A timer throws Splash Potions of Oozing at normal mobs, and slimes come out when they die. You hit the slimes through a slit.

- One potion gives about 136 slime balls. The farm uses about 48 potions per hour. They go into the barrel at the top.
- Put 90 of one item into one hopper of the timer, and one iron golem into the room behind the low wall.
- Hit every 0.65 seconds with a Looting III and Sweeping Edge III sword.
- Light up the ground and the caves around it. The two rooms at the top have to be completely dark.
- The barrels are full after 15 to 20 minutes, so connect your own storage.

### Automatic slime farm

1,000 chickens lay eggs, the chicks get Oozing and turn into slimes. The farm brews its own potions, and nobody has to hit anything.

- Per hour it needs 15 glass bottles, 5 gunpowder, 5 nether wart and a little blaze powder. Don't let gunpowder or nether wart run out while bottles are left.
- Put 8 slime blocks into the slime dropper once at the start, 300 redstone dust into the right hopper of the clock, and a hopper minecart on the rail under the chickens.
- The farm raises its own chickens. By calculation that takes 3 to 5 hours.
- The rate was measured with 1,000 chickens. Nobody has built it by hand in survival yet.

### Sugar cane farm

A flying machine cuts the cane, minecarts collect it, and a box filler packs it into shulker boxes. It needs open sky.

- Put one hopper minecart on the last rail of each of the 6 lanes, at the end away from the chest, before you cover the lane with dirt.
- Place the leaves by hand, or they decay. Don't replace them with other blocks near the machine, because slime drags most blocks along.
- Place the two daylight sensors last. They start the machine.
- In the crafter, close six slots so that only the middle column stays open: shulker shell, chest, shulker shell. Then fill one barrel with shells and the other with chests, and never let one run empty.
- Put one empty shulker box into the dispenser and one into the gap in front of it.

### Super smelter

64 furnaces. Four hopper minecarts spread the items and the fuel evenly over all of them.

- Put exactly 20 of one item into one hopper of the timer.
- Keep the zigzag curves of the rails as they are, or two carts can block each other.
- Items go into the two chests above the station, fuel into the chest next to the furnaces.
- At full speed the output chests are full after about 36 minutes, so connect your own storage.
- Tested with raw iron and coal only.
