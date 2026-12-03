# Аудит 1:1 против 1.7.10 X5894

Цель — HBM's Nuclear Tech Mod 1.7.10, тег **1.0.27_X5894** (эталон:
`reference/ntm-1.7.10-official`, сейчас переключён на этот тег). База порта — NTM Continuum,
узел `1.20.1-fabric`.

> Важно: в начале аудита эталонный репозиторий стоял на X5687. Все отчёты ниже пересчитаны
> после `git checkout 1.0.27_X5894`; расхождения вида «advanced alloy → cdalloy», «singularity
> ещё есть» были артефактом неверной базы.

## Чем сравниваем

1. **ID реестра** (`registry-registered.md`): из исходников 1.7 берутся поля, реально попавшие в
   `GameRegistry.registerBlock/registerItem` (`setBlockName`/`setUnlocalizedName` даёт id), и
   сравниваются с id порта из вывода Dejson (`assets/hbm/blockstates`, `assets/hbm/items`).
2. **Объяснение расхождений** (`id-map.md`): для каждого id без тёзки в порте ищется
   `flattened` (порт развернул метаданные 1.7 в `<id>_*`), `named` (то же имя под другим id),
   `source` (строка встречается в коде порта) или `unexplained`.
3. Скрипты: `tools/audit/registered_ids_vs_1710.py`, `id_map_vs_1710.py`,
   `content_names_vs_1710.py`.

## Результат

| | 1.7 X5894 | порт | тот же id | переименовано | без тёзки |
|---|---|---|---|---|---|
| блоки | 981 | 1270 | 901 | 35 | 45 |
| предметы | 1642 | 4707 | 1501 | 58 | 83 |

Разница в количестве — не пропажи, а разворачивание метаданных 1.7 в отдельные id 1.20:
106 позиций попали в `flattened`, 38 — в `named`, 15 — в `source`. Остальные 57
`unexplained` — почти все **безымянные legacy-регистрации 1.7** (`chlorine1..8`, `cloud1..8`,
`orange1..8`, `pc1..8`, `page_of_`, `structure_*`, `event_tester`, `obj_tester`,
`concrete_liquid` — в 1.7 `registerBlock` закомментирован), у которых нет даже lang-записи.

## Осознанные отклонения порта (не пропуски контента)

| 1.7 | порт | почему |
|---|---|---|
| `ore_copper`, `block_copper` | ванильные `copper_ore`, `copper_block` | в 1.20 есть медь; 1.7-структуры ремапятся в `LegacyStructurePalette` |
| `machine_boiler` | `heat_boiler` | id освобождён под legacy `machine_boiler_off` |
| `pump_electric/steam` | `machine_pump_electric/steam` | единая схема имён машин |
| `rbmk_rod*` | `rbmk_fuel_rod*` | единая схема имён RBMK |
| `ore_cinnebar` | `ore_cinnabar` | исправлена опечатка 1.7 (в структурах — ремап) |
| `machine_converter_he_rf/rf_he` | конверсия HE↔FE в кабельной сети | в 1.7 это были блоки; порт конвертирует на уровне сети (`config/MachineConfig`, 5 HE : 1 FE) |
| `rtty_card`, `oc_cable_paintable` | нет | это OpenComputers-интеграция; на 1.20.1 Fabric OC нет, периферия отдаётся CC: Tweaked |
| `fusion_shield_*` | нет | в 1.7 помечены `@Deprecated` (переделка термояда) |
| `explosive_lenses`, `early_explosive_lenses` | `man_explosive8`, `gadget_explosive8` | id по текстуре 1.7 |

## Что осталось проверить

- Поведение, а не только наличие: константы машин, скорости, расход, радиация, рецепты.
- Полнота `flattened`-семейств (что каждый подтип 1.7 существует в порте).
- Соответствие NBT/структур/конфигов.
