# HBM's NTM New Times

**HBM's NTM New Times** is a port of **HBM's Nuclear Tech Mod 1.7.10 (X5894)** to **Minecraft 1.20.1 Fabric**, built on NTM Continuum.

The displayed name is new; the mod id is still `hbm`. Every registry id, recipe, NBT key, config key and saved world is unchanged, so worlds, builds and addons made for Continuum 1.20.1 keep working.

## What is inside

The port follows the 1.7.10 X5894 reference, not the later 1.12.2 branch:

- ores, oil geology, meteors, dungeons and structures;
- machines, multiblocks, power grids, logistics, processing, RBMK, ZIRNOX, WATZ, DFC;
- nuclear bombs, missiles, satellites, turrets, guns and armour;
- radiation, pollution, protection, effects and sounds;
- recipes, loot, advancements and `hbm.cfg` with the same keys and values.

Deliberate deviations (vanilla copper, a few renamed machine ids, the `RadiationSystemNT` engine) are listed in [`docs/audit/`](https://github.com/usernamered8/hbms-ntm-nt/tree/main/docs/audit).

## Install

1. Install **Fabric Loader 0.20.1+** for Minecraft **1.20.1**.
2. Put in `mods/`:
   - `hbm-fabric-<version>+1.20.1.jar` (from this page);
   - **[Fabric API](https://modrinth.com/mod/fabric-api)**;
   - **Golem Core** — required library, take `golemcore-fabric-1.0.8+1.20.1.jar` from the [Golem Core releases page](https://github.com/Warfactory-Official/Golem-Core/releases);
   - **GemRender** — machine rendering, take `gemrender-0.1.25+1.20.1-fabric.jar` from the [GemRender releases page](https://github.com/Warfactory-Official/GemRender/releases). It has no Modrinth page yet; the GitHub release is the official download.
3. With **Sodium**, also add **[Indium](https://modrinth.com/mod/indium)**: without it cables, poles, barrels and painted blocks can be invisible.

The server needs the same mods as the client, minus client-only rendering mods. If a listed version is superseded, open the same releases page and take the newest `+1.20.1` jar.

## Optional addons

- **NT:Fixed** — fixes the port deliberately keeps out of the base mod (the final-armour resistances before 1.0.8, raw item keys).
- **NT:EMC** — an EMC value for every item except rare and collectible ids; works with ProjectE when it is installed.
- **NT:Configured** — keeps `hbm.cfg` overrides in one JSON file, outside the mod's own config.

## Showcase world and texture pack

The same release also ships:

- `hbmnt-showcase-datapack.zip` — every block and item on stands. Drop it in `<world>/datapacks/`, run `/reload`, then `/place template hbmnt:showcase_blocks ~ ~ ~`.
- `HBM-NTM-New-Times-Modern-template.zip` — the mod's own textures at their real paths and sizes, a starting point for repainting. Not a finished "Modern" pack.
- Three optional addon jars in the same GitHub release: **NT:Fixed**, **NT:EMC** and **NT:Configured**.

All of it is optional and is not needed to play.

## Dependencies

- **Required:** Fabric API, [Golem Core](https://github.com/Warfactory-Official/Golem-Core/releases) (library, not on Modrinth).
- **Recommended:** [GemRender](https://github.com/Warfactory-Official/GemRender/releases) (machine rendering, not on Modrinth), and [Indium](https://modrinth.com/mod/indium) when Sodium is installed.
- **Optional:** JEI, REI, EMI, CC: Tweaked, AE2, Pipez, KubeJS, Jade.

## Compatibility

- **Sodium + Indium** recommended. JEI, REI, EMI, CC: Tweaked, AE2, Pipez, KubeJS and Jade are optional.
- Worlds and addons made for Continuum 1.20.1 keep working: the ids did not change.

## Licence and credits

Code is **GPL-3.0**, a derivative work of HBM's Nuclear Tech Mod.

Credits: HbMinecraft and the HBM's Nuclear Tech Mod 1.7.10 team, NTM Community Edition, NTM Reloaded, NTM NEXT, NTM Continuum and Golem Core. Not affiliated with Mojang, Microsoft, HbMinecraft or the Continuum team.
