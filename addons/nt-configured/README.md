# HBM's NTM NT:Configured

Applies `hbm.cfg` overrides from `config/hbmnt-configured.json`, outside the mod's own config file.
The addon reads the file in Fabric's `preLaunch` phase, before HBM reads `hbm.cfg`; HBM never writes
the values back, so removing the addon restores the file's own settings.

Verified live in 1.20.1 Fabric: with `1.20_enableGuns=false` in this file, a real gun ignored both
reload (`R` consumed no rounds) and fire (the target's health did not change), while `hbm.cfg` still
said `true`.

## File

The first launch writes an empty template:

```json
{
  "overrides": [
    { "category": "13_radiation", "key": "RADIATION_2_dropChance", "value": 0.5 },
    { "category": "01_general", "key": "1.94_mobSetBonuses", "value": true }
  ]
}
```

- `category` and `key` are exactly the strings in `hbm.cfg` (`01_general`, `13_radiation`, ...).
- `value` may be a boolean, a number, a string or an array.
- `type` is optional: `boolean`, `int`, `double`, `string`, `int[]`, `string[]`. It is inferred
  from the JSON value when omitted; an array of whole numbers is `int[]`, mixed/string arrays need
  `"type": "string[]"`.

A wrong category/key is ignored with a warning in `logs/latest.log`; it never crashes the game.
