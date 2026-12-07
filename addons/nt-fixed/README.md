# HBM's NTM NT:Fixed

Bug fixes that the 1:1 port keeps out of the base mod.

## Current fixes

1. **Final-armour resistances.** Builds before 1.0.8 never call
   `ModArmorSetBItems.registerResistances()` / `ModArmorSetItems.registerResistances()`, so the
   Fabulous Hat's damage floor/cancellation and No.9's handler silently do nothing. The addon calls
   them after the registries fill, but only when the installed HBM is older than 1.0.8; on newer
   builds the core already does it and a second registration would apply the effects twice.
2. **Readable names for raw-key items.** `hbm:memory` shipped as the literal key `item.null.name`
   in 1.7 and the port keeps that 1:1. The addon overrides it to *MO8 Memory Card* (en_us) and
   *Карта памяти MO8* (ru_ru). This is a resource override; no code runs for it.

## Config

`config/hbmnt-fixed.json`:

```json
{ "repairDamageResistances": true }
```

Set it to `false` to leave older HBM builds untouched. The base mod is never modified on disk.
