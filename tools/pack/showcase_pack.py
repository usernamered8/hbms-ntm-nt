"""
Build the "New Times showcase" datapack: every HBM block on a stand and every HBM item in chests.

The block and item ids come from the generated 1.20.1 resources, so they are exactly the ids the
mod registers.  The output is a normal datapack:

    dist/hbmnt-showcase-datapack/
        pack.mcmeta
        data/hbmnt/structures/showcase_blocks.nbt
        data/hbmnt/structures/showcase_machines.nbt
        ... one structure per category ...
        data/hbmnt/structures/showcase_items.nbt
        items-index.txt
        README.md

Place them in a world with /place template hbmnt:<name> ~ ~ ~.

Run from the repository root:

    python tools/pack/showcase_pack.py

No third-party NBT library: the structure tag is written directly.
"""

from __future__ import annotations

import gzip
import json
import math
import shutil
import struct
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]
NODE = REPO / "versions" / "1.20.1-fabric" / "build" / "resources" / "main" / "assets" / "hbm"
BLOCKSTATES = NODE / "blockstates"
ITEMS = NODE / "items"
OUT = REPO / "dist" / "hbmnt-showcase-datapack"
NS = "hbmnt"
DATA_VERSION = 3465  # Minecraft 1.20.1

# ---------------------------------------------------------------------------------------------------------------------
# Minimal NBT writer (big-endian, Java edition)

TAG_END, TAG_BYTE, TAG_SHORT, TAG_INT, TAG_LONG, TAG_FLOAT, TAG_DOUBLE = 0, 1, 2, 3, 4, 5, 6
TAG_BYTE_ARRAY, TAG_STRING, TAG_LIST, TAG_COMPOUND, TAG_INT_ARRAY, TAG_LONG_ARRAY = 7, 8, 9, 10, 11, 12


def _name(name: str) -> bytes:
    raw = name.encode("utf-8")
    return struct.pack(">H", len(raw)) + raw


def t_byte(name: str, value: int) -> bytes:
    return bytes([TAG_BYTE]) + _name(name) + struct.pack(">b", value)


def t_int(name: str, value: int) -> bytes:
    return bytes([TAG_INT]) + _name(name) + struct.pack(">i", value)


def t_string(name: str, value: str) -> bytes:
    return bytes([TAG_STRING]) + _name(name) + _name(value)


def t_int_list(name: str, values: list[int]) -> bytes:
    payload = b"".join(struct.pack(">i", v) for v in values)
    return bytes([TAG_LIST]) + _name(name) + bytes([TAG_INT]) + struct.pack(">i", len(values)) + payload


def t_compound_list(name: str, compounds: list[list[bytes]]) -> bytes:
    payload = b"".join(b"".join(children) + bytes([TAG_END]) for children in compounds)
    return bytes([TAG_LIST]) + _name(name) + bytes([TAG_COMPOUND]) + struct.pack(">i", len(compounds)) + payload


def t_compound(name: str, children: list[bytes]) -> bytes:
    return bytes([TAG_COMPOUND]) + _name(name) + b"".join(children) + bytes([TAG_END])


def structure_nbt(size: tuple[int, int, int], palette: list[str],
                  blocks: list[tuple[tuple[int, int, int], int, list[bytes] | None]]) -> bytes:
    """A 1.20.1 structure template.  ``blocks`` is (pos, palette index, block-entity nbt children)."""
    palette_tags = [[t_string("Name", name)] for name in palette]
    block_tags = []
    for pos, state, nbt in blocks:
        children = [t_int_list("pos", list(pos)), t_int("state", state)]
        if nbt:
            children.append(t_compound("nbt", nbt))
        block_tags.append(children)
    root = [
        t_int("DataVersion", DATA_VERSION),
        t_int_list("size", list(size)),
        t_compound_list("palette", palette_tags),
        t_compound_list("blocks", block_tags),
        t_compound_list("entities", []),
    ]
    return bytes([TAG_COMPOUND]) + _name("") + b"".join(root) + bytes([TAG_END])


# ---------------------------------------------------------------------------------------------------------------------
# Categories


MACHINE_PREFIXES = (
    "machine_", "cm_", "pa_", "dfc_", "fusion_", "heater_", "anvil_", "furnace_",
    "launch", "soyuz", "turret_", "crane_", "fluid_", "barrel_", "crate_", "assembly",
    "battery", "solar", "wind", "diesel", "boiler", "turbine", "pump", "valve",
    "conveyor", "press", "arc_", "soldering", "cyclotron", "electrolyser", "centrifuge",
    "crystallizer", "mixer", "silex", "purex", "pyro", "rotary", "shredder", "compressor",
    "exposure", "radiolysis", "autocrafter", "sawmill", "microwave", "keyforge", "funnel",
    "stirling", "ashpit", "storage_drum", "waste_drum", "rail_", "radio_", "network_",
    "red_cable", "red_wire", "red_pipe", "duct", "pipe", "cable", "tank", "foundry",
    "chemplant", "refinery", "coker", "hydrotreater", "catalytic", "vacuum", "liquefactor",
    "solidifier", "well", "mining", "flare", "combustion", "crucible", "strand", "zirnox",
    "watz", "reactor", "rbmk_", "icf_", "sat_", "missile_", "bomb", "nuke_", "mine_",
    "trap", "door", "turret", "coil", "particle", "cyclotron", "hot", "boiler",
)
REACTOR_PREFIXES = ("rbmk_", "dfc_", "pa_", "fusion_", "icf_", "watz", "zirnox", "reactor")
BOMB_PREFIXES = ("nuke_", "bomb", "missile_", "mine_", "trap", "explosive", "tnt")
WORLD_PREFIXES = (
    "ore_", "stone_", "plant_", "dirt", "sand", "gravel", "log_", "leaves", "grass",
    "clay", "bedrock", "basalt", "meteor", "geyser", "volcano", "oil_", "sellafield",
    "stalactite", "stalagmite", "tree", "wood_", "flower", "crop", "vine", "mushroom",
    "cactus", "snow", "ice", "mud", "deepslate", "tuff", "calcite", "dripstone", "moss",
    "azalea", "rooted", "glow_", "shroomlight", "froglight", "sculk", "amethyst",
)
DECOR_PREFIXES = (
    "deco_", "brick_", "concrete_", "vinyl_", "platemetal", "block_", "ingot_", "sheet_",
    "dust_", "powder_", "crystal_", "nugget_", "gem_", "plate_", "wire_", "circuit_",
    "part_", "component_", "item_", "secret_", "trinket_", "holotape_", "book_", "light_",
    "lamp_", "sign_", "fence_", "slab_", "stairs_", "wall_", "pane_", "glass_", "wool_",
    "carpet_", "banner_", "bed_", "skull_", "head_", "pumpkin", "melon", "hay_", "sponge",
    "chest", "crafting", "anvil", "enchanting", "brewing", "cauldron", "beacon", "jukebox",
    "note_", "redstone", "repeater", "comparator", "observer", "piston", "dispenser",
    "dropper", "hopper", "minecart", "boat", "armor_stand", "item_frame", "painting",
    "flower_pot", "campfire", "lantern", "torch", "candle", "chain_", "iron_bars",
    "ladder", "scaffolding", "composter", "beehive", "bee_nest", "honey", "target",
    "lectern", "stonecutter", "smithing", "loom", "cartography", "fletching", "grindstone",
    "bell", "conduit", "respawn", "lodestone", "anchor", "copper_", "raw_",
)


def category(block_id: str) -> str:
    short = block_id.split(":", 1)[-1]
    if short.startswith(REACTOR_PREFIXES):
        return "reactors"
    if short.startswith(BOMB_PREFIXES):
        return "bombs"
    if short.startswith(MACHINE_PREFIXES):
        return "machines"
    if short.startswith(WORLD_PREFIXES):
        return "world"
    if short.startswith(DECOR_PREFIXES):
        return "decor"
    return "misc"


# ---------------------------------------------------------------------------------------------------------------------
# Layout


def grid(ids: list[str], spacing: int = 2) -> tuple[int, int, list[tuple[int, int]]]:
    cols = max(1, math.ceil(math.sqrt(len(ids))))
    rows = max(1, math.ceil(len(ids) / cols))
    positions = [((i % cols) * spacing, (i // cols) * spacing) for i in range(len(ids))]
    return cols, rows, positions


def write_block_structure(path: Path, ids: list[str]) -> tuple[int, int, int]:
    """A grass platform with one block per cell, two blocks apart."""
    ids = sorted(ids)
    cols, rows, positions = grid(ids)
    width, depth = (cols - 1) * 2 + 1, (rows - 1) * 2 + 1
    size = (width, 3, depth)
    pal: list[str] = ["minecraft:grass_block"]
    for block_id in ids:
        if block_id not in pal:
            pal.append(block_id)
    blocks: list[tuple[tuple[int, int, int], int, list[bytes] | None]] = []
    for x in range(width):
        for z in range(depth):
            blocks.append(((x, 0, z), 0, None))
    for block_id, (x, z) in zip(ids, positions):
        blocks.append(((x, 1, z), pal.index(block_id), None))
    path.write_bytes(gzip.compress(structure_nbt(size, pal, blocks), mtime=0))
    return size


def write_item_structure(path: Path, item_ids: list[str]) -> tuple[int, int, int, list[list[str]]]:
    """Stone platform with a chest per 27 items, two blocks apart."""
    item_ids = sorted(item_ids)
    per_chest = 27
    chunks = [item_ids[i:i + per_chest] for i in range(0, len(item_ids), per_chest)]
    cols, rows, positions = grid([str(i) for i in range(len(chunks))])
    width, depth = (cols - 1) * 2 + 1, (rows - 1) * 2 + 1
    size = (width, 2, depth)
    pal = ["minecraft:stone", "minecraft:chest"]
    blocks: list[tuple[tuple[int, int, int], int, list[bytes] | None]] = []
    for x in range(width):
        for z in range(depth):
            blocks.append(((x, 0, z), 0, None))
    for index, (chunk, (x, z)) in enumerate(zip(chunks, positions)):
        items = []
        for slot, item_id in enumerate(chunk):
            items.append([
                t_byte("Slot", slot),
                t_string("id", item_id),
                t_byte("Count", 1),
            ])
        nbt = [t_compound_list("Items", items)] if items else []
        blocks.append(((x, 1, z), 1, nbt))
    path.write_bytes(gzip.compress(structure_nbt(size, pal, blocks), mtime=0))
    return size, chunks


def main() -> int:
    block_ids = sorted(p.stem for p in BLOCKSTATES.glob("*.json"))
    item_ids = sorted(p.stem for p in ITEMS.glob("*.json"))
    if not block_ids:
        print(f"no blockstates under {BLOCKSTATES}; build the 1.20.1 node first")
        return 1
    if not item_ids:
        print(f"no item definitions under {ITEMS}; build the 1.20.1 node first")
        return 1

    if OUT.exists():
        shutil.rmtree(OUT)
    structures = OUT / "data" / NS / "structures"
    structures.mkdir(parents=True)

    by_category: dict[str, list[str]] = {}
    for block_id in block_ids:
        by_category.setdefault(category(block_id), []).append("hbm:" + block_id)

    lines = ["# HBM's NTM New Times showcase", ""]
    sizes = {}
    for name, ids in sorted(by_category.items()):
        size = write_block_structure(structures / f"showcase_{name}.nbt", ids)
        sizes[f"showcase_{name}"] = size
        lines.append(f"- `showcase_{name}`: {len(ids)} blocks, size {size[0]}x{size[1]}x{size[2]}")
    size = write_block_structure(structures / "showcase_blocks.nbt", ["hbm:" + b for b in block_ids])
    sizes["showcase_blocks"] = size
    lines.append(f"- `showcase_blocks`: {len(block_ids)} blocks, size {size[0]}x{size[1]}x{size[2]}")

    item_size, chunks = write_item_structure(structures / "showcase_items.nbt", item_ids)
    lines.append(f"- `showcase_items`: {len(item_ids)} items in {len(chunks)} chests, "
                 f"size {item_size[0]}x{item_size[1]}x{item_size[2]}")

    (OUT / "pack.mcmeta").write_text(json.dumps({
        "pack": {
            "pack_format": 15,
            "description": "HBM's NTM New Times showcase structures (1.20.1)",
        }
    }, indent=2) + "\n", encoding="utf-8")

    index = ["# Chest index (chests are two blocks apart, row-major from the structure origin)", ""]
    for i, chunk in enumerate(chunks):
        index.append(f"## chest {i}: {len(chunk)} items")
        index.extend(f"- {item}" for item in chunk)
        index.append("")
    (OUT / "items-index.txt").write_text("\n".join(index), encoding="utf-8")

    readme = """# HBM's NTM New Times — showcase structures

Datapack for Minecraft 1.20.1. It turns any world into a stand with every block and every item
of the mod. Nothing here changes world generation or recipes.

## Install

1. Copy the `hbmnt-showcase-datapack` folder (or the zip) into `<world>/datapacks/`.
2. Restart the world or run `/reload`.
3. Fly to a free area and place the structures:

```
/place template hbmnt:showcase_blocks   ~ ~ ~
/place template hbmnt:showcase_machines ~ ~ ~
/place template hbmnt:showcase_items    ~ ~ ~
```

`/place template` is the command for a datapack's `structures/*.nbt`; `/place structure` places a
worldgen structure feature and will not find these.

`showcase_blocks` is every block in one grid. The category structures split it up:
`showcase_machines`, `showcase_reactors`, `showcase_bombs`, `showcase_world`, `showcase_decor`,
`showcase_misc`. `showcase_items` is 175 chests, 27 items each; `items-index.txt` lists every
chest's contents.

## Layout

- Blocks sit on a grass platform, one block per cell, two blocks apart. Walk between them.
- Some blocks need a neighbour to stay (doors, beds, tall plants): only the lower half is placed,
  exactly as a structure block would. Falling blocks stay on the platform.
- Chests sit on a stone platform, two blocks apart, so they never merge into double chests.

## Regenerate

The ids come from the built 1.20.1 resources:

```
./gradlew :1.20.1-fabric:processResources
python tools/pack/showcase_pack.py
```
"""
    (OUT / "README.md").write_text(readme, encoding="utf-8")

    archive = REPO / "dist" / "hbmnt-showcase-datapack.zip"
    if archive.exists():
        archive.unlink()
    shutil.make_archive(str(archive.with_suffix("")), "zip", root_dir=OUT.parent, base_dir=OUT.name)
    print("\n".join(lines))
    print(f"\nwrote {OUT}")
    print(f"wrote {archive}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
