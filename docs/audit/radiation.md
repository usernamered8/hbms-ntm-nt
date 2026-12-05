# Radiation vs 1.7.10 X5894

Covers the chunk radiation engine, exposure/contamination, hazmat resistance, ambient radiation,
mob transformation, radiation fog, world decay and the `13_radiation` / `14_hazard` config.

Reference: `reference/ntm-1.7.10-official` at `1.0.27_X5894`; port: `src/main/java/com/hbm`
(this tree, node `1.20.1-fabric`).

## The one deliberate engine substitution

1.7 X5894 ships five `ChunkRadiationHandler` implementations, but only one is live:

| 1.7 class | status in X5894 |
| --- | --- |
| `ChunkRadiationHandlerSimple` | **the default** — `ChunkRadiationManager.proxy = new ChunkRadiationHandlerSimple()` |
| `ChunkRadiationHandlerNT` | dead code, never instantiated |
| `ChunkRadiationHandler3D` | dead code, never instantiated |
| `ChunkRadiationHandlerPRISM` | only when `RADIATION_99_enablePRISM=true`; the key defaults `false` |
| `ChunkRadiationHandlerBlank` | dead code |

The port runs **`RadiationSystemNT`**, the pocket/3D engine of 1.12.2 Continuum, behind the same
`ChunkRadiationManager.proxy` facade (`getRadiation` / `setRadiation` / `incrementRad` /
`decrementRad` / `clearSystem`). This is the one place where an exact 1:1 engine port was not the
chosen route: the user rule is that `RadiationSystemNT` is the port's radiation engine, and PRISM is
not ported. The engine is therefore documented as an intentional deviation; everything that touches
the player and the world around the engine is held to 1.7 X5894 and is listed below.

Consequence in one sentence: 1.7 stores one float per chunk and spreads it to the 8 neighbouring
chunks; the port stores one double per sealed 16³ pocket, diffuses between pockets and decays with a
half-life. Exposure is read at the entity's block, not at its chunk.

## 1.7 Simple: the reference behaviour

`ChunkRadiationHandlerSimple` (read from source, not from memory):

- **Storage**: `Map<ChunkCoordIntPair, Float>` per world, clamped `[0, 100000]` on read and write;
  persisted as the float `hfr_simple_radiation` in each chunk's NBT.
- **Cadence**: `ChunkRadiationManager.updateSystem` runs the spread/decay every **20 server ticks**
  (`eggTimer >= 20`), and calls `handleWorldDestruction` **every server tick** while
  `worldRadEffects` is on.
- **Spread/decay**, per second, for every chunk with a non-zero value:
  - shares `0.6` to itself, `0.075` to each of the 4 edge neighbours, `0.025` to each of the 4
    diagonal neighbours;
  - for a neighbour that already existed in the snapshot:
    `clamp(0, (existing + value*percent) * 0.99 - 0.05, 100000)`;
  - for a neighbour that did not exist: `value*percent` (no decay on the first hand-over);
  - the source values come from a snapshot, but the writes go into the live map: a cell that
    receives from several sources is decayed once per hand-over (so up to nine times a second),
    and later sources see earlier writes. The port decays each pocket exactly once per step.
- **No block resistance**: any block, including bedrock, is just part of the chunk's single value.
- **Fog**: inside the same 9-neighbour loop, if the written value is `> fogRad` and
  `1 in fogCh`, spawn one `radFog` particle at a random column of the **source** chunk, at
  `height + rand(5)`.
- **World destruction** (every tick): up to 5 random chunks from the radiated map, 10 attempts each;
  per attempt, all 16×16 columns are sampled 1-in-3 at `y = height - rand(2)` (so the top block or
  the one below). Applies only when the chunk value is `≥ 10`: grass → `waste_earth`,
  tallgrass → air, leaves (not `waste_leaves`) → `waste_leaves` 6/7 else air.
- **Load/unload**: chunk load reads the NBT float, chunk save writes it; world unload drops the map.
  (`receiveChunkUnload` removes by the `Chunk` object instead of its coordinate pair, so the entry
  is not actually dropped in 1.7 — a latent 1.7 bug, not reproduced as a feature.)

## Port engine: `RadiationSystemNT`

Constants derived from `RadiationConfig`:

```
dT          = radTickRate / 20                     // radTickRate = 1 → 0.05 s
retention   = 0.5 ^ (dT / radHalfLifeSeconds)      // 0.5 ^ (0.05 / 120) ≈ 0.999711 per step
diffusionDt = radDiffusivity * dT                   // 10 * 0.05 = 0.5
```

- **Pockets**: each 16³ section is flood-filled into maximal non-wall regions. Walls are
  `IRadResistantBlock`s (and the `hbm:radiation_resistant` block tag, which ships empty) — see
  `RadiationWalls`. A pocket holds one density (RAD/s); a walled room is a separate pocket, so
  sealing is binary, like 1.12.2 and unlike `Simple`.
- **Exchange** between two pockets across a section face uses the analytic 2-node solution
  (`exchangeFace`):

```
e     = exp(-(area / distSum) * (1/vA + 1/vB) * diffusionDt)
rStar = (rA/vB + rB/vA) / (1/vA + 1/vB)      // mass-weighted equilibrium
rA'   = rStar + (rA - rStar) * e
rB'   = rStar + (rB - rStar) * e
```

  `area` is the number of open block-face pairs on the shared face, `vA`/`vB` the pocket volumes,
  `distSum` both pockets' centre-of-mass distances to that face. A full section against a full
  section gives `area=256`, `distSum=16`, `v=4096`, i.e. `e = exp(-diffusionDt/128)` — the fork's
  `UU_E`. Pocket pairs are visited sequentially in face-scan order with fresh densities
  (Gauss-Seidel, as the fork). Every step permutes the three axes by `epoch % 6` and flips the
  horizontal/vertical pass order by `epoch & 1/2/4`, so no axis is systematically favoured.
- **Decay**: every step multiplies each density by `retention` and drops values below `1e-5`.
  On a decay step, a pocket with `d ≥ 5.0` and `worldRadEffects` has a `1 in 100` roll to be queued
  for surface destruction.
- **Clamp**: `[0, Double.MAX_VALUE/2]`, NaN → 0 (the fork's `sanitize`).
- **Tick**: `RadiationSystemNT.tickServer` runs each server tick but the simulation is gated by
  `(ticks + 17) % radTickRate == 0`; with `radTickRate=1` that is every tick. The destruction
  queue is drained **every** tick before that gate, matching the 1.7 split (simulation once a
  second, destruction every tick).
- **Persistence**: per-chunk sidecar `hbm_radiation` (dimension sub-folder), a versioned byte
  payload of the per-section pocket densities (`RadiationPayload`, version 1). Unparseable payloads
  are treated as absent. The fork's legacy world blob `RadiationSavedData` is still drained on first
  load; nothing writes it afterwards.
- **Facade**: `ChunkRadiationManager.proxy` delegates to the engine, so all call sites ported from
  1.7 (machines, bombs, hazards, drills) read unchanged.

### Engine comparison

| surface | 1.7 X5894 (Simple) | port (NT) | status |
| --- | --- | --- | --- |
| storage | one float per chunk | one double per 16³ pocket | deviation (finer) |
| resistance / sealing | none; blocks do not shield | `IRadResistantBlock` + empty block tag | deviation (1.12.2 model) |
| spread | 9-chunk stencil 0.6/0.075/0.025 | mass-conserving face exchange | deviation |
| decay | `(x + incoming)*0.99 - 0.05` per hand-over | `x * 0.5^(dt/120)` per step | deviation |
| tick | simulation 1 s, destruction 1 tick | simulation 1 tick (rate-gated), destruction 1 tick | deviation in cadence |
| clamp | `[0, 100000]` | `[0, 1.7e308]` | deviation |
| fog trigger | 9 rolls per radiated chunk/second, `> fogRad`, `1/fogCh` | 9 rolls per live chunk/second whose max pocket `> fogRad`, `1/fogCh` | same knobs, read-only |
| destruction input | any chunk `≥ worldRadThreshold` (hardcoded 10) | pockets `≥ 5` queued 1/100 per decay step | deviation |
| destruction budget | 5 chunks × 10 attempts × 256 columns/tick | up to `worldRad` (10) pockets/tick × 4096 samples 1-in-3 | deviation |
| destruction transforms | grass/tallgrass/leaves | same + double plants + `hbm:radiation_decay` data map | same defaults |
| surface Y | `height - rand(2)` | `MOTION_BLOCKING topY - 1 .. topY` | equivalent band |
| nether floor | `hellRad` under chunk value | `hellRad` under pocket value | same |
| persistence key | chunk NBT `hfr_simple_radiation` | sidecar `hbm_radiation` v1 + legacy drain | deviation |
| exposure sampling | per chunk | per block (pocket) | deviation |
| worldRadThreshold | written but never read | written, documented as unused | same (dead in both) |

The block-decay transforms are shared, not duplicated: `RadiationWorldHandler.decayBlock` applies
1.7's grass → `waste_earth`, tallgrass → air, leaves → `waste_leaves` 6/7 else air, and additionally
the fork's double-plant handling and the `hbm:radiation_decay` data map (empty by default). The
surface band is the 1.7 `height - rand(2)` range expressed with the nearest modern heightmap.

## `13_radiation` and `14_hazard` config

`RadiationConfig.loadFromConfig` writes 1.7's keys with 1.7's defaults; the independent check is
`docs/audit/config.md` (0 different defaults).

| 1.7 key | port field | effect |
| --- | --- | --- |
| `FOG_00_threshold` | `fogRad` = 100 | fog threshold |
| `FOG_01_threshold` | `fogCh` = 20 | 1-in-N fog roll |
| `AMBIENT_00_nether` | `hellRad` = 0.1 | nether RAD/s floor |
| `RADWORLD_00_toggle` | `worldRadEffects` = true | world decay on/off |
| `RADWORLD_01_amount` | `worldRad` = 10 | port: pockets drained per tick |
| `RADWORLD_02_minimum` | `worldRadThreshold` = 20 | written for compatibility; unused by both engines |
| `RADWORLD_03_regrow` | `TerrainConfig.cleanupDeadDirt` = false | dead grass/mycelium → dirt |
| `RADIATION_00_enableContamination` | `enableContamination` = true | player contamination and sickness |
| `RADIATION_01_enableChunkRads` | `enableChunkRads` = true | gates the chunk engine tick |
| `RADIATION_99_enablePRISM` | — | **not written**: PRISM is not ported; the engine stays NT |
| `HAZ_00..06` | `disableAsbestos/Coal/Hot/Explosive/Hydro/Blinding/Fibrosis` | hazard switches; `HAZ_06` is written by 1.7 and read by nothing (same in the port) |

Port-side constants with no 1.7 key (documented in the class Javadoc): `radTickRate=1`,
`radHalfLifeSeconds=120`, `radDiffusivity=10`, `hazardRate=5`, `itemHazardDropTickRate=2`,
`enableContaminationOnGround=false`, `neutronActivation=false`. `GeneralConfig.enableRads`
(1.12.2's master switch) additionally gates the engine tick; it defaults `true`, so it changes
nothing unless an old config disables it.

`worldRad` is reused as the port's per-tick pocket budget (the 1.7 key meant "block operations per
tick"); its default 10 keeps the same order of magnitude.

## Exposure and contamination (`ContaminationUtil`)

Matched 1:1:

- `contaminate`: creative players are protected for every type except `NONE` and `DIGAMMA2` (the
  Spear reaches creative); players younger than 200 ticks are ignored; `FARADAY`, `HAZMAT`,
  `HAZMAT2`, `DIGAMMA`, `DIGAMMA2` gates use the same full-set checks; radiation and neutron doses
  go through `calculateRadiationMod` unless `RAD_BYPASS`; digamma goes straight to
  `incrementDigamma`; radiation also accumulates `radEnv` for the Geiger/diagnostic readout.
- `getRads`: non-living → 0, then the **full** `isRadImmune` check (mutation potion, tag/class,
  `IRadiationImmune`), then the stored value. This was re-aligned to 1.7 in this audit; the previous
  port skipped the immunity check here.
- `isRadImmune`: mutation potion first, then `hbm:radiation_immune` (1.7's class list expressed as
  entity ids) and the `IRadiationImmune` class contract. The port adds `zombie_horse`,
  `skeleton_horse` and `armor_stand` (port-only ids; 1.7 had no such entity types in the list) and
  the optional `bogged` / `parched` on newer versions. `hbm:entity_elder_one` covers
  `EntityQuackos`; `hbm:entity_mob_nuclear_creeper` covers the nuclear creeper. Ocelot and cat are
  both listed because 1.20 split the type.
- Sickness: `handleRadiationEffect` skips creative **and spectator**, caps at 2500 RAD, and uses
  the 1.7 thresholds/rolls (1000 → 1000 damage and reset, 800/600/400/200 effect bands, 200–400
  grants the poison advancement). Transformations are read before the 200 cut-off, as 1.7 does.
- FX: blood/normal vomit windows 600/1200 ticks, hunger + sound on tick 1, redstone sweat above 900,
  skipped in creative/spectator.
- Chunk exposure: `isRadImmune` → 0; read engine value at the block, apply `hellRad` floor in the
  nether, then `contaminate(..., RADIATION, CREATIVE, rad / 20F)` every tick — i.e. 1 RAD/s is
  1 RAD/s, exactly 1.7's `/20F`.
- Crater biomes: `craterBiomeOuterRad=0.5`, `craterBiomeRad=5`, `craterBiomeInnerRad=25`,
  `craterBiomeWaterMult=5`, applied as `radiation/20` per tick when wet. The `hbm:ambient_radiation`
  data maps ship empty and reproduce the config path (`rad_data_defaults_equal_17`).

Port-only additions (all from 1.12.2 or the loader layer, none change HBM gameplay):

- `Protection.Source` gate (`Protection.mayHarm`) before every contamination/applied hazard, for
  the shared protection-region API. HBM registers no region, so it is a no-op on plain HBM.
- `HazardType.MONOXIDE` (1.12.2 carbon-monoxide damage) and the `NEUTRON` hazard/neutron system
  (1.12.2 neutron activation, off by default).
- Spectator early-outs (1.7 has no spectator).
- `HbmEvents.ENTITY_IRRADIATED` observation hook (read-only).
- `RAD_IMMUNE` hook for addons (HBM registers none).

Fixed to 1.7 in this audit (previously drifted to 1.12.2):

- `printDiagnosticData`: two decimals, plain `" " + value`, red values, the `digamma.playerRes`
  line printed as blue `N/A` under the light-purple line, dark-purple title. The
  `digamma.playerRes` lang key now exists in the 9 languages that had it in 1.7; `fr` stays
  without it, as 1.7's `fr_FR` does.
- `HbmLivingProps.setDigamma` / `incrementDigamma`: a duck carries no digamma (1.7 zeroes it for
  `EntityDuck`).

## Hazmat resistance (`HazmatRegistry` / `ArmorDataMaps`)

1.7's `HazmatRegistry.initDefault` is transliterated into
`src/recipes/.../data/RadiationResistanceSource.java` and applied as
`ArmorDataMaps.RADIATION_RESISTANCE`; the generated `hbmRadResist.json` is an override layer, not a
second source. Coefficients match: iron/gold `0.0225`, steel/titanium `0.045`, alloy `0.07`,
cobalt `0.125`, hazmat `0.6/1.0/2.0`, PAA `1.7`, liquidator `2.4`, security `0.825`, starmetal
`1.0`, CMB `1.3`, schrabidium `3.0`, euphemium `10`, jackt `0.1`, gas mask `0.07`, M65 `0.095`;
external sets `t51 1`, steamsuit/AJR/AJRO `1.3`, RPA `2`, NCRPA `1.7`, BJ `1` (+ jetpack), envsuit
`1`, HEV `2.3`, FAU `4`, DNS `5`, taurun `0.125`, trenchmaster `1`; Rad-X `+0.2`; Pu_238 `+0.4`.
A full set's value is split by slot (helmet `.2`, chest `.4`, legs `.3`, boots `.1`), and worn
pieces sum; resistance is `10^-sum`.

`getResistance(LivingEntity)` in the port sums armour only for `Player` (1.7 took an
`EntityPlayer`), so for non-players the armour part is 0 and the Pu_238/Rad-X bonuses still apply —
equal to 1.7's `calculateRadiationMod` returning `1` for non-players.

`calculateRadiationMod` uses 1.7's `10^-resistance`, and `HazmatRegistry` (the `.json` override)
still parses 1.7's file shape.

## Ambient radiation, transformations, fog

- Ambient: the crater biome keys above are the only shipped source; `hbm:ambient_radiation` biome
  and dimension maps exist for addons and ship empty, matching `rad_data_defaults_equal_17`.
- Nether: `hellRad` floor is applied in the exposure path (see above), exactly where 1.7's
  `handleRadiationFX` applies it (`rad < hellRad` → `hellRad`).
- Transformations (`RadiationTransformationSource`, 1.7 `handleRadiationEffect`):

  | entity | threshold | chance | result | fallback |
  | --- | --- | --- | --- | --- |
  | creeper | 200 | 1/3 | `hbm:entity_mob_nuclear_creeper` | 100 damage |
  | cow | 50 | 1/1 | `minecraft:mooshroom` | — |
  | villager | 500 | 1/1 | `minecraft:zombie` (1.7 spawns a plain zombie) | — |
  | `hbm:entity_fucc_a_ducc` | 200 | 1/1 | `hbm:entity_elder_one` | — |

  1.7 matched cow/villager by subclass; the port matches by entity type, which is the same set on
  1.20.1.
- Fog: `RadiationFog` rolls once a second over live chunks whose highest pocket exceeds `fogRad`,
  nine `1 in fogCh` rolls per chunk, placing the particle above the surface; it reads the engine and
  never writes it. The 1.7 quirk of using the source chunk's column is preserved (the roll target
  is the chunk being iterated).

## Hazard rate and the ×5 compensation

1.7 applied carried-item hazards **every tick** (`HazardSystem.updatePlayerInventory` in the
player tick). The port scans every `hazardRate` (5) ticks and multiplies the dose-like effects by
`hazardRate` so the total per second is unchanged:

- radiation: `rad * hazardRate` after the `/20`, reacher and 528 formulas;
- asbestos: `min(level,10) * hazardRate` (and the gas-mask filter damage `level * hazardRate`);
- coal dust: `min(level*count,10) * hazardRate`, filter damage `level * hazardRate` (the 1-in-(65-count)
  chance is per application, so the expected filter wear still matches);
- digamma: `(level/20) * hazardRate`;
- hot: **not** multiplied — 1.7's value is a burn duration in seconds, not a per-tick dose; the
  comment records that multiplying it made a nugget burn 5× longer;
- blinding: duration padded by `hazardRate`, not multiplied (again a duration);
- toxic: 110-tick potion durations, filter damage `hazardRate`; the poison roll is per application,
  so it is 5× rarer but the 110-tick durations keep the state continuous.

This is a port scheduling difference, not a balance change; `Hazard17GameTests` and
`LegacyGapGameTests` pin the arithmetic.

## Tests

Registered coverage (names are the GameTest ids):

- `RadiationDataGameTests` — 5: `rad_data_defaults_equal_17` (transformations, claddings, immune
  tag, empty block tag, empty ambient maps, crater config), `rad_data_transformation_override`,
  `rad_data_ambient_override`, `rad_data_armor_override`, `rad_data_block_changes`.
- `RadiationPersistenceGameTests` — 8: payload round-trip/rejection, untouched-chunk round-trip,
  lead/concrete/glass/pillar boxes and the closed fire door holding their pocket.
- `RadiationMachineGameTests` — 4: `mini_rtg_generation`, `rad_sensor_ladders`,
  `rad_gen_layout_ports_fuel`, `rad_gen_menu`.
- Plus `GeigerCounterGameTests` (6), `EnvironmentGameTests.environment_living_tick_and_radiation`,
  `Fix7GameTests.fix7_radiation_transforms`, and the hazard arithmetic tests.

The three box tests (`radiation_lead_box_holds`, `radiation_concrete_box_holds`,
`radiation_pillar_box_holds`, `radiation_glass_box_rebuilds`, `radiation_fire_door_seals_closed`)
pin the engine deviation: under 1.7 Simple a sealed lead box would still share its chunk value with
the outside. They exist because the port's engine treats walls as walls.

## Deviation summary

1. **Engine**: `RadiationSystemNT` (1.12.2 pocket model) instead of 1.7's
   `ChunkRadiationHandlerSimple`. User rule; PRISM deliberately not ported.
2. **Shielding**: pockets can be sealed; 1.7 Simple had no block resistance at all.
3. **Granularity and exposure**: per-block pocket density, not per-chunk.
4. **Decay/spread constants**: half-life 120 s and diffusivity 10, not `0.99 / -0.05` and the
   0.6/0.075/0.025 stencil.
5. **Destruction**: seeded by ≥5 RAD pockets and a 1-in-100 roll, budgeted by `worldRad` pockets
   per tick; 1.7 rolled 5 chunks × 10 × 256 every tick at ≥10.
6. **Persistence format**: sidecar `hbm_radiation` v1 instead of the chunk NBT float
   `hfr_simple_radiation`. A 1.7 world's chunk radiation is not imported.
7. **Port-only plumbing**: `Protection`, `MONOXIDE`, `NEUTRON`, spectator handling, `HbmEvents`,
   `RAD_IMMUNE`, the empty `hbm:radiation_resistant` tag and its six implementors, extra immune
   ids, and the `hbm:radiation_decay` data map (empty).

Everything else in this document — config keys and defaults, contamination rules, immunity list,
hazmat coefficients, ambient radiation, transformations, nether floor, fog knobs, sickness bands
and hazard-rate arithmetic — is matched to X5894.
