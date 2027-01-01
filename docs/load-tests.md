# Load tests

## Mob capacity test (`/mobtest`)

`mobtest` finds how many mobs fit into a small space before the server slows down. It needs operator
rights and works in game and in the Crafty console:

| Command | What it does |
|---|---|
| `mobtest` | zombified piglins until TPS drops below 15 |
| `mobtest 18 minecraft:cow` | other target (2 to 19 TPS), other mob |
| `mobtest 19 8000` | stops at 8,000 mobs (10 to 100,000; 20,000 if left out) |
| `mobtest 19 8000 minecraft:cow` | target, maximum and mob |
| `mobtest stop` | stops and cleans up |

It builds an 11×11 glass cage in the air above you (y=150 or higher), teleports you in, and adds mobs in
steps until one misses the target. Far below the target the steps are short and at most triple the count; closer
to it they get smaller and are measured for 5 seconds. Then it starts over with
new mobs that are already bunched up in the corners, and looks for the count that holds the target for
90 seconds even then. At the end it prints both numbers, removes the mobs and the cage, and puts you back.
A run usually takes 2 to 5 minutes. From the console with several players online, use `execute as <player> run mobtest`.

The second number is the one to plan with. In tests on 4 cores, 1,780 zombified piglins ran at about 33 ms per tick
for three minutes, then bunched up in the corners by themselves and stayed at 130 ms, at the same count.

It also stops and cleans up when you leave the server, when you leave the cage and its chunks unload, or
when the server shuts down. A step whose ticks take more than 3 times the target time is cut short. If the
server crashes during a test, the mobs are not loaded again, and the next start removes the glass cage.
It spawns at most 20,000 mobs unless you give another maximum.

## Other load tests (`/loadtest`)

`loadtest` runs the same search with other things than mobs in a cage, also for operators only and also from the
Crafty console:

| Command | What it adds | Default / highest maximum | What it can't show |
|---|---|---|---|
| `loadtest villagers` | villagers walking freely, each with a bed and a fletching table | 2,000 / 5,000 | trading, breeding and farming; day and night cost differently |
| `loadtest items` | golden swords lying on the floor, which can't stack | 20,000 / 50,000 | items that move or lie in water |
| `loadtest drops` | gold nuggets per second that merge and disappear after 5 seconds | 10,000 / 20,000 | the hoppers or water that collect them in a real farm |
| `loadtest hoppers` | rings of 16 hoppers that pass items on forever | 100,000 / 190,000 | sleeping or blocked hoppers, sorters, chests |
| `loadtest redstone` | clocks of two repeaters and four dust | 5,000 / 15,000 | pistons, observers, lamps, large circuits |
| `loadtest orbs` | XP orbs of different values in an 11x11 room, so none of them merge | 5,000 / 20,000 | orbs that merge or fly to a player |
| `loadtest goldfarm` | zombified piglins killed per second by one simulated player with Looting III, above 11x11 hoppers and barrels | 1,000 / 2,000 | portals, piglins walking or waiting, other floor sizes, pile-ups that take longer than 2 minutes |
| `loadtest players` | simulated players walking around together | 200 / 500 | the real network, encryption, logging in, players spread out or exploring |
| `loadtest stop` | stops and cleans up | | |
| `loadtest results` | shows the last 10 results | | |

Target and maximum can follow the name: `loadtest hoppers 19 60000` looks for the count that holds 19 TPS and stops
at 60,000 hoppers. Without them the target is 15 TPS.

A test builds in 48x48 blocks of free air (3x3 chunks) at y=150 or higher, above you or, from the console, above the
world spawn. For another place, use `execute positioned <x> <y> <z> run loadtest ...`. If blocks or players are in
the way it looks further up, and refuses if there is no room. It loads its chunks itself, and
everything it made is removed at the end, also after `loadtest stop`, a shutdown or a crash. Only one test runs at a time.

Simulated players exist only inside the server. Packets for them are encoded and compressed as usual and then
thrown away. They don't show up in the chat and leave no files. They can make the server generate chunks around
the test, so don't run this one in a place where you want the terrain to stay new.

`/clicker <player> <ticks>` and `/clicker <player> stop` (operators only) are a tool for testing farms: a fake player of
the Carpet mod left-clicks at the moment a real client's click would count. It refuses real players and does nothing
without Carpet, which isn't part of this pack.

Results of both commands are added to `config/perfdash-loadtests.csv` with count, tick time, TPS, pack version,
cores and whether a player was nearby. Compare only runs of the same test with the same target, both with a player nearby or
both without.
