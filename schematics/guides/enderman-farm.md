# Enderman farm for XP and pearls

Endermen spawn on a flat platform in the End, 24 blocks away from you. They see an endermite in a boat above your head, walk to it and stop in front of you. You hit them through a gap 1 block high. They can't reach you. No redstone, no drop tower.

Size 42 x 5 x 14 blocks, 348 blocks, 327 of them end stone. One player, who has to click. Building effort: 2 of 5. Most of the work is the bridge.

Changed on 31.12.2026: the platform is 14 x 16 instead of 20 x 20 and hangs at Y 20 instead of Y 48. The lower a floor is in the End, the more endermen spawn on each block, so the rate stays the same with 176 blocks fewer. If you have built the old one, leave it.

## Rates (26.3, measured locally)

| Floor of the farm | Sword | Endermen per hour | XP per hour |
|---|---|---|---|
| Y 21, as described here | netherite, Sharpness V, Sweeping Edge III | 7,120 and 7,380 | 35,400 and 36,900 |
| Y 49, old version 20 x 20, same worlds | the same | 7,260 and 7,130 | 35,700 and 35,800 |
| Y 49, old version | diamond, Sharpness V, Sweeping Edge III | 6,360 | 31,500 |
| Y 49, old version | diamond, only Sweeping Edge III | 5,230 | 25,600 |
| Y 49, old version | diamond, no enchantments | 680 | 3,300 |
| Y 1, platform 8 x 8 (optional, see below) | netherite, Sharpness V, Sweeping Edge III | about 10,900 | about 54,000 |
| Y 1, platform 10 x 10 | the same | 17,190 | 68,000 |

That is level 0 to 30 in about 2.5 minutes. Sweeping Edge matters most.

Pearls: 3,200 per hour arrive in the barrel without Looting (0.5 per enderman). Looting III gives about 2 per enderman, but the hoppers move at most 9,000 items per hour. The barrel holds 432 pearls and is full after a few minutes. Then the pearls stay on the floor and disappear, and the farm keeps running. For more storage, put a shulker box in the barrel's place and swap it.

## Where to build

From the obsidian platform where you arrive in the End (x 100, z 0) go west onto the main island, to about x 55, z 0. Dig a shaft down to Y 21, with ladders, about 38 blocks. Stop at Y 21: in the two worlds I looked at, the island ended there between Y 11 and 16. Then dig a tunnel 2 high to the east along z 0, with your feet at Y 21, until you see the void. That was somewhere between x 68 and 85. From there you bridge east at Y 20.

Your spot in the farm is x 300, z 0. Place the Litematica file with its lowest corner (smallest x, y, z) at 298, 20, -7. Its lowest layer is level with the bridge.

Don't build it closer. In three test worlds the main island reached up to 173 blocks from the centre, and endermen on it take the farm's places. With your spot at x 200 only 975 per hour came, at x 230 2,865.

## Building order

1. Bridge from the tunnel to x 297 at Y 20, z 0, with bottom slabs, about 220. Endermen spawn on full blocks but not on bottom slabs.
2. Build your box, the kill cell and the roof at the near end. Check that the six hoppers lead to the barrel: the back three (x 303) point west, the outer front two point to the middle one, the middle one points into the barrel.
3. Set the ladder, the fences and the gate on the roof.
4. Build the walkway (3 wide), then the platform (14 wide, 16 long). No torches, light stops the spawning. Endermen will appear on finished parts once you are 24 blocks away. Look at the floor, or wear a carved pumpkin.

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

## Other heights and sizes

Endermen per block of platform rise steeply towards the bottom of the End. With the lowest layer at Y 0, a platform of only 8 x 8 (188 blocks in all) gave about 10,900 endermen per hour in four runs, and 10 x 10 gave 17,190. But the island ends above Y 10, so you would have to build downwards over the void to get there. If you want more at Y 20, make the platform bigger: the rate grows with its area.

If you don't want to dig, use [`enderman-farm-older-version`](../parts/enderman-farm-older-version.litematic) at Y 48, level with the obsidian platform. Its lowest corner goes to 298, 48, -10, and you bridge from x 103 to x 297. It needs 176 blocks more.

## Tested and not tested

Tested on a local 26.3 server with Carpet, on Easy, with a fake player and skipped time: 5 to 8 minutes of game time per run, several world seeds, no damage to the player in the box, a server restart, a full barrel, and the endermite steps with real pearls, boat and name tag. The farm took 2 to 5 ms per tick at Y 49. The new version ran for 6 minutes each in two worlds, the old one beside it. The endermite steps, the full barrel and the restart were tested with the old one. The box, the cell and the roof are the same.

On a real server with speed mods, 30.12.2026, old version: 912 pearls after 10 minutes (chests full), the same as locally.

On a real server with speed mods, 31.12.2026, this version, flat desert, Easy: 1,220 endermen and 912 pearls (storage full after 7 minutes) in 10 minutes, 1,206 and 912 in the same local test.

Not tested: building it by hand, the shaft and tunnel, climbing the ladder, a real player clicking. For the endermite steps I replaced eating with commands. In most rate tests the endermite was placed by command.

## Materials

In the Litematica file:

| Item | Number | Stacks |
|---|---|---|
| end stone | 327 | 5.1 |
| jungle fence | 8 | 0.1 |
| hopper | 6 | 0.1 |
| ladder | 3 | 0.0 |
| jungle slab | 2 | 0.0 |
| barrel | 1 | 0.0 |
| jungle fence gate | 1 | 0.0 |

Not in the file:

| Item | Number | For |
|---|---|---|
| jungle slab | about 230 | bridge at Y 20 from the edge of the main island (x about 68 to 85) to x 297 |
| ladder | about 40 | shaft from the top of the island down to Y 21 |
| jungle fence | 3 | temporary, front of the roof |
| ender pearl | about 20, take 64 | getting the endermite, each has a 5% chance |
| any boat | 1 | holds the endermite, take 2 |
| name tag | 1 | keeps the endermite, take 2 (paper and a metal nugget since 26.1) |
| food | a stack | each pearl costs up to 5 health |
| sword with Sweeping Edge III | 1 | see the how-to |

End stone can be mined on the main island. The shaft and the tunnel to the bridge give about 100 of it. Any other full block works, except ones endermen pick up (dirt, grass, sand, gravel and similar).
