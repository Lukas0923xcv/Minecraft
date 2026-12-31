# Wither skeleton farm

The floor in the fortress is made of nether bricks, with a Nether portal in the middle and a piglin in a boat on top as bait. The skeletons run into the portal and wait in a small closed room in the overworld. You wait above the Nether roof directly beside a portal that leads to the room, so a visit is: step into the portal, climb down a ladder, hit for 10 seconds, climb up, step into the portal.

One player, no redstone, no wolf. Building effort: 4 of 5. The builds are easy, the place in the fortress and the way onto the Nether roof take the time.

| File | What it is | Size | Blocks |
|---|---|---|---|
| [`wither-skeleton-farm_35-to-45-skulls-per-hour_hard_part-1-nether-floor`](../wither-skeleton-farm_35-to-45-skulls-per-hour_hard_part-1-nether-floor.litematic) | floor and portal frame, for the fortress | 21 x 5 x 21 | 449 |
| [`wither-skeleton-farm_35-to-45-skulls-per-hour_hard_part-2-overworld-room`](../wither-skeleton-farm_35-to-45-skulls-per-hour_hard_part-2-overworld-room.litematic) | skeletons' room, your portal and ladder, chests | 5 x 11 x 10 | 132 |
| [`wither-skeleton-farm_35-to-45-skulls-per-hour_hard_part-3-nether-waiting-spot`](../wither-skeleton-farm_35-to-45-skulls-per-hour_hard_part-3-nether-waiting-spot.litematic) | cabin with portal, above the Nether roof | 4 x 5 x 5 | 42 |

## Rate (26.3, measured locally)

Three runs of the final farm, each with three visits after 25 minutes of waiting. The time of the visits (about 30 seconds each) is included.

| Place | Time | Killed | Kills per hour | Skulls | Skulls per hour |
|---|---|---|---|---|---|
| Soul sand valley, Normal | 76.5 min | 820 | 643 | 52 | 41 |
| Soul sand valley, Hard | 76.5 min | 797 | 625 | 35 | 27 |
| Warped forest, Normal | 76.5 min | 1,087 | 853 | 78 | 61 |

Together 2,704 kills and 165 skulls (6.1%). The game's own chance with Looting III is 5.5%, so the skulls scatter a lot from run to run. By that chance the kills are worth about 35 skulls per hour in the valley and 47 in the warped forest. Plan with 35 to 45.

For comparison, an older version in the same soul sand valley, with the way really walked: 812 kills and 54 skulls from 100 minutes of waiting, so 487 kills per hour before the time for the visits is counted. This farm kills about 30% more there. The bigger gain is the short visit.

You also get about 2.4 bones and 1.8 coal per kill, some stone swords, and about 2,000 XP points per visit.

## What is better than in the older version

| | Older version | This farm |
|---|---|---|
| Way from the waiting spot to the skeletons | roof portal, 30 blocks of scaffolding, close the cell: 9 to 11 s plus the portal | about 5 s, portal included |
| Skeletons lost on the way | 37 to 66 of about 240 | 2 to 6 of about 370 |
| Skeletons crushed during the fight | yes, not noticed then: the sword cuts the vines in front of the slit | none seen |
| XP | stays in the room | comes to you through a gap at the floor |
| Nether portals | 4 | 4 |

## Where to build

1. The floor needs a fortress in a soul sand valley or warped forest. Press F3 at the planned centre and 50 blocks away in all four directions. All five spots should show one of these two biomes.
2. The floor layer lies one block below the highest block of the fortress or lower, and between the outermost parts of the fortress on all sides. One block higher gave no skeletons at all in a test. It can hang beside the bridges in open air. You need 4 blocks of space above it, 9 around the portal, and 14 above the portal while you lift the piglin.
3. Note X and Z of the floor's portal and the Y of the floor layer. This Y is called F below.

## Heights of the portals

The heights decide which portal leads where. Keep to them exactly. Example for F = 79.

| Portal | Where | Lowest portal block (the purple part) | Example | Leads to |
|---|---|---|---|---|
| Farm | middle of the floor in the Nether | F + 1 | 80 | skeletons' portal |
| Skeletons' portal | overworld, X times 8 and Z times 8 | F + 61 | 140 | farm |
| Your portal | same file, 7 blocks beside it and 4 higher | F + 65 | 144 | waiting spot |
| Waiting spot | Nether, directly above the farm's portal | F + 125 | 204 | your portal |

In the overworld a few blocks off sideways do no harm. The waiting spot should be exactly above the farm's portal, 2 blocks off at most. These two limits are calculated, not tested.

As Litematica origins (lowest layer of each file): floor at F, room at F + 58, waiting spot at F + 124.

## Building order

1. Room in the overworld. It floats at about Y 140, so go up with scaffolding beside the four blocks of the chest path. Lowest are the path and the chests, then the hoppers on the chests (sneak and click on the chest's top), then the walls.
2. Ladders and vines before the roof and the front wall. The two front rows on the slit's side get ladders, 3 high. All other places get weeping vines, 3 long, hanging from the roof. So place the roof first and close the front wall last. Don't replace the ladders with vines: the sword breaks vines in front of the slit, and then the skeletons crush each other. Don't use plain vines, blazes set them on fire.
3. The front wall has two slabs on the slit's side: the lower one in the top half of its block (gap for XP at the floor), the upper one in the bottom half (slit for the sword).
4. Light both portals in the room. If you go through one of them by accident now, the game makes a new portal in the Nether. Break that one, or it will disturb the farm.
5. In the Nether: the floor. Mobs don't spawn within 24 blocks of you, so it stays empty while you work. The lower edge of the portal frame lies in the floor.
6. Way onto the Nether roof: find a spot where only the top layer (Y 127) is bedrock. Dig up to it, put ladders up to Y 126, climb to the top, look straight up and throw ender pearls until you stand on the roof. In a test it took 4 pearls and cost 3 to 5 hearts.
7. Waiting spot: scaffolding up from the roof directly above the floor's portal, then the cabin. Leave one wall block open until you are inside. Light the portal. From now on it is your way in and out, and you don't need the scaffolding on the roof any more.
8. Piglin: lead it with gold into a boat on the floor, 4 blocks beside the portal. Build scaffolding next to it up to 12 blocks above the floor, and 4 blocks as a bridge from there over the middle of the portal. Put the lead on the boat (aim at the edge of the boat, not at the piglin), climb up and walk over the portal. The boat hangs below you and settles on the top of the frame. Take off the lead, the bridge and the scaffolding. Wear a golden helmet.
9. Light the farm's portal last.

## Using it

1. Wait in the cabin for 25 minutes, outside the purple blocks.
2. Drink fire resistance, take the sword and walk into the portal. You come out above the ladder. Climb down. If you miss the ladder, the fall is 4 blocks.
3. Stand on the ladder's side against the front wall and look straight ahead through the upper slit. Hit about every 0.65 seconds, fully charged, for 10 seconds. Most kills fall in the first 3 to 5 seconds.
4. Step to the side for 3 seconds, step back, hit for 2 seconds, twice. Blazes, archers and magma cubes that are left come closer when they don't see you. If a small magma cube is on your side of the wall, kill it first.
5. Climb up into the portal, back to the cabin. 40 to 110 skeletons were left in the tests. They wait for the next visit.

The hoppers keep working while you wait in the Nether, because arriving skeletons keep the room loaded. Empty the chests after every second visit. After three visits without emptying they were full in the warped forest, with 666 bones and 19 skulls still on the floor, and items on the floor vanish after 5 minutes. Some skulls fly to you through the gap. To get to the chests go through the opening beside the ladder onto the path. It has no railing, so sneak on it. Go down the two steps and along the path to its end: from there you can open all three double chests. On the way back jump up the two steps. This takes less than 10 seconds.

While you wait in the Nether, nobody else should be in the overworld. By the game's rules, mobs more than 128 blocks from the nearest player vanish as soon as there is a player in their dimension. This weak point remains.

## If something is wrong

- No wither skeletons on the floor: the floor is outside the fortress's box or too high, or it isn't made of nether bricks.
- They stand on the floor and don't run: the piglin is gone.
- They come out at your portal, or you come out on the farm's floor: a portal is at the wrong height, or there is an extra portal nearby. Check the table of heights.

## Tested and not tested

Tested on a local 26.3 server with Carpet, with a fake player and skipped time, in a generated fortress world with natural mobs:
- The nine visits in the table. The player walked the whole way with key presses: portal, ladder, fight, ladder, portal. Diamond armour with Protection IV and fire resistance. The most damage in one run was 1 heart.
- The order of the portals with a floor at Y 68 and at Y 82.
- Room variants: floor 0, 1 or 2 blocks lower than the portal, 3 or 4 rows, vines only, ladders only, both. 480 skeletons sent through the farm's portal, 4 every 3 seconds: all arrived alive in the final room (538 with the natural ones), 353 were dead 2 seconds after the first hit.
- Vines only: 2 to 6 of the vine blocks were gone after a fight, and up to 240 of 513 skeletons were crushed. With crushing switched off for a test nobody was missing, so that is the cause.
- Room and cabin set block by block with normal updates.
- A server restart while skeletons wait, twice: 365 before and 362 after, 205 before and 205 after. The piglin was still there, the player was back in the cabin, and the next visit went as usual. Nothing was kept loaded by command.
- The chest path with real key presses, four times, in three runs in the soul sand valley: all three double chests could be opened, and no fall and no damage on the path. Twice the player also got back into the portal. The other two times the script steered it against the edge of the ladder, where it stopped. If you get stuck there, step a little away from the wall. After two rounds of 25 minutes 92 of the 162 slots were in use, with 1,467 bones and 883 coal.
- The last of these runs, four visits after 10 minutes each with a restart and two walks to the chests: 473 kills and 31 skulls in 43 minutes, 659 kills per hour. So shorter waiting gives about the same.
- 31.12.2026, looking for savings: smaller floors, 100 minutes each, only the skeletons that went through the farm's portal were counted. Soul sand valley and warped forest:

| Floor | Nether bricks | Valley | Forest |
|---|---|---|---|
| 21 x 21 (as in the file) | 439 | 1,060 per hour | 1,381 |
| 21 x 21, corners cut off, 15 blocks each | 379 | 1,016 (96%) | 1,198 (87%) |
| round | 347 | 925 (87%) | 1,037 (75%) |
| 19 x 19 | 359 | 955 (90%) | 1,105 (80%) |

So every brick brings skeletons and the file stays as it is. If you are short of bricks in a soul sand valley, leave out the corners.

On a real server with speed mods, 31.12.2026, this version: after 6.8 minutes of waiting 77 skeletons had arrived (about 680 per hour), and 64 kills gave 3 skulls.

Not tested: building by hand as a player, lifting the piglin (tested for the older version), a second player, other fortresses and nether wastes.

## Materials

| Item | Floor in the Nether | Room in the overworld | Waiting spot | Total | Stacks |
|---|---|---|---|---|---|
| nether bricks (block) | 439 | | | 439 | 6.9 |
| cobblestone | | 76 | 32 | 108 | 1.7 |
| obsidian | 10 | 20 | 10 | 40 | 0.6 |
| ladder | | 10 | | 10 | 0.2 |
| weeping vines | | 12 | | 12 | 0.2 |
| hopper | | 6 | | 6 | 0.1 |
| chest | | 6 | | 6 | 0.1 |
| cobblestone slab | | 2 | | 2 | |

The floor must be nether bricks (the full block), or no wither skeletons spawn. 439 blocks need 1,756 netherrack, smelted. Bricks taken from the fortress work too. Weeping vines grow in the crimson forest, cut them with shears. Plain vines burn, don't use them.

Not in the files:

| Item | Number | For |
|---|---|---|
| flint and steel | 1 | lights the four portals |
| scaffolding | about 180 | from the Nether roof up to the waiting spot (about 75), from the ground up to the room (depends on the ground, about 75 from Y 65), lifting the piglin (12, you get them back) |
| any block | 4 | bridge over the farm's portal for the piglin (you get those back) |
| piglin | 1 | bait, an adult with a sword (not a crossbow) |
| boat and lead | 1 each | lift the piglin onto the portal |
| gold ingots | 5 | lead the piglin into the boat |
| netherite or diamond sword with Looting III, Sweeping Edge III, Sharpness V | 1 | the kill |
| diamond armour with Protection | 1 | blazes and archers come along now and then |
| fire resistance potion | one per visit | blazes |
| ender pearls, ladder | 16, about 10 | first way through the Nether roof |
