# HBM's NTM NT:EMC

Gives HBM items an EMC value. Rare and collectible ids are excluded.

## What it does

1. After the item registry fills, the addon walks every `hbm:` item.
2. It skips ids matching the blacklist (secrets, holotapes, coins, plushies, achievement icons,
   technical/test items, ...).
3. It computes a starting value from the id — dust/powder 16, nugget 7, ingot/plate/billet/wire/
   circuit/part 128, crystal 256, block/ore 1024, machine 2048, everything else 64 — and applies
   per-id overrides from the config.
4. It writes the full table to `config/hbmnt-emc/values.json`.
5. If ProjectE is installed, it registers every value through ProjectE's public EMC API. If not,
   the JSON is still written for pack authors and other EMC mods.

ProjectE is reached reflectively, so this addon has no hard ProjectE dependency and loads fine
without it. On a Fabric 1.20.1 instance without a ProjectE port, only step 4 happens.

## Config

`config/hbmnt-emc.json`:

```json
{
  "default": 64,
  "blacklist": ["hbm:secret_*", "hbm:holotape_*", "hbm:coin_*"],
  "overrides": { "hbm:ingot_uranium": 2048 }
}
```

- `default` — value for ids the heuristics do not recognise.
- `blacklist` — glob patterns (`*`, `?`); matched ids get no EMC.
- `overrides` — exact id to value map, wins over the heuristics.

Delete `config/hbmnt-emc/values.json` and restart to regenerate it after editing the config.

## Balance note

The heuristic is a starting point so the pack works out of the box, not a claim that the numbers
match ProjectE's usual material economy. Edit `overrides` for a server economy; the base mod's
recipes are unchanged.
