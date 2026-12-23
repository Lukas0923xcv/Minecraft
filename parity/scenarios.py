"""The worlds that scripts/test_parity.py builds and compares.

All commands run from the origin of the scenario's own area in a flat world, so ~ ~ ~ is the first free block above the grass.
A command may start with "player: " (runs as the test player). `every` is the number of ticks between two recorded states;
block changes are always recorded one by one.
"""

from __future__ import annotations

import random
import re
from collections import Counter
from dataclasses import dataclass, field
from typing import Callable


@dataclass
class State:
    """The end of a run, parsed from the .state file: blocks, block entities and entities as text."""
    blocks: Counter
    entities: Counter
    lines: list[str]

    @staticmethod
    def parse(text: str) -> "State":
        blocks, entities, lines = Counter(), Counter(), text.splitlines()
        for line in lines:
            part = line.split(" ", 5)
            if part[0] == "B":
                blocks[part[4]] += 1
            elif part[0] == "E":
                entities[part[2]] += 1
        return State(blocks, entities, lines)


@dataclass
class Scenario:
    title: str
    build: list[str]
    ticks: int
    every: int = 1
    # what the player does while the world runs: list of (tick, commands)
    then: list[tuple[int, list[str]]] = field(default_factory=list)
    core: bool = False  # part of the short set that runs in every pull request
    measure: Callable[["State"], dict[str, float]] | None = None  # numbers to compare over many seeds, where chance decides
    height: int = 30
    nether: bool = False
    prepare: list[str] = field(default_factory=list)  # before the seeds are set; may cause drops, they are removed
    chunks: int = 2  # loaded chunks around the origin, in each direction


def fill(x1, y1, z1, x2, y2, z2, block, mode="") -> str:
    return f"fill ~{x1} ~{y1} ~{z1} ~{x2} ~{y2} ~{z2} {block} {mode}".strip()


def put(x, y, z, block) -> str:
    return f"setblock ~{x} ~{y} ~{z} {block}"


def summon(kind, x, y, z, nbt="") -> str:
    return f"summon {kind} ~{x} ~{y} ~{z} {nbt}".strip()


FACES = ("north", "south", "east", "west")
ALL_FACES = FACES + ("up", "down")


def fuzz(seed: int, size: int = 14, layers: int = 4) -> list[str]:
    """A random heap of redstone parts driven by a few clocks. It makes no sense as a machine, which is the point: it
    reaches update orders nobody would think of testing."""
    r = random.Random(seed)
    parts: list[tuple[int, Callable[[], str]]] = [
        (26, lambda: "redstone_wire"),
        (8, lambda: f"repeater[facing={r.choice(FACES)},delay={r.randint(1, 4)}]"),
        (6, lambda: f"comparator[facing={r.choice(FACES)},mode={r.choice(('compare', 'subtract'))}]"),
        (4, lambda: "redstone_torch"),
        (3, lambda: f"redstone_wall_torch[facing={r.choice(FACES)}]"),
        (8, lambda: f"observer[facing={r.choice(ALL_FACES)}]"),
        (6, lambda: f"piston[facing={r.choice(ALL_FACES)}]"),
        (7, lambda: f"sticky_piston[facing={r.choice(ALL_FACES)}]"),
        (3, lambda: "slime_block"), (2, lambda: "honey_block"), (4, lambda: "redstone_lamp"),
        (2, lambda: "copper_bulb"), (2, lambda: "note_block"), (2, lambda: "target"), (2, lambda: "redstone_block"),
        (8, lambda: "stone"), (3, lambda: "glass"), (2, lambda: "sand"),
        (2, lambda: f"powered_rail[shape={r.choice(('north_south', 'east_west'))}]"),
        (1, lambda: f"activator_rail[shape={r.choice(('north_south', 'east_west'))}]"),
        (2, lambda: f"oak_trapdoor[facing={r.choice(FACES)},half={r.choice(('top', 'bottom'))}]"),
        (2, lambda: f"oak_fence_gate[facing={r.choice(FACES)}]"),
        (2, lambda: f'dropper[facing={r.choice(ALL_FACES)}]{{Items:[{{Slot:0b,id:"stone",count:40}}]}}'),
        (2, lambda: f'dispenser[facing={r.choice(ALL_FACES)}]{{Items:[{{Slot:0b,id:"snowball",count:16}}]}}'),
        (3, lambda: f"hopper[facing={r.choice(FACES + ('down',))}]"
                    + r.choice(("", '{Items:[{Slot:0b,id:"dirt",count:20}]}'))),
        (2, lambda: 'barrel{Items:[{Slot:0b,id:"cobblestone",count:64},{Slot:1b,id:"egg",count:7}]}'),
        (1, lambda: "cauldron"), (1, lambda: "waxed_copper_bulb"), (1, lambda: "tnt" if r.random() < 0.1 else "stone"),
    ]
    weights, makers = zip(*parts)
    out = [fill(0, 0, 0, size + 4, layers + 3, size + 4, "air")]
    for y in range(layers):
        if y % 2 == 0:  # a floor under every second layer, because dust and repeaters need one
            out.append(fill(0, y * 1, 0, size, y * 1, size, "stone"))
            continue
        for x in range(size):
            for z in range(size):
                if r.random() < 0.8:
                    out.append(put(x, y, z, r.choices(makers, weights)[0]()))
    # five independent clocks that keep the heap moving
    for i, (x, z) in enumerate(((2, 2), (11, 3), (6, 7), (3, 11), (11, 11))):
        out += [put(x, 1, z, "observer[facing=east]"), put(x + 1, 1, z, "observer[facing=west]"),
                put(x, 1, z + 1, "redstone_wire")] if i % 2 else \
               [put(x, 1, z, "stone"), put(x + 1, 1, z, "comparator[facing=west,mode=subtract]"),
                put(x + 1, 1, z + 1, "redstone_block"), put(x + 2, 1, z, "redstone_wire")]
    return out


def redstone() -> list[str]:
    out = []
    # repeater loops with different periods, each with a line of lamps
    for i, delay in enumerate((1, 2, 3, 4)):
        z = i * 5
        out += [fill(0, 0, z, 9, 0, z + 3, "stone"),
                put(0, 1, z, f"repeater[facing=west,delay={delay}]"), put(1, 1, z, "redstone_wire"),
                put(1, 1, z + 1, f"repeater[facing=north,delay={delay}]"), put(1, 1, z + 2, "redstone_wire"),
                put(0, 1, z + 2, f"repeater[facing=east,delay={delay}]"), put(-1, 0, z + 2, "stone"),
                put(-1, 0, z + 1, "stone"), put(-1, 0, z, "stone"), put(-1, 1, z + 2, "redstone_wire"),
                put(-1, 1, z + 1, f"repeater[facing=south,delay={delay}]"), put(-1, 1, z, "redstone_wire"),
                fill(2, 1, z, 7, 1, z, "redstone_wire"), fill(2, 1, z + 1, 7, 1, z + 1, "redstone_lamp"),
                put(8, 1, z, "note_block"),
                # one pulse to start it
                put(-1, 1, z - 1, "redstone_block"), put(-1, 1, z - 1, "air")]
    # comparator clock, torch burnout, observer pair, T flip-flop with a copper bulb
    out += [fill(13, 0, 0, 24, 0, 16, "stone"),
            put(14, 1, 1, "comparator[facing=west,mode=subtract]"), put(13, 1, 1, "redstone_block"),
            put(15, 1, 1, "redstone_wire"), put(15, 1, 2, "redstone_wire"), put(14, 1, 2, "redstone_wire"),
            put(18, 1, 1, "stone"), put(19, 1, 1, "redstone_wall_torch[facing=east]"), put(19, 2, 1, "stone"),
            put(18, 2, 1, "redstone_wire"), put(20, 1, 1, "redstone_wire"),
            put(14, 1, 6, "observer[facing=east]"), put(15, 1, 6, "observer[facing=west]"),
            put(13, 1, 6, "copper_bulb"), put(16, 1, 6, "copper_bulb"), put(12, 1, 6, "comparator[facing=east]")]
    # a big sheet of dust: the order in which it updates depends on the position
    out += [fill(13, 0, 9, 24, 0, 20, "stone"), fill(13, 1, 9, 24, 1, 20, "redstone_wire"),
            put(18, 1, 14, "redstone_lamp"), put(12, 0, 9, "stone"), put(12, 1, 9, "observer[facing=west]"),
            put(11, 0, 9, "stone"), put(11, 1, 9, "repeater[facing=west,delay=4]")]
    return out


def pistons() -> list[str]:
    out = []
    # flying machines in both directions with different phases
    for i in range(3):
        y, z = 4 + i * 5, 2 + i * 8
        out += [put(0, y, z, "slime_block"), put(1, y, z, "slime_block"), put(2, y, z, "sticky_piston[facing=west]"),
                put(3, y, z, "observer[facing=west]"), put(0, y, z + 1, "observer[facing=east]"),
                put(1, y, z + 1, "piston[facing=east]"), put(2, y, z + 1, "slime_block"), put(3, y, z + 1, "slime_block"),
                put(24, y, z, "obsidian"), put(24, y, z + 1, "obsidian"), put(-8, y, z, "obsidian"), put(-8, y, z + 1, "obsidian")]
    # sticky pistons on observer clocks, dropping and pulling back blocks, with sand on top
    for i in range(5):
        x = i * 4
        out += [put(x, 0, 28, "observer[facing=south]"), put(x, 0, 29, "observer[facing=north]"),
                put(x, 0, 27, f"{'sticky_' if i % 2 else ''}piston[facing=north]"), put(x, 0, 26, "stone"),
                put(x, 0, 25, "sand"), put(x, 1, 25, "gravel"), put(x, 2, 25, "sand")]
    # a slime block launcher with entities on it, and a honey wall
    out += [put(-6, 0, 10, "sticky_piston[facing=up]"), put(-6, 1, 10, "slime_block"), put(-5, 1, 10, "slime_block"),
            put(-7, 0, 10, "observer[facing=west]"), put(-8, 0, 10, "observer[facing=east]"),
            summon("item", -6, 3, 10, '{Item:{id:"diamond",count:3}}'), summon("armor_stand", -5, 3, 10)]
    return out


def hoppers() -> list[str]:
    out = []
    items = ("stone", "dirt", "diamond", "egg", "iron_ingot", "gold_nugget", "stick", "bone")
    # three item sorters under one hopper line, fed by a full double chest
    fed = ",".join(f'{{Slot:{s}b,id:"{items[s % len(items)]}",count:{16 if items[s % len(items)] == "egg" else 64}}}' for s in range(27))
    out += [put(0, 6, 0, f"chest[facing=north,type=single]{{Items:[{fed}]}}"), put(0, 5, 0, "hopper[facing=east]")]
    for i in range(1, 9):
        out.append(put(i, 5, 0, f"hopper[facing={'east' if i < 8 else 'down'}]"))
    out.append(put(8, 4, 0, "chest"))
    for i, item in enumerate(("stone", "diamond", "gold_nugget")):
        x = 1 + i * 3
        filt = f'{{Slot:0b,id:"{item}",count:41}},' + ",".join(
            f'{{Slot:{s}b,id:"stick",count:1,components:{{"minecraft:custom_name":"x"}}}}' for s in range(1, 5))
        # The filter reads 2, one item more reads 3. Three dust further that is 0 or 1; the torch turns it around and holds the
        # lower hopper until there is a surplus
        out += [put(x, 4, 1, "stone"), put(x, 2, 0, "chest[facing=north]"), put(x, 3, 0, "hopper[facing=down]"),
                fill(x, 3, -4, x, 3, -1, "stone"), put(x, 4, -1, "comparator[facing=south]"), fill(x, 4, -4, x, 4, -2, "redstone_wire"),
                fill(x - 1, 2, -3, x - 1, 2, -1, "stone"), fill(x - 1, 4, -3, x - 1, 4, -1, "stone"), put(x - 1, 3, 0, "stone"),
                fill(x - 1, 3, -3, x - 1, 3, -1, "redstone_wire"), put(x - 1, 3, -4, "redstone_wall_torch[facing=west]"),
                put(x, 4, 0, f"hopper[facing=south]{{Items:[{filt}]}}")]
    # hopper clock: two hoppers pass items to each other
    out += [fill(14, 0, 0, 20, 0, 4, "stone"),
            put(16, 1, 1, 'hopper[facing=east]{Items:[{Slot:0b,id:"stone",count:7}]}'), put(17, 1, 1, "hopper[facing=west]"),
            put(15, 1, 1, "comparator[facing=east]"), put(18, 1, 1, "comparator[facing=west]"),
            put(14, 1, 1, "redstone_wire"), put(19, 1, 1, "redstone_wire")]
    # hoppers fight over the same chest, and pick up loose items; furnaces, composter, brewing stand
    out += [put(0, 4, 10, f"chest{{Items:[{fed}]}}"), put(0, 3, 10, "hopper"), put(0, 2, 10, "dropper[facing=down]"),
            put(1, 4, 10, "hopper[facing=west]"), put(0, 5, 10, "hopper"), put(0, 4, 11, "hopper[facing=north]"),
            summon("item", 0.5, 7, 10.5, '{Item:{id:"apple",count:30}}'), summon("item", 0.6, 7, 11.5, '{Item:{id:"apple",count:50}}'),
            put(5, 3, 10, 'hopper{Items:[{Slot:0b,id:"beef",count:20}]}'), put(5, 2, 10, "furnace"),
            put(6, 2, 10, 'hopper[facing=west]{Items:[{Slot:0b,id:"coal",count:5}]}'), put(5, 1, 10, "hopper[facing=down]"), put(5, 0, 10, "barrel"),
            put(9, 3, 10, 'hopper{Items:[{Slot:0b,id:"wheat_seeds",count:64},{Slot:1b,id:"hay_block",count:20}]}'), put(9, 2, 10, "composter"),
            put(9, 1, 10, "hopper"), put(9, 0, 10, "barrel"),
            put(13, 3, 10, 'hopper{Items:[{Slot:0b,id:"nether_wart",count:4}]}'), put(13, 2, 10,
                'brewing_stand{Fuel:20b,Items:[{Slot:0b,id:"potion",count:1,components:{"minecraft:potion_contents":"minecraft:water"}}]}'),
            put(13, 1, 10, "hopper"), put(13, 0, 10, "barrel")]
    # droppers in a loop on a clock, one with nine different stacks (random slot)
    out += [put(18, 0, 10, 'dropper[facing=up]{Items:[' + ",".join(f'{{Slot:{s}b,id:"{items[s % 8]}",count:9}}' for s in range(9)) + ']}'),
            put(18, 1, 10, "dropper[facing=up]"), put(18, 2, 10, "hopper[facing=east]"), put(19, 2, 10, "hopper[facing=down]"),
            put(19, 1, 10, "hopper[facing=down]"), put(19, 0, 10, "hopper[facing=west]"),
            put(18, 0, 9, "observer[facing=north]"), put(18, 0, 8, "observer[facing=south]"),
            put(18, 1, 9, "observer[facing=north]"), put(18, 1, 8, "observer[facing=south]")]
    # crafter fed by a hopper
    out += [put(22, 2, 10, 'hopper[facing=down]{Items:[{Slot:0b,id:"iron_nugget",count:36}]}'), put(22, 1, 10, "crafter[orientation=east_up]"),
            put(22, 1, 9, "observer[facing=north]"), put(22, 1, 8, "observer[facing=south]"), put(23, 1, 10, "hopper[facing=down]"), put(23, 0, 10, "barrel")]
    return out


def stream() -> list[str]:
    """A water stream that carries items over four stairs of hoppers, as in a mob farm."""
    out = [fill(-1, 1, -1, 29, 9, 1, "glass"), fill(0, 2, 0, 28, 9, 0, "air")]
    for x in range(28):
        y = 6 - x // 7
        out += [fill(x, 1, 0, x, y - 2, 0, "glass"), put(x, y - 1, 0, "barrel"), put(x, y, 0, "hopper")]
    return out + [put(28, 2, 0, "glass"), put(0, 7, 0, "water")]


def stream_loot() -> list[tuple[int, list[str]]]:
    """More than the first hoppers can take, so that the items pass over full, busy and empty ones."""
    kinds = (("rotten_flesh", 4), ("gold_nugget", 6), ("rotten_flesh", 3), ("gold_nugget", 5), ("golden_sword", 1), ("gold_ingot", 1))
    return [(t, [summon("item", 0.3 + t % 4 * 0.1, 8.5, 0.5, f'{{Item:{{id:"{kind}",count:{count}}}}}')])
            for t in range(100, 1800) for kind, count in [kinds[t % len(kinds)]]]


def minecarts() -> list[str]:
    out = [fill(0, 0, 0, 16, 0, 12, "stone")]
    # a loop with powered rails, a slope and a detector rail
    out += [put(0, 1, 0, "rail[shape=south_east]"), put(12, 1, 0, "rail[shape=south_west]"),
            put(0, 1, 8, "rail[shape=north_east]"), put(12, 1, 8, "rail[shape=north_west]")]
    for x in range(1, 12):
        kind = "powered_rail[powered=true,shape=east_west]" if x % 4 == 2 else "detector_rail[shape=east_west]" if x == 5 else "rail[shape=east_west]"
        if "powered" in kind:
            out += [put(x, 0, 0, "redstone_block"), put(x, 0, 8, "redstone_block")]
        out += [put(x, 1, 0, kind), put(x, 1, 8, kind)]
    for z in range(1, 8):
        out += [put(0, 1, z, "rail[shape=north_south]"), put(12, 1, z, "rail[shape=north_south]")]
    out += [summon("minecart", 2.5, 1.1, 0.5, "{Motion:[0.4d,0d,0d]}"), summon("minecart", 9.5, 1.1, 0.5, "{Motion:[-0.3d,0d,0d]}"),
            summon("chest_minecart", 6.5, 1.1, 8.5, '{Motion:[0.4d,0d,0d],Items:[{Slot:0b,id:"stone",count:64}]}'),
            summon("hopper_minecart", 3.5, 1.1, 8.5, "{Motion:[-0.4d,0d,0d]}"), summon("furnace_minecart", 0.5, 1.1, 4.5, "{Fuel:3000s,PushX:0d,PushZ:1d}"),
            summon("tnt_minecart", 12.5, 1.1, 5.5, "{Motion:[0d,0d,0.2d]}"), summon("pig", 8.5, 1.1, 0.5), summon("cow", 4.5, 1.1, 8.5),
            # a hopper minecart that empties a chest, and a hopper that empties a minecart
            put(16, 3, 3, 'chest{Items:[{Slot:0b,id:"dirt",count:64},{Slot:5b,id:"egg",count:16}]}'), put(16, 1, 3, "powered_rail[shape=north_south]"),
            put(16, 0, 3, "hopper"), put(16, -1, 3, "barrel"), summon("hopper_minecart", 16.5, 1.1, 3.5)]
    # twenty carts squeezed into one spot push each other
    out += [fill(3, 1, 3, 9, 3, 6, "glass", "hollow"), fill(4, 1, 4, 8, 1, 5, "rail")]
    out += [summon("minecart", 5 + i % 4 * 0.7, 1.1, 4.5 + i % 2) for i in range(20)]
    return out


def items() -> list[str]:
    out = [fill(0, 0, 0, 20, 3, 8, "glass"), fill(1, 1, 1, 19, 3, 7, "air"),
           fill(1, 1, 1, 1, 1, 7, "water"), fill(14, 0, 1, 16, 0, 7, "ice"), fill(18, 0, 1, 19, 0, 7, "blue_ice"),
           # bubble columns up and down
           fill(24, 0, 0, 28, 12, 3, "glass"), fill(25, 1, 1, 25, 11, 1, "water"), fill(27, 1, 1, 27, 11, 1, "water"),
           put(25, 0, 1, "soul_sand"), put(27, 0, 1, "magma_block")]
    kinds = ("diamond", "stone", "diamond", "egg", "stone", "oak_log", "diamond_sword")
    r = random.Random(4)
    for i in range(140):
        kind = kinds[i % len(kinds)]
        count = 1 if kind == "diamond_sword" else r.randint(1, 16)
        out.append(summon("item", round(2 + r.random() * 17, 3), 2, round(1.5 + r.random() * 5, 3),
                          f'{{Item:{{id:"{kind}",count:{count}}},Motion:[{r.uniform(-.2, .2):.3f}d,0.1d,{r.uniform(-.2, .2):.3f}d]}}'))
    for i in range(12):
        out += [summon("item", 25.5, 2 + i * 0.5, 1.5, '{Item:{id:"stone",count:9}}'), summon("item", 27.5, 5 + i * 0.4, 1.5, '{Item:{id:"dirt",count:9}}')]
    # items that burn, that are about to despawn, and that can't be picked up
    out += [fill(0, 0, 14, 6, 1, 18, "glass"), fill(1, 1, 15, 5, 1, 17, "lava"), summon("item", 3, 4, 16, '{Item:{id:"stone",count:9}}'),
            summon("item", 4, 4, 16, '{Item:{id:"netherite_ingot",count:9}}'), summon("item", 12, 1, 16, '{Item:{id:"stone",count:5},Age:5800s}'),
            summon("item", 12.4, 1, 16, '{Item:{id:"stone",count:5},Age:5500s}'), summon("item", 12.8, 1, 16, '{Item:{id:"stone",count:5},Age:-32768s}')]
    return out


def experience() -> list[str]:
    r = random.Random(8)
    out = [fill(-6, 0, -6, 6, 4, 6, "glass", "outline"), fill(-5, 0, -5, 5, 0, 5, "stone"), "probe join ~0.5 ~1 ~0.5",
           'player: item replace entity @s weapon.mainhand with diamond_pickaxe[damage=800,enchantments={"minecraft:mending":1}]']
    out += [summon("experience_orb", round(r.uniform(-4, 4), 3), 2, round(r.uniform(-4, 4), 3), f"{{Value:{r.choice((1, 1, 3, 7, 17))}s}}") for _ in range(120)]
    return out


def fluids() -> list[str]:
    r = random.Random(12)
    out = [fill(0, 0, 0, 23, 0, 23, "stone"), fill(0, 1, 0, 23, 7, 23, "glass", "outline")]
    for _ in range(260):  # rough ground, so that the flow has to find its way
        out.append(put(r.randint(1, 22), r.randint(1, 5), r.randint(1, 22), r.choice(("stone", "stone", "oak_slab", "oak_fence", "ladder", "sponge" if r.random() < .1 else "stone"))))
    out += [put(4, 7, 4, "water"), put(18, 7, 5, "lava"), put(12, 6, 18, "water"), put(6, 6, 17, "lava"), put(19, 6, 19, "water"),
            # infinite source, cobblestone generator with a piston, concrete powder
            fill(28, 0, 0, 32, 1, 3, "stone"), put(29, 1, 1, "water"), put(31, 1, 1, "water"), put(30, 1, 1, "air"),
            fill(28, 0, 8, 34, 3, 12, "glass"), fill(29, 1, 10, 33, 2, 10, "air"), put(29, 2, 10, "water"), put(33, 2, 10, "lava"),
            put(31, 1, 9, "observer[facing=south]"), put(31, 1, 8, "observer[facing=north]"), put(26, 6, 6, "red_concrete_powder"), put(26, 5, 6, "water")]
    return out


def tnt() -> list[str]:
    r = random.Random(16)
    kinds = ("stone", "dirt", "oak_planks", "glass", "obsidian", "sandstone", "chest", "oak_log")
    out = [fill(0, -2, 0, 24, -1, 24, "stone")]
    for x in range(0, 24, 2):
        for z in range(0, 24, 2):
            out.append(fill(x, 0, z, x + 1, r.randint(1, 4), z + 1, r.choice(kinds)))
    out += [put(x, 5, z, "tnt") for x in range(2, 24, 4) for z in range(2, 24, 4)]
    out += [summon("tnt", 5 + i * 0.03, 6, 5, f"{{fuse:{40 + i}s}}") for i in range(12)]
    out += [summon("tnt", 12.5, 5, 12.5, "{fuse:60s}"), summon("creeper", 18, 6, 18, "{ignited:1b,powered:1b,NoAI:1b}"),
            fill(8, 1, 8, 12, 4, 12, "water"), summon("tnt", 10, 3, 10, "{fuse:80s}"), summon("cow", 14, 6, 4), summon("item", 14, 6, 6, '{Item:{id:"stone",count:4}}'),
            put(4, 5, 21, "redstone_block")]
    return out


def crops() -> list[str]:
    out = ["gamerule random_tick_speed 60", fill(0, -1, 0, 20, -1, 8, "farmland[moisture=7]"), fill(0, -1, 4, 20, -1, 4, "water")]
    for z, crop in enumerate(("wheat", "carrots", "potatoes", "beetroots")):
        out.append(fill(0, 0, z, 20, 0, z, crop))
    out += [fill(0, 0, 5, 20, 0, 5, "pumpkin_stem"), fill(0, 0, 7, 20, 0, 7, "melon_stem"),
            fill(0, -1, 10, 20, -1, 10, "sand"), fill(0, -1, 11, 20, -1, 11, "water"), fill(0, 0, 10, 20, 0, 10, "sugar_cane"),
            fill(0, -1, 14, 20, -1, 14, "sand")]
    out += [put(x, 0, 14, "cactus") for x in range(0, 21, 2)]
    out += [put(x, 0, 17, "bamboo") for x in range(0, 21, 3)]
    out += [put(x, 0, 23, f"{kind}_sapling") for x, kind in ((0, "oak"), (8, "birch"), (16, "spruce"), (24, "acacia"))]
    out += [fill(24, 0, 0, 30, 0, 6, "soul_sand"), fill(24, 1, 0, 30, 1, 6, "nether_wart"),
            fill(24, 0, 10, 28, 8, 14, "glass"), fill(25, 1, 11, 27, 7, 13, "water"), fill(25, 1, 11, 27, 1, 13, "kelp"),
            fill(-8, -1, 0, -3, -1, 6, "dirt"), put(-5, -1, 3, "grass_block"), put(-6, 0, 10, "budding_amethyst"),
            fill(-8, 0, 14, -4, 3, 18, "oak_leaves[persistent=false,distance=7]"), fill(-8, 0, 20, -4, 2, 22, "copper_block"),
            put(-8, 6, 24, "stone"), put(-8, 5, 24, "vine[up=true]"), put(-6, 6, 24, "stone"), put(-6, 5, 24, "cave_vines"),
            fill(-8, 0, 26, -4, 0, 28, "ice"), put(-6, 1, 27, "glowstone")]
    return out


def mobs() -> list[str]:
    r = random.Random(20)
    out = [fill(0, 0, 0, 26, 6, 26, "glass", "outline"), fill(1, -1, 1, 25, -1, 25, "grass_block")]
    for _ in range(50):
        out.append(put(r.randint(2, 24), 0, r.randint(2, 24), r.choice(("stone", "oak_slab", "oak_fence", "water", "ladder"))))
    kinds = ("cow", "sheep", "pig", "chicken", "wolf", "horse", "rabbit", "cat", "fox", "goat", "bee", "parrot", "iron_golem", "zombie",
             "skeleton", "spider", "creeper", "slime", "zombified_piglin", "enderman", "witch", "bat", "llama", "panda", "armadillo",
             "piglin", "hoglin", "axolotl", "frog", "allay", "camel", "sniffer", "turtle", "silverfish", "husk", "stray", "magma_cube", "drowned")
    return out + [summon(k, round(r.uniform(2, 24), 2), 1, round(r.uniform(2, 24), 2), "{PersistenceRequired:1b}") for k in kinds * 2]


def breeding() -> list[str]:
    out = [fill(0, -1, 0, 16, 4, 16, "glass", "outline")]
    for i in range(24):
        kind = ("cow", "sheep", "pig", "chicken")[i % 4]
        out.append(summon(kind, 2 + i % 6 * 2, 0, 2 + i // 6 * 3, "{InLove:600}"))
    return out


def villagers() -> list[str]:
    out = [fill(0, -1, 0, 20, 6, 20, "glass", "outline")]
    for i in range(12):
        out += [put(2 + i % 6 * 3, 0, 2 + i // 6 * 14, "white_bed[facing=south,part=foot]"), put(2 + i % 6 * 3, 0, 3 + i // 6 * 14, "white_bed[facing=south,part=head]")]
    for i, block in enumerate(("lectern", "composter", "fletching_table", "smithing_table", "barrel", "loom")):
        out.append(put(3 + i * 3, 0, 10, block))
    out += ["time set 8500", "gamerule advance_time true", put(10, 0, 8, "bell"), fill(12, -1, 12, 15, -1, 15, "farmland[moisture=7]"), fill(12, 0, 12, 15, 0, 15, "wheat[age=7]")]
    out += [summon("villager", 4 + i * 2, 0, 7, '{Inventory:[{id:"bread",count:24}]}') for i in range(6)]
    return out


def trading() -> list[str]:
    offers = ('{buy:{id:"emerald",count:1},sell:{id:"bread",count:6},maxUses:16,xp:2,priceMultiplier:0.05f},'
              '{buy:{id:"wheat",count:20},sell:{id:"emerald",count:1},maxUses:16,xp:10,priceMultiplier:0.05f}')
    return [fill(-4, -1, -4, 4, 4, 4, "glass", "outline"), put(2, 0, 2, "composter"), "probe join ~0.5 ~ ~0.5",
            "player: item replace entity @s inventory.0 with emerald 64", "player: item replace entity @s inventory.1 with wheat 64",
            "player: item replace entity @s inventory.2 with wheat 64",
            summon("villager", 1.5, 0, 1.5, f'{{VillagerData:{{profession:"farmer",level:1,type:"plains"}},Offers:{{Recipes:[{offers}]}},Xp:1}}')]


def iron_farm() -> list[str]:
    """Three frightened villagers above water, with a zombie in view. The usual small iron farm."""
    slept = '{Brain:{memories:{"minecraft:last_slept":{value:99000L}}}}'
    out = [fill(-2, 5, -2, 14, 7, 14, "glass", "outline"), fill(-1, 6, -1, 13, 7, 13, "air"), fill(-1, 5, -1, 13, 5, 13, "stone"),
           # cell with beds in the floor, and a window through which the villagers see the zombie. Glass would block their view
           fill(4, 9, 4, 8, 12, 8, "glass", "hollow"), fill(5, 11, 8, 7, 11, 8, "air"), put(6, 9, 9, "stone"),
           fill(5, 10, 9, 7, 12, 10, "glass"), fill(6, 10, 9, 6, 11, 9, "air"), fill(5, 11, 9, 7, 11, 9, "air")]
    for i in range(3):
        out += [put(5 + i, 9, 5, "white_bed[facing=south,part=foot]"), put(5 + i, 9, 6, "white_bed[facing=south,part=head]"),
                summon("villager", 5.5 + i, 10, 7.5, slept)]
    out += [fill(4, 11, 9, 4, 11, 9, "glass"), fill(8, 11, 9, 8, 11, 9, "glass"),
            summon("zombie", 6.5, 10, 9.5, '{PersistenceRequired:1b,equipment:{head:{id:"stone_button",count:1}}}')]
    return out


def spawning() -> list[str]:
    """A dark box around a player, 24 to 40 blocks away, like the usual mob farm."""
    return ["gamerule spawn_mobs true", "time set midnight", fill(-40, -1, -40, 40, -1, 40, "stone"), "probe join ~0.5 ~ ~0.5"]


def piglins() -> list[str]:
    out = [fill(-9, -1, -9, 9, 5, 9, "glass", "outline"), fill(-1, 0, -1, 1, 0, 1, "stone"), fill(-1, 1, -1, 1, 3, 1, "iron_bars", "outline"),
           "probe join ~0.5 ~1 ~0.5", 'player: item replace entity @s weapon.mainhand with diamond_sword[enchantments={"minecraft:looting":3}]',
           "player: effect give @s regeneration infinite 4 true"]
    r = random.Random(24)
    for _ in range(40):
        a, b = r.uniform(3, 8) * r.choice((-1, 1)), r.uniform(-8, 8)
        out.append(summon("zombified_piglin", round(a, 2), 0, round(b, 2)))
    return out


def loot(state: State) -> Counter:
    """Items on the ground and in the player's inventory."""
    found: Counter = Counter()
    for line in state.lines:
        if line.startswith("E ") and line.split(" ")[2] == "item":
            stack = re.search(r"Item:\{(.*)", line).group(1)
        elif line.startswith("P "):
            stack = re.search(r"Inventory:\[(.*?)\],Invulnerable", line).group(1)
        else:
            continue
        # a stack is saved as {..., count: 3, id: "minecraft:stone"}; components may stand before it
        for count, kind in re.findall(r'count:(\d+),id:"minecraft:(\w+)"', stack):
            found[kind] += int(count)
    return found


def ages(state: State, block: str) -> int:
    return sum(n * int(re.search(r"age=(\d+)", text).group(1)) for text, n in state.blocks.items() if text.startswith(block + "["))


def count(state: State, *names: str) -> int:
    return sum(n for text, n in state.blocks.items() if text.split("[")[0] in names)


def measure_tnt(state: State) -> dict[str, float]:
    items = loot(state)
    return {"blocks left": sum(state.blocks.values()) - count(state, "bedrock", "dirt", "grass_block"), "items dropped": sum(items.values())}


def measure_crops(state: State) -> dict[str, float]:
    return {"wheat, carrot, potato and beetroot growth": sum(ages(state, c) for c in ("wheat", "carrots", "potatoes", "beetroots")),
            "pumpkins and melons": count(state, "pumpkin", "melon"), "sugar cane": count(state, "sugar_cane"), "cactus": count(state, "cactus"),
            "bamboo": count(state, "bamboo"), "nether wart growth": ages(state, "nether_wart"), "kelp": count(state, "kelp", "kelp_plant"),
            "logs of grown trees": count(state, "oak_log", "birch_log", "spruce_log", "acacia_log"),
            "leaves": sum(n for text, n in state.blocks.items() if "_leaves" in text),
            "amethyst buds": count(state, "small_amethyst_bud", "medium_amethyst_bud", "large_amethyst_bud", "amethyst_cluster")}


def measure_mobs(state: State) -> dict[str, float]:
    return {"mobs alive": sum(n for kind, n in state.entities.items() if kind not in ("item", "experience_orb", "arrow")),
            "items dropped": sum(loot(state).values())}


HOSTILE = ("zombie", "skeleton", "creeper", "spider", "enderman", "witch", "slime", "zombie_villager")


def measure_spawning(state: State) -> dict[str, float]:
    return {kind: state.entities[kind] for kind in HOSTILE[:5]} \
        | {"animals": sum(state.entities[kind] for kind in ("cow", "sheep", "pig", "chicken", "horse", "donkey"))}


def measure_piglins(state: State) -> dict[str, float]:
    items = loot(state)
    return {"zombified piglins killed": 40 - state.entities["zombified_piglin"], "gold nuggets": items["gold_nugget"],
            "gold ingots": items["gold_ingot"], "rotten flesh": items["rotten_flesh"], "golden swords": items["golden_sword"],
            "player XP": next(int(line.split(" ")[1]) for line in state.lines if line.startswith("P "))}


def measure_breeding(state: State) -> dict[str, float]:
    return {"young animals": sum(state.entities[kind] for kind in ("cow", "sheep", "pig", "chicken")) - 24}


def measure_villagers(state: State) -> dict[str, float]:
    return {"villagers": state.entities["villager"], "employed": sum("profession:" in line and "profession:\"minecraft:none" not in line
            for line in state.lines if line.startswith("E ") and line.split(" ")[2] == "villager"), "ripe wheat growth": ages(state, "wheat")}


def measure_iron_farm(state: State) -> dict[str, float]:
    items = loot(state)
    return {"iron ingots": items["iron_ingot"], "poppies": items["poppy"]}


def portal(x: int, z: int) -> list[str]:
    return [fill(x, 0, z, x + 3, 4, z, "obsidian"), fill(x + 1, 1, z, x + 2, 3, z, "nether_portal[axis=x]")]


def nether_cave() -> list[str]:
    """A cave with a flat floor on the other side. The generated Nether differs a little from run to run, also in vanilla.
    "positioned ~ 0 ~" comes after "execute in", which divides x and z by 8."""
    nether = "execute in the_nether positioned ~ 0 ~ run "
    return [nether + fill(-24, y, -24, 24, y + 11, 24, "netherrack") for y in range(0, 120, 12)] \
        + [nether + fill(-20, y, -20, 20, y + 11, 20, "air") for y in range(36, 72, 12)]


def portals() -> list[str]:
    out = portal(0, 0) + [fill(-3, 0, -4, 6, 0, -1, "stone")]
    out += [summon("item", 1.5, 1.5, 0.5, '{Item:{id:"stone",count:4}}'), summon("chicken", 2, 1, 0.5), summon("pig", 1.5, 1, 0.5),
            summon("minecart", 2, 1, 0.5), summon("arrow", 1.5, 2, -3, "{Motion:[0d,0.1d,0.6d]}")]
    return out


SCENARIOS: dict[str, Scenario] = {
    "redstone": Scenario("Redstone clocks, dust order, torch burnout, copper bulbs", redstone(), 600, core=True),
    "pistons": Scenario("Pistons, flying machines, falling blocks, slime and honey", pistons(), 600, core=True),
    "hoppers": Scenario("Hoppers, item sorters, droppers, furnace, composter, brewing, crafter", hoppers(), 2400, every=5, core=True),
    "stream": Scenario("Items in a water stream over hoppers", stream(), 2400, every=5, then=stream_loot(), core=True),
    "minecarts": Scenario("Minecarts on rails, slopes, hopper carts, colliding carts", minecarts(), 1200, core=True),
    "items": Scenario("Dropped items: merging, water, ice, bubble columns, lava, despawning", items(), 700, core=True),
    "experience": Scenario("Experience orbs: merging, pickup, mending", experience(), 400, core=True),
    "fluids": Scenario("Water and lava flow, sources, generators, concrete", fluids(), 900, core=True),
    "tnt": Scenario("TNT, creeper explosion, chain reactions, drops", tnt(), 300, measure=measure_tnt, core=True),
    "crops": Scenario("Random ticks: crops, trees, leaves, copper, grass, ice", crops(), 900, measure=measure_crops, every=5, core=True),
    "mobs": Scenario("38 kinds of mobs: movement, fights, goals", mobs(), 900, measure=measure_mobs, every=2, core=True),
    "breeding": Scenario("Animals breeding", breeding(), 600, measure=measure_breeding, every=2),
    "villagers": Scenario("Villagers: jobs, beds, farming, breeding", villagers(), 3600, measure=measure_villagers, every=5),
    "trading": Scenario("Trading and restocking", trading(), 300, then=[
        (20, ["player: probe trade @e[type=villager,limit=1] 0"] * 3), (40, ["player: probe trade @e[type=villager,limit=1] 1"] * 4)], core=True),
    "iron_farm": Scenario("Iron farm with three villagers and a zombie", iron_farm(), 6000, measure=measure_iron_farm, every=20, then=[
        (t, ["kill @e[type=iron_golem]"]) for t in range(150, 6000, 150)]),
    "spawning": Scenario("Natural spawning and despawning around a player", spawning(), 1200, measure=measure_spawning, every=5, chunks=7),
    "piglins": Scenario("Zombified piglins: group anger, fight, drops with Looting III", piglins(), 1000, measure=measure_piglins, every=2, then=[
        (20, ["player: probe hit @e[type=zombified_piglin,sort=nearest,limit=1]"])]
        + [(40 + i * 15, ["player: probe hit @e[type=zombified_piglin,sort=nearest,limit=1]"]) for i in range(50)]),
    "portals": Scenario("Items, mobs, minecart and arrow through a Nether portal", portals(), 700, nether=True, prepare=nether_cave()),
} | {f"heap{i}": Scenario(f"Random heap of redstone parts no. {i}", fuzz(i), 300, core=i <= 3) for i in range(1, 21)}
