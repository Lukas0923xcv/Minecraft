# The mods made for this pack, and what stays on one core

## Crowded mobs (mobcrowd)

Every tick, every mob looks for the mobs that touch it and pushes them. Vanilla does that by testing the
bounding box of every entity in the 16x16x16 chunk section, so 4,000 mobs in one cage cost 16 million tests
per tick. mobcrowd sorts the entities of a section into half-block columns and tests only the columns around
the mob. The rest of the gain comes from memory, because in a dense crowd each mob reads the data of hundreds
of others, every tick:

* Bounding boxes, positions and "can it be pushed?" lie side by side per column instead of in several objects
  per mob. They are copied whenever vanilla changes the original.
* Pushes are added up in plain numbers, in the same order. Vanilla creates a new vector object per push; here
  that happens once, when something reads the motion.
* Comparing the boxes and calculating the pushes run without branches, so the CPU does several neighbours at
  once.
* "Does this chunk tick?" and "is this mob pushable?" are answered once instead of several times per push, and
  a server-wide lock that Async puts around every team lookup is gone.
* Dead mobs stay in the world for a second and nothing pushes them. They are sorted out by a flag, so the crowd of a farm
  that kills all the time no longer falls back to vanilla's slower way. The same goes for slimes and magma cubes in it.
* Each thread remembers the last chunks and entity sections it looked up, and which chunks tick. Vanilla
  does that for chunks on its main thread; C2ME and Async search again every time.
* Searches take no lock. If another thread moves a mob meanwhile, only that mob is looked at again.

Since 1.8.0 it also takes work off the server thread, which is what a server with many cores waits for in the end:

* With Async and VMP, telling the players what has moved is spread over Async's threads. They have nothing to do at
  that moment, and each entity still gets the same steps in the same order. `-Dmobcrowd.spread=false` turns it off.
* For the mob caps, vanilla goes through all entities every tick. Loose items never count, so they are left out.
* Async ticks everything on the server thread that has just been in a portal. Now that only happens in the tick in
  which it can change dimensions.

Since 1.9.0 it makes looking around cheaper. Piglins, villagers and the other mobs that plan with a brain look at every
mob and item nearby once per second. With 1,000 waiting piglins that was 60% of the tick:

* To sort the mobs nearby by distance, each distance is calculated once. Vanilla works out two for every comparison.
* From one mob, most lines of sight lead through the same empty room. The blocks around its eyes are looked up once, and a
  line that ends in there hits nothing. Every other line is followed block by block with vanilla's steps.
* A mob keeps its health, its flags for sneaking and invisible, and whether something it wears hides it in plain
  fields, because hundreds of others ask for them.
* The behaviors of a brain are in one list. Vanilla walks through a tree of maps of sets twice per tick.

It also fixes two problems of parallel ticking:

* Mobs that die at the same moment near the same sculk catalyst no longer break its list of charges.
* Players tick before the mobs. Async ticks both at the same time, so it was up to chance whether a mob had already
  moved when Carpet's player hit it. In vanilla the older one ticks first. That is the player, unless the mobs were
  loaded before it joined. A real player's hit is handled before the tick starts and was never affected.
  `-Dmobcrowd.playersfirst=false` turns it off.

Nothing is capped or skipped: each mob gets the same neighbours in the same order and pushes all of them.
`scripts/test_crowd.py` (in CI) runs the same crowd with and without mobcrowd and compares position, motion,
rotation and health of every mob bit for bit, in the pack without Async and in plain vanilla. One more scenario asks
vanilla at every single answer and compares. The script also searches on some threads while others move mobs, and checks
that no neighbour is missed, found twice or out of order. With `--async`, a player on a server with Async watches a crowd
with loot. What the client was told has to match what is there, and the player has to tick before the mobs every time.

Measured with Async on 4 cores, zombified piglins in an 11x11 cage, average ms per tick after the first 60 ticks:

| Piglins | without | with |
|---|---|---|
| 2,000 | 58 | 16 |
| 3,700 | 401 | 49 |

With 4,600 piglins that start squeezed into the four corners, as in `/mobtest`, version 1.0.0 took about
205 ms per tick on that machine and 1.1.0 takes about 95 ms. Later versions aren't in these numbers yet.

Above roughly 2,500 piglins in that cage, vanilla physics pulls them into clumps where each mob touches
hundreds of others. Those pushes are part of vanilla behavior, so they stay, and the cost still grows faster
than the number of mobs.

`-Dmobcrowd.enabled=false` in the start command switches it off, for comparing. To use the mod without this
pack, see [crowd/README.md](../crowd/README.md); the `crowd/` folder is under the MIT licence.

[PARITY.md](../PARITY.md) compares the whole pack with vanilla: what is identical, what isn't and which mod causes it.

**Async itself is not exactly vanilla.** It ticks mobs in parallel, so their order changes from tick to tick,
and two threads that push the same mob at the same moment can lose one of the pushes. `disabled = true` in
`config/async.toml` stops the parallel ticking, but four of its other changes stay active (tested with
0.2.5+alpha-26.3): the same block event queued twice in a tick runs twice, mobs take no fall damage while their feet
are in a climbable block such as a ladder, breeding does nothing if the animal with the higher entity id starts
it, and a random source keeps its stored Gaussian number after it gets a new seed. For strict vanilla behavior, remove
the Async jar; mobcrowd works the same without it.

`exact/` holds a prototype that is not part of the pack: mobs tick in vanilla's order on the main thread, and
other cores calculate their pushes. `scripts/test_exact.py` compares it with vanilla bit for bit. It switches itself off
when Async is installed.

## Piles of drops (dropindex)

Dropped items and XP orbs regularly look for others to merge with. Vanilla tests every item or orb of the
16x16x16 chunk section each time, also the ones that can never merge. dropindex keeps them grouped: items by type
and count, orbs by value and by the part of their id that vanilla compares. A search only gets the drops that could
merge, in vanilla's order, and vanilla's own conditions still decide.

Mobs that pick things up and hoppers look for items within a block or two, and vanilla goes through the whole section for
that too. Since 1.4.0 dropindex knows in which block each item lies. A piglin that looks for gold gets the items within 32
blocks from near to far and stops at the first one it wants and sees, instead of sorting all of them first.

`scripts/test_drops.py` (in CI) runs piles of items and orbs with and without dropindex and compares everything the
drops would save to disk, in the pack without Async and in plain vanilla. It includes named items, other stack sizes,
water, hoppers and stacks that change while they lie there.

The mod also closes gaps of Async. Mobs tick on other threads while the server thread ticks players, items and minecarts,
and two of them could change the same thing at once. Then items or XP got lost or existed twice, for example when

- a player killed a mob in the moment it picked something up, turned into another mob or went through a portal,
- two stacks or orbs merged while a mob took one of them, or several mobs died next to the same orb,
- an item was the first in a chunk section that another item just left. No hopper or player found it then, and it
  wasn't saved,
- two mobs broke, took or placed the same block, or an explosion hit it at the same time,
- two copper golems, or one and a hopper minecart, used the same chest.

Now one of the two comes first, as in vanilla. An item that merges or falls into a hopper in the moment it grows older,
vanishes or is picked up is covered too, because in this pack dropped items also tick on the threads of Async.
`scripts/test_drops.py --async` (in CI) lets each of these pairs happen at the same time 1,000 times and counts afterwards.
With `-Ddropindex.guards=false` it shows what gets lost otherwise. Without Async none of this is active. The test then lets water carry about 106,000 items around for 3,000 ticks, past hoppers and
piglins that pick them up, and all of them have to be there afterwards.

**Dropped items on several cores.** Async ticks items on the server thread by default, because they merge. In a farm with
5,000 to 7,000 loose items they took about 40 % of that thread's time. With the guards above they can tick on the other
threads, so this pack takes `minecraft:item` out of `synchronizedEntities`. That starts at 1,000 items in a dimension, fewer
tick on the server thread in vanilla's order (`-Ddropindex.parallelItems=<count>` in the start command changes the number). Hoppers, pressure plates, tripwire and other
blocks that change when an item touches them wait until all entities are done and then get their turn on the server thread,
in the same tick. Items also remember for one tick how high the water is at a place and where it flows, instead of looking
at up to nine blocks again for each item.

What differs from vanilla: from 1,000 items on, they tick in a changing order, as mobs do with Async, so which of two stacks takes in the other
or goes into a hopper first can change from run to run. No item is lost, copied or removed early. To go back, run
`async config synchronizedEntities add minecraft:item`. Servers that were installed before mobs and items shared the
threads keep their own setting and switch it on with `async config synchronizedEntities remove minecraft:item`.

`-Ddropindex.enabled=false` in the start command switches the search off. The fix for Async stays on.

## What is not parallel, and why

Some work cannot be safely parallelized with any existing mod. It stays on the
main thread:

* **Redstone, block entities (hoppers, furnaces, pistons...), scheduled block and fluid ticks.**
  Their results depend on a strict update order: redstone timing, hopper
  item order, and piston and observer chains. Running them in parallel would change behavior and break
  contraptions or duplicate/delete items. No maintained Fabric mod does this safely, and
  this pack does not try to.
* **Player actions, commands, chunk tickets, world border, raids, the game loop itself.**
* Inside Async: **TNT, XP orbs** (`synchronizedEntities`), **minecarts** (forced by Async) and fewer than 1,000 dropped
  items tick on the main thread.
* **Random ticks** (crop growth, leaf decay...) and **mob spawning** *can* run in parallel
  through Async, but both are **off by default** (experimental). See [Thread tuning](tuning.md#thread-tuning).

So a world full of mobs or a burst of chunk generation spreads over all cores.
A huge redstone/hopper build still costs main-thread time. Check it with `/spark profiler`.
