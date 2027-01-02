# Gunpowder farm with portals

24 low dark floors just above an ocean. Only creepers fit in them. Every 7.5 seconds water pushes them through a slit in the middle. They fall into a channel with three portals and land in the Nether, where they die above hoppers. In the Nether they no longer count towards the monster limit of the overworld, so new ones spawn at once.

One player waits on a platform above the farm and does nothing. A second player can stand in the Nether and hit with a Looting sword, which doubles the yield. No cats, no golems, and no land to clear or light up.

Overworld part 68 x 119 x 22 blocks, Nether part 11 x 27 x 13 blocks, about 31,760 blocks together. Building effort: 5 of 5. The floors are all equal, but there are 24 of them and 288 dispensers.

## Rate (26.3, measured locally, in the storage)

| How you use it | Gunpowder per hour |
|---|---|
| one player who does nothing | 10,145 and 10,632 (two oceans, 24 minutes each) |
| one waits, a second one hits in the Nether, Looting III | 21,000 to 21,900 (three runs, 8 minutes each) |

The [gunpowder farm](gunpowder-farm.md) without portals (24,705 blocks) gives about 2,850 without hitting and about 16,000 when its one player hits all the time.

## Where to build

- Overworld: above an ocean, 150 blocks away from land. The lowest layer of the file is at Y 64, one block above the sea. The roof is then at Y 148 and the waiting player's feet at Y 180. Keep this height, I tested no other, and the waiting place has to stay far enough above the caves.
- Nether: divide the coordinates of the middle overworld portal by 8. Put the Nether portal there, a few blocks off is fine (in the test it was 3 blocks off). The height is free. I tested it on top of the Nether roof and in a closed room with the portal at Y 73.
- No other Nether portal may stand within 30 blocks of this one. Use your own pair of portals for travelling, at least 300 blocks away from the farm in the overworld.

In the Nether, a closed room in the rock is the easiest: 19 x 30 x 17 blocks inside is plenty, with walls against lava and light on the floor against piglins.

## Building order

Build and light the Nether part first. If a creeper or you go through an overworld portal before it stands, the game makes its own portal somewhere else.

Layers are counted from the bottom of each file, starting at 0.

### Nether part, [`gunpowder-portal-farm_10000-gunpowder-per-hour_very-hard_part-2-nether`](../gunpowder-portal-farm_10000-gunpowder-per-hour_very-hard_part-2-nether.litematic)

1. Storage, layers 0 to 6. These are the three shulker box fillers of the [creeper farm](creeper-farm.md):
   - Hoppers: sneak while placing and check their direction.
   - All six repeaters are set to 4. Comparators stay in normal mode.
   - The three cakes must have exactly one slice missing. They set when a box is swapped. Eat one slice of each, no more.
   - Put one empty shulker box into the gap under each piston (layer 3) before the first gunpowder arrives, and the supply into the chests at layer 5.
2. Killing room and shaft, layers 7 to 21. The shaft is 1 x 3 and has walls on all sides.
3. Portal, layers 22 to 26, 3 wide and 3 high inside. Light it from the open side before you close the last wall. Don't walk through it, it leads into the water channel.

### Overworld part

4. A scaffolding column from the sea floor up to Y 63, where the file's own column goes on outside the west end wall. It is your way to every floor and the roof.
5. Channel, [`gunpowder-portal-farm-bottom`](../parts/gunpowder-portal-farm-bottom.litematic), layers 0 to 11: cobblestone floor 2 wide, three portals in one row (17, 18 and 17 wide, 3 high inside), a wall behind them, the dark tube above. Put 54 water sources in one row at the wall opposite the portals. The second row, in front of the portals, gets no source of its own.
6. Light the three portals last, when the tube is closed and step 1 to 3 are done.
7. First floor at layer 12, [`gunpowder-portal-farm-one-floor`](../parts/gunpowder-portal-farm-one-floor.litematic). You need 24 directly on top of each other, 3 layers each:
   - First layer: the floor, 3 deep on both sides, and two rows of fence gates in the middle. Keep the gates closed until the end, so that you can't fall through.
   - Second layer: 12 dispensers that face inwards, and 36 closed trapdoors lying on the floor.
   - Third layer: the ceiling of 324 closed trapdoors in the upper half of the block, open above the gates. Place the next floor first, then click on its underside.
   - Behind each dispenser an observer whose face looks away from the farm, behind the observers a column of cobblestone walls between two cobblestone columns.
   - Beside the floor itself there is no wall block. The gap lets no light in.
8. The 12 columns of cobblestone walls go through from the lowest floor to the roof without a gap. Nothing else may touch them at the sides.
9. On every floor leave the end wall beside the scaffolding open, 2 wide and 2 high. That is your door for step 12.
10. Roof, [`gunpowder-portal-farm-roof`](../parts/gunpowder-portal-farm-roof.litematic): bottom slabs, full blocks only under the redstone, glass under the 12 pieces of dust next to the trapdoors. Leave no gap, except for the scaffolding.
11. Redstone on the roof:
    - The 12 trapdoors: click on the side of the top wall block of each column, on the side towards the farm. They stay closed.
    - All 5 repeaters stay on the first setting.
    - The two single pieces of dust next to the pistons must be crosses.
    - Lay the 6 slabs over the clock as in the file.
    - On top of the roof stands the scaffolding with the waiting place.
12. Go through all floors: one water bucket into each dispenser, open all fence gates (stand beside them), take the torches out, close the door from outside.
13. Put 16 eggs (or snowballs or signs) into the clock's hopper beside the redstone block. Water must then be on for about 2 seconds and come again every 7.5 seconds.

If a single dispenser is the wrong way round (dry while the others are wet), wait until the others are dry, take its water up with a bucket and put the full bucket into the dispenser in place of the empty one.

A fall is death here. Wear Feather Falling boots and keep torches on each floor while you build.

## Using it

Alone: climb to the waiting place, feet at Y 180, and stay there. The creepers in the Nether crush each other. You don't need to be in the Nether, creepers that go through keep it loaded.

With two: the second player stands in the killing room in front of the opening, feet on layer 7, 7.7 blocks from the file's west edge and 6.5 from its north edge, looking east and 22 degrees down. Hit every 13 ticks, the full charge of the sword. Don't stand there without hitting, the creepers would blow up. If only you are online, being in the Nether stops the farm.

Full shulker boxes (about 1,400 gunpowder each) arrive in the chests at layer 1. A full supply of 162 empty boxes lasts about 22 hours without hitting and about 10 hours with it. The scaffolding in the floor of the killing room leads down to the chests. If a filler stops, open its box on layer 3 and take out everything that isn't gunpowder.

## Tested and not tested

Tested on a local 26.3 server with Carpet, on Hard, with fake players and skipped time, 02.01.2027:
- One idle player, two oceans, 24 minutes each, day and night: 10,145 and 10,632 per hour. Boxes were swapped in both runs. In one of them two slots of rotten flesh lay in the storage.
- Second player hitting (Looting III, Sweeping Edge III, Sharpness V), 8 minutes each: 21,930 by day in one ocean, 21,052 and 21,082 at night in both. Both players had full health at every check (every 2 minutes).
- After a server restart with both players: 20,100 per hour in 4 minutes.
- Nether part in a closed room below the roof, 4 minutes each: 9,435 idle and 21,540 with the second player.
- No block was broken in the 24 and 8 minute runs.
- The redstone with 3 floors, every block set singly: all dispensers in step.

Not tested: building by a real player, lighting the portals by hand, a full storage, the climb, phantoms, other difficulties than Hard, longer runs, and servers with speed mods. The scaffolding in the Nether part was added after the tests.

What gave less:
- A hopper floor with a deadly fall: about 9,400, and nobody can hit there.
- A pit 2 wide: 18,900 with the second player, 3 wide gave 20,900 in the same test.
- Water sources in front of the posts between the portals: 2,265.
- More floors: 30 would spawn about 15% more by simulation. I left it at 24 because of the work.

## Materials

In the two files [`gunpowder-portal-farm_10000-gunpowder-per-hour_very-hard_part-1-overworld`](../gunpowder-portal-farm_10000-gunpowder-per-hour_very-hard_part-1-overworld.litematic) and [`gunpowder-portal-farm_10000-gunpowder-per-hour_very-hard_part-2-nether`](../gunpowder-portal-farm_10000-gunpowder-per-hour_very-hard_part-2-nether.litematic):

| Item | Overworld | Nether | Stacks together |
|---|---|---|---|
| cobblestone | 16,601 | 262 | 263.5 |
| jungle trapdoor | 8,652 | | 135.2 |
| jungle fence gate | 2,592 | | 40.5 |
| cobblestone slab | 1,338 | 135 | 23.0 |
| cobblestone wall | 888 | | 13.9 |
| dispenser | 288 | 3 | 4.5 |
| observer | 288 | | 4.5 |
| obsidian | 120 | 16 | 2.1 |
| redstone dust | 111 | 12 | 1.9 |
| scaffolding | 116 | 6 | 1.9 |
| glass | 24 | 3 | |
| hopper | 2 | 33 | |
| chest | | 12 | |
| repeater | 5 | 6 | |
| comparator | 2 | 6 | |
| sticky piston | 2 | | |
| redstone block | 1 | | |
| cake, piston, shulker box, jungle planks, white carpet | | 3 each | |

One floor alone, you need 24: 632 cobblestone, 360 trapdoors (324 as ceiling, 36 on the floor), 108 fence gates, 36 cobblestone walls, 12 dispensers, 12 observers.

Not in the files or only as water:

| Item | Number | For |
|---|---|---|
| water bucket | 288 | one in each dispenser of the floors |
| water for the channel | 54 sources | 2 buckets and a small endless source are enough |
| eggs, snowballs or signs | 16 | clock, all of one kind |
| flint and steel | 1 | portals |
| empty shulker box | up to 162 | supply for the storage, about 7 per hour without hitting, 15 with it |
| scaffolding | 1 column from the sea floor up to Y 63 | way up |
| torches | about 150 | light while you build, removed at the end |
| sword | 1 | only for the second player: Looting III, Sweeping Edge III, Sharpness V |
| cobblestone and light | as needed | walls and floor of the room in the Nether |

What the larger items need:
- Trapdoors and fence gates: about 36,300 planks, that is 9,080 logs. Any wood works, bamboo too.
- Water buckets: 864 iron ingots for the 288.
- Dispensers: 291 bows and 291 redstone dust. Observers: 288 quartz and 576 redstone dust.
