# Piglin bartering farm

Eight piglins stand in a 2 x 2 hole in the ground in the Nether. A dropper in the lid gives them one gold ingot per second. Hoppers under their feet bring everything they throw into chests in a small room below. You fill in gold, turn a lever and come back later.

Size 4 x 11 x 6 blocks (11 high, of which 9 are below ground), 61 blocks to place. No player has to do anything while it runs, but someone must be in the Nether near it (tested 90 blocks away, with simulation distance 8). Building effort: 2 of 5. The luring takes longest.

## Rates (26.3, measured locally)

3,600 ingots in and about 19,700 items out per hour, 5.5 items per ingot. From one run over 28 minutes with 1,686 ingots:

| Item | Per hour | Item | Per hour |
|---|---|---|---|
| blackstone | 3,718 | string | 1,001 |
| gravel | 3,519 | leather | 949 |
| spectral arrow | 2,668 | crying obsidian | 598 |
| iron nugget | 1,667 | fire charge | 321 |
| soul sand | 1,603 | obsidian | 311 |
| nether brick | 1,509 | ender pearl | 234 |
| quartz | 1,260 | dried ghast | 54 |

Also about 325 single items per hour: fire resistance potions, water bottles, Soul Speed books and boots.

The six double chests hold what about 25 stacks of gold give (1,600 ingots, 27 minutes). In the test, 1,686 ingots filled 314 of 324 slots. Empty the chests before you fill in new gold. When they are full, the piglins go on eating gold and the items disappear after 5 minutes.

## Where to build

In the Nether, never in the overworld, where piglins turn into zombified piglins. Choose flat ground in a crimson forest or in the nether wastes, with 10 blocks of rock below. In a crimson forest hoglins will attack you while you lure.

The file's layer 9 counted from the bottom (y 8 in the file) is level with the ground. The rim of the hole is ground level, and only the lid, the timer and the gold chest stand above it.

## Building order

1. Dig a room 4 x 3 and 7 high under the spot: the two columns of the chests, a walkway on both sides and one along the south side (larger z). Dig your ladder down from the south. Above the room, dig out only the 2 x 2 hole, 2 deep, and set its walls.
2. Set the chests and the hoppers between them. Sneak while you place things on chests and hoppers.
3. Set the four hoppers in a ring directly under the hole (y 6 in the file). Each points to the next. Easiest order: a temporary block in the north-west corner, then the south-west hopper against it, the south-east one against that hopper, the north-east one against that. Break the temporary block and place the last hopper against the north-east one.
4. Set the four hoppers below the ring too (y 5).
5. Put 4 redstone torches on the side walls of your room at the height of the ring (y 6), so that each ring hopper has a torch right beside it: two on the west wall, two on the east wall. They lock the hoppers, so these can't swallow the gold you lure with. The torches are not in the file. They need the room's walls 1 block beside the ring, so keep the room exactly 4 wide.
6. Put the four carpets on the ring hoppers. Without them the gold sinks into the hoppers where piglins can't see it.
7. Build the timer, the hopper and the chest above ground, with the lever turned on (on = stopped). Leave the lid and the dropper off.

## Getting the piglins

Wear at least one piece of gold armour the whole time and don't open any chest while the hole is open. In the test the piglins attacked at once when I did, even with gold armour.

1. Lay small piles of about 8 ingots from the piglins to the hole, 5 to 6 blocks apart, and throw 16 ingots into the hole. Piglins walk to gold up to 9 blocks away. They jump in and can't get out.
2. Stand on the far side of the hole and add gold in the hole when it is gone. In the test 8 grown piglins from 20 blocks away were in after 4 minutes and 184 ingots. If there are none near, wait more than 24 blocks away so new ones can spawn.
3. Lure at least 8 grown piglins. A test with 6 gave only about 13,000 items per hour. Two babies in the hole did no harm.
4. Throw 12 golden helmets into the hole and wait half a minute. Piglins that took one stay for good. Without this, all 8 were gone 4 minutes after I went 90 blocks away.
5. Close the hole with the dropper (pointing down) and the three blocks.
6. Go down and take off the 4 torches. The items on the floor run into the chests.

## Using it

Put up to 25 stacks of ingots into the chest on top and turn the lever off. To stop, turn it on again. With the lid closed you can open all chests, piglins don't see you.

Gold blocks don't work, piglins only trade for ingots.

## If something is wrong

- Gold ingots in the storage chests: too few piglins. Open the lid and lure more.
- To put more in, place the 4 torches again before you open the lid.
- For more storage, add another layer of two hoppers and two double chests at the bottom.

## Tested and not tested

Changed on 31.12.2026: the 4 torches replace 20 netherrack in the hoppers and 4 hoppers that had to be set from below afterwards. Tested in 4 complete runs: no gold got into the hoppers while luring, 7 to 10 piglins were in after 5 minutes (the old way 7 to 10 in the same time), and after the torches were off three of them ran at the old rate (21,000 to 23,000 items per hour over 8 minutes, old 21,600). The fourth, with 6 grown piglins and a baby at the start, gave only 13,000, so lure 8 or more. In one more run the thrown gold vanished and no piglin came in 5 minutes. Two dust of the timer were missing there too, so I think the test setup had not loaded. It didn't happen again. The blocks of the farm are unchanged.

Tested on a local 26.3 server with Carpet, in the Nether, on Easy, with a fake player and skipped time: one run of 28 minutes and several of 12 minutes, 6 to 8 piglins, no gold lost, no more than 2 items on the floor at a time. Also a restart followed by 8 minutes with the player 90 blocks away, a full storage that was emptied again, opening all seven chests, two extra babies, and luring from 10 and 20 blocks. The farm took 1 to 3 ms per tick.

On a real server with speed mods, 30.12.2026: 338 items per minute, 335 in the same local test.

On a real server with speed mods, 31.12.2026, this version: 19,700 items per hour with 8 piglins.

Not tested: building it by hand, throwing the gold and helmets by hand (commands placed them at the same spots), natural Nether terrain (I used a flat area). A luring test with only naturally spawned piglins and no trail caught none in 5 minutes, so lay the trail.

## Materials

In the Litematica file:

| Item | Number |
|---|---|
| cobblestone | 24 |
| chest | 13 |
| hopper | 13 |
| red carpet | 4 |
| redstone | 3 |
| dropper | 1 |
| lever | 1 |
| redstone torch | 1 |
| repeater | 1 |

The carpets can have any colour. Any full block works instead of cobblestone, and where the rock around the hole is solid you can leave it.

Not in the file:

| Item | Number | For |
|---|---|---|
| gold ingot | about 3 stacks | luring the piglins, they give items for it |
| golden helmet | 12 | keeps the piglins from disappearing |
| gold armour piece | 1 | for you, or the piglins attack |
| redstone torch | 4 | lock the hoppers while luring, you get them back |
| ladder | about 10 | way down to the chests |
| gold ingot | 25 stacks per run | the farm uses them up in 27 minutes |
