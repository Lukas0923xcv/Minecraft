# Cobblestone and stone farm: how to build it

You stand in a small cell and hold the left mouse button. In front of you are 5 spots in a line. Lava falls onto water in each spot and makes stone. Hoppers below bring the stone to 5 barrels. There is no redstone.

Size: 8 long, 4 wide, 4 high, 66 blocks. It stands on flat ground, nothing to dig.

## Building order

Layer numbers are those of the Litematica file, layer 1 stands on the ground. The cell is at the west end, the barrels are on the north side.

1. Layer 1: place the 5 barrels, then the 5 hoppers against their south side. Sneak while you place the hoppers. Then the cobblestone.
2. Layer 2: place the cobblestone. The outer row on the south side starts at the east end, each block against the one before.
3. Put the sign on the north wall of the cell, at head height. It keeps the water out of the cell, so do this before the water.
4. Leave out the 2 blocks at the far west end, one in layer 1 and one in layer 2. They are the entrance.
5. Pour water into the first, third and fifth block of the water row (the row south of the 5 spots). The two blocks between fill up by themselves.
6. Layer 3: place the cobblestone. Start at the east end for the row above the water. It leaves a trough of 5 blocks above the 5 spots.
7. Stand on the north wall of the trough. Pour 5 lava buckets into it, one per block, each against the inner side of the south wall. Stone forms below. Don't fall in.
8. Layer 4: cover the lava with the last 5 blocks.

The 5 spots are empty in the file, because stone forms there by itself.

## How to use it

1. Go into the cell and close the entrance behind you with 2 cobblestones. No door: zombies on Hard can break one. To leave, mine them.
2. Look straight east and level (F3 shows about -90 / 0) and walk forward until you stop.
3. Hold the left mouse button.

Up to 5 degrees off or half a step back makes little difference. At 10 degrees to the side the fourth spot is out of reach, and you get about a quarter less.

A netherite pickaxe with Unbreaking III lasts about 7,400 to 8,000 blocks, so 40 to 50 minutes. Mining stone gives no XP. With Mending, a few minutes at the enderman farm repair it. Look at the durability now and then, the game doesn't stop you before the pickaxe breaks.

The first barrels are full after about 45 minutes, so empty them when you repair the pickaxe. When they are full, stone lies around in the spots and in your inventory. After you empty them, it goes on.

## Rate

Items per hour in the barrels, 10 minutes of play each:

| Pickaxe | Per hour |
|---|---|
| Netherite or diamond, Efficiency V | 8,900 |
| Same, with Haste II from a beacon | 12,200 |
| Diamond without enchantments | 4,900 |

Stone with Silk Touch and cobblestone without it come at the same rate. 12,200 is the limit of the 5 spots: each makes one stone in 1.5 seconds. Without a beacon the pickaxe is the limit.

For smooth stone or more stone from cobblestone, use the super smelter. It takes more per hour than this farm makes.

## Tested

Local copy of 26.3 with Fabric and Carpet, a fake player as miner.

- Rates as above. In the rate tests nothing stayed on the ground, and with Silk Touch no cobblestone was mixed in.
- Built in the order above with normal block updates. The fake player poured the 3 water and 5 lava buckets. The result was the same as in the file, and it ran.
- Barrels and hoppers full for 5 minutes, then emptied, then a server restart: it went on.
- 40 minutes at night on Hard with zombies, skeletons, spiders and creepers around it: no damage, no fire, door and walls whole. That was the first version, with a door.
- Changed on 29.12.2026: 4 zombies that can break doors, made angry at the player again and again on Hard, broke the door within 15 seconds and killed the player. So the entrance is now 2 blocks. With them there was no damage from husks and baby husks with spears and from skeletons, put on every free place around the cell. The fake player walked in and closed it from inside, and the farm ran 5 minutes.
- 8 positions and angles of the player: no wall was mined.

Not tested: servers with speed mods, a real player with a normal client (the rate can differ a little), a complete build by a real player, and repairing the pickaxe with Mending.

## Materials

| Item | Count | Note |
|---|---|---|
| Cobblestone | 45 | Any solid block that doesn't burn works. No planks, lava can set them on fire |
| Hopper | 5 | 25 iron, 5 chests |
| Barrel | 5 | |
| Lava bucket | 5 | |
| Water bucket | 3 | The file counts 5, because 2 more sources form by themselves |
| Jungle sign | 1 | |

To use it: a diamond or netherite pickaxe with Efficiency V and Unbreaking III. With Silk Touch you get stone, without it cobblestone. Mending helps, see the how-to. A beacon with Haste II is optional.
