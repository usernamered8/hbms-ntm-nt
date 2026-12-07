# Addons for HBM's NTM New Times

Three optional Fabric 1.20.1 mods that sit beside the base jar. They never modify the base mod
on disk; each one is a normal separate jar with its own `fabric.mod.json`.

| Addon | What it does |
|---|---|
| [`nt-fixed`](nt-fixed/README.md) | Repairs the missing final-armour resistance registration on HBM builds before 1.0.8, and gives raw-key items readable names. |
| [`nt-emc`](nt-emc/README.md) | Gives every HBM item an EMC value, excluding rare/collectible ids; pushes the table to ProjectE when present and always writes `values.json`. |
| [`nt-configured`](nt-configured/README.md) | Keeps `hbm.cfg` overrides in `config/hbmnt-configured.json`, applied before HBM reads its config and never written back. |

## Build

The addons are a separate Gradle build so the Stonecutter tree stays untouched. They compile
against the already-built 1.20.1 node (named classes), then Loom remaps each jar.

```bash
# once, from the repository root
./gradlew :1.20.1-fabric:compileJava

# every addon
./gradlew -p addons build

# one addon
./gradlew -p addons :nt-emc:build
```

Jars land in `addons/<name>/build/libs/`:

- `hbmnt-fixed-1.0.0.jar`
- `hbmnt-emc-1.0.0.jar`
- `hbmnt-configured-1.0.0.jar`

Loom also writes named-mapping copies to `addons/<name>/build/devlibs/` (`*-dev.jar`). Those are the
ones to drop into a Loom dev run's `runs/<node>/runs/client/mods/`; the harness mirrors that folder
into its own run. Production players get the `build/libs` jar.

## Requirements

- Minecraft 1.20.1, Fabric Loader 0.20.1+, Fabric API, Java 17.
- The base mod (`hbm` 1.0.0+) and Golem Core 1.0.0+.

## Notes

- ProjectE is optional. `nt-emc` reaches it reflectively; without ProjectE it only writes
  `config/hbmnt-emc/values.json`.
- `nt-fixed` is a no-op on 1.0.8+, where the base mod already registers the resistances. It is
  meant for older Continuum builds and for the one raw-key name fix.
- None of the addons changes registry ids, recipes or NBT of the base mod.
