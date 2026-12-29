# Enderman farm for XP and pearls

Endermen spawn on a flat platform in the End, 24 blocks away from you. They see an endermite in a boat above your head, walk to it and stop in front of you. You hit them through a gap 1 block high. They can't reach you. No redstone, no drop tower.

Size 46 x 5 x 20 blocks, 524 blocks, 503 of them end stone. One player, who has to click. Building effort: 2 of 5. Most of the work is the bridge.

## Rates (26.3, measured locally)

| Floor of the farm | Sword | Endermen per hour | XP per hour |
|---|---|---|---|
| Y 49, as described here | netherite, Sharpness V, Sweeping Edge III | 6,700 to 7,700 | 33,500 to 38,400 |
| Y 49 | diamond, Sharpness V, Sweeping Edge III | 6,360 | 31,500 |
| Y 49 | diamond, only Sweeping Edge III | 5,230 | 25,600 |
| Y 49 | diamond, no enchantments | 680 | 3,300 |
| Y 1 (optional, see below) | netherite, Sharpness V, Sweeping Edge III | 19,260 | 69,300 |

At Y 49 that is level 0 to 30 in about 2.5 minutes. Sweeping Edge matters most.

Pearls: 3,200 per hour arrive in the barrel without Looting (0.5 per enderman). Looting III gives about 2 per enderman, but the hoppers move at most 9,000 items per hour. The barrel holds 432 pearls and is full after a few minutes. Then the pearls stay on the floor and disappear, and the farm keeps running. For more storage, put a shulker box in the barrel's place and swap it.

## Where to build

Stand on the obsidian platform where you arrive in the End (x 100, z 0) and bridge east, towards positive x. Your spot in the farm is x 300, z 0. Place the Litematica file with its lowest corner (smallest x, y, z) at 298, 48, -10. Its lowest layer is then level with the obsidian.

Don't build it closer. In three test worlds the main island reached up to 173 blocks from the centre, and endermen on it take the farm's places. With your spot at x 200 only 975 per hour came, at x 230 2,865.

## Building order

1. Bridge from x 103 to x 297 at Y 48, z 0, with bottom slabs. Endermen spawn on full blocks but not on bottom slabs. Where the island is in the way, walk or dig through it.
2. Build your box, the kill cell and the roof at the near end. Check that the six hoppers lead to the barrel: the back three (x 303) point west, the outer front two point to the middle one, the middle one points into the barrel.
3. Set the ladder, the fences and the gate on the roof.
4. Build the walkway (3 wide), then the platform (20 x 20). No torches, light stops the spawning. Endermen will appear on finished parts once you are 24 blocks away. Look at the floor, or wear a carved pumpkin.

A fall is death anywhere here. Sneak at the edges and leave valuables at home until the farm stands.

## Getting the endermite

Do this on the roof, with the gate closed. The endermite pushes you when it bites, and without fences my test player fell into the void.

1. Put 3 temporary fences on the open front edge of the roof (x 301).
2. Stand at the end with the smaller z (north) and place the boat in the middle of the roof.
3. Look straight down and throw pearls at your feet. Each throw costs up to 5 health, so eat and wait in between. In the tests it took 2 to 32 throws in most runs, on average expect 20.
4. When the endermite appears, use the name tag on it at once. An endermite without a name disappears after 2 minutes.
5. Walk over the boat to the other end. The endermite follows you and gets stuck in the boat.
6. Remove the 3 temporary fences, or the endermen can't see it.

If it jumps into the boat before it has its name, the tag can't reach it. Break the boat, use the tag, place the boat again beside it (a boat can't be placed on a mob). If the endermite dies, repeat from step 1.

## Using it

Climb down, walk into the box from the bridge, and stand against the gap facing east. Look slightly down, at the legs of the endermen (about 8 degrees). Hit once the sword is fully charged, about every 0.65 seconds. Don't look up at far endermen through the gap. The barrel is at your feet under the gap.

## Faster version

The lower the floor, the more endermen spawn. The same file with its lowest layer at Y 0 gave 19,260 endermen per hour, and a platform of only 16 x 16 gave the same. The bridge then has to go down 48 blocks. I don't think that is worth it unless you need the XP all the time.

## Tested and not tested

Tested on a local 26.3 server with Carpet, on Easy, with a fake player and skipped time: 5 to 8 minutes of game time per run, several world seeds, no damage to the player in the box, a server restart, a full barrel, and the endermite steps with real pearls, boat and name tag. The farm took 2 to 5 ms per tick at Y 49.

Not tested: building it by hand, climbing the ladder, a real player clicking, servers with speed mods. For the endermite steps I replaced eating with commands. In most rate tests the endermite was placed by command.

## Materials

In the Litematica file:

| Item | Number | Stacks |
|---|---|---|
| end stone | 503 | 7.9 |
| jungle fence | 8 | 0.1 |
| hopper | 6 | 0.1 |
| ladder | 3 | 0.0 |
| jungle slab | 2 | 0.0 |
| barrel | 1 | 0.0 |
| jungle fence gate | 1 | 0.0 |

Not in the file:

| Item | Number | For |
|---|---|---|
| jungle slab | 195 | bridge from the obsidian platform (x 103 to 297), fewer if the island is in the way |
| jungle fence | 3 | temporary, front of the roof |
| ender pearl | about 20, take 64 | getting the endermite, each has a 5% chance |
| any boat | 1 | holds the endermite, take 2 |
| name tag | 1 | keeps the endermite, take 2 (paper and a metal nugget since 26.1) |
| food | a stack | each pearl costs up to 5 health |
| sword with Sweeping Edge III | 1 | see the how-to |

End stone can be mined on the main island. Any other full block works, except ones endermen pick up (dirt, grass, sand, gravel and similar).
