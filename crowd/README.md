# Mob Crowd

Mob Crowd (mod id `mobcrowd`) makes tightly packed mobs cost less server time. It is a server-side Fabric mod for Minecraft 26.3, made for mob farms, cages and animal pens where hundreds of mobs stand in the same few blocks.

## What it does

Every tick, every mob looks for the mobs that touch it and pushes them away. Vanilla finds them by testing every entity in the same 16x16x16 chunk section. With 1,000 mobs in one section, that is a million tests per tick, and most of them are for mobs that aren't even close.

Mob Crowd keeps the entities of a full section sorted into half-block columns and only tests the columns around the mob. It also keeps the positions of a crowd together in memory, and it doesn't ask the same question about the same mob several times per push.

It also skips loose items when the server counts mobs for the mob caps. Together with Async and VMP, it spreads the work of telling players what has moved over Async's threads.

Piglins, hoglins, villagers and other mobs that plan ahead look at every mob within 16 blocks once per second, which adds up in a crowd. Mob Crowd sorts those mobs faster and looks up the blocks around the eyes once instead of for every line of sight.

Boats look for their neighbours in the same way as mobs. You will only notice the mod where mobs are packed. A section where fewer than 32 entities have gathered is searched the vanilla way, and the mod isn't made for hoppers, redstone, chunk loading or mobs that are spread out.

## What stays the same

Mobs push the same neighbours, in the same order, with the same strength. No push is skipped or capped, mobs aren't stacked, and their AI isn't slowed down. Entity cramming works as before.

## How that was tested

A script fills a cage with mobs and runs it with and without Mob Crowd, using the same random seeds. After every 60 ticks it compares the position, motion, rotation and health of every mob. All of them have to be identical to the last bit. This covers 40 kinds of mobs in eight setups: a packed cage, a crowd in the corners, a mix of 16 kinds, a cage with ladders, water and teams, mobs riding each other, mobs among boats and minecarts, piglins among gold and enemies, and 19 kinds with other plans, such as villagers, hoglins and wardens.

In a ninth setup, the test asks vanilla at every neighbour search and every line of sight, and compares the answers. Another test searches on some threads while others move mobs, and checks that no neighbour is missed, found twice or out of order.

These tests have to pass before every release. You can read them and run them yourself: [test_crowd.py](../scripts/test_crowd.py) and, for the list of other mods below, [test_compat.py](../scripts/test_compat.py).

## Known limits

- Very dense crowds still cost a lot. When each mob touches hundreds of others, vanilla requires all of those pushes, and Mob Crowd does them too.
- The comparison was done with mobs only, without players in the cage.
- Mods that add their own mobs haven't been tested. A mob with its own push code is handed back to the vanilla code.
- With Async, mobs are ticked on several threads, so two runs are never the same, with or without Mob Crowd. The exact comparison was therefore done without Async.

## Install

1. You need a Minecraft 26.3 server with Fabric Loader 0.18.0 or newer, Java 25 and [Fabric API](https://github.com/FabricMC/fabric-api/releases).
2. Download `mobcrowd-<version>+mc26.3.jar` from the [releases](https://github.com/Lukas0923xcv/minecraft/releases). It is in the releases named `mobcrowd-<version>`. The releases named `v<version>` are a complete server pack that already contains the mod.
3. Put the jar and Fabric API into the `mods` folder of the server and restart it. The log then says `mobcrowd ready (enabled=true, verify=false)`.

Players don't need to install anything. There is no config file. The mod doesn't store anything in the world, so you can remove it at any time by deleting the jar.

## Other mods

Tested on Minecraft 26.3 with mobcrowd 1.6.2 on 24.12.2026. In each case, 700 mobs moved exactly as without the mod: Lithium, C2ME, VMP, ScalableLux with FerriteCore, ServerCore, Krypton, Carpet, NumFlux and Worldthreader, each on its own. Lithium, C2ME, VMP, ScalableLux, FerriteCore, Krypton, ServerCore and Alternate Current were also tested all together.

- Lithium: keeps its own list of what a mob is doing, unless `mixin.ai.task.launch` is off. Mob Crowd then leaves that part alone.
- Async: runs together with Mob Crowd, but can't be compared exactly (see Known limits). Mob Crowd makes players tick before the mobs, as in vanilla when the player is older. Async ticks both at the same time. `-Dmobcrowd.playersfirst=false` leaves it that way.
- VMP: with Async installed too, Mob Crowd takes part of VMP's entity tracking over. `-Dmobcrowd.spread=false` leaves it to VMP.
- Moonrise: doesn't work, because it replaces the part of the game that Mob Crowd searches. Fabric Loader stops the server at startup and names the conflict.
- Accelerated Recoiling: does the same job. With both installed, it takes over and Mob Crowd does nothing, so pick one.

Version 1.5.1 had two bugs with other mods, both fixed in 1.6.2. With Lithium, hoppers waiting for items could stop picking them up for good. With Async, a mob that died near a sculk catalyst could miss the rest of a tick and log an error.

## Turn it off

Add `-Dmobcrowd.enabled=false` to the start command, before `-jar`, and restart. Mobs then use the vanilla code again. This is the quickest way to check whether Mob Crowd causes a problem, and to compare the tick time with `/tick query`.

`-Dmobcrowd.verify=true` runs the vanilla search next to every Mob Crowd search and logs any difference. It is slow, so only use it for testing.

## Report a problem

Please open an [issue](https://github.com/Lukas0923xcv/minecraft/issues) with your mod list and, if there is one, the crash report.

## How it was made

The code and the tests were written by Claude, an AI model, for the owner of a private Minecraft server, who set the goal and runs the mod on that server.

## Licence

[MIT](LICENSE). It covers this folder only, not the rest of the repository.
