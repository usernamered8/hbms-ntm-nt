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

## Проведённые аудиты

| Отчёт | Что сверено | Итог |
|---|---|---|
| `registry-registered.md`, `id-map.md` | id блоков/предметов 1.7 против Dejson-вывода порта | 901/981 блоков и 1501/1642 предметов с тем же id; остальное — развёрнутые метаданные или объяснённые переименования |
| `fluids.md` | жидкости 1.7 против `FluidType` порта | 157/157 |
| `config.md` | ключи и значения `HBMConfig` 1.7 | 343 ключа, 0 расхождений значений; 33 отсутствующих — с обоснованием |
| `machines.md` | машинный конфиг 1.7 | 28 машин, 0 расхождений ключей/значений |
| `hazards.md` | `HazardRegistry.registerItems` и ore-фреймы `OreDictManager` 1.7 | предметы: 380 регистраций, 0 расхождений; ore-фреймы: 38/38, 0 расхождений |
| `recipes.md` | 53 класса рецептов 1.7 против data-driven таблиц порта (места регистрации + развёрнутые JSON-строки) | 34 таблицы совпали по местам регистрации; 19 отличий объяснены (хелперы веток/автогена/циклов, port-only raw-руды); 0 unresolved |
| `radiation.md` | движок радиации, `ContaminationUtil`, `HazmatRegistry`, ambient/трансформации, туман, распад мира, ключи `13_radiation`/`14_hazard` | конфиг/загрязнение/иммунитет/коэффициенты/трансформации/ад — 1:1; движок `RadiationSystemNT` — осознанная замена `ChunkRadiationHandlerSimple` (см. отклонения) |
| `nbt.md` | ключи `writeToNBT`/`readFromNBT` 1.7 против `saveData`/`loadData` порта, с учётом наследования, переименований классов, слитых инвентарей и хелперов (`tank`/`Mats`/`SavedIds`/`pipeline`) | 319 классов сопоставлено; 90 отличий ключей объяснены; 11 классов 1.7 без пары объяснены; **0 необъяснённых потерь** |
| `structures.md` | структуры 1.7: `StructureManager`, `NTMWorldGenerator`, `StructureConfig`, `.nbt`-файлы, спавн-условия, пулы метеоритного подземелья и определения сборки мультиблоков (`ConstructionHandler`) | 84/84 `.nbt` байт-в-байт; 43 спавна и 9 пулов без расхождений; 6 определений сборки совпали (включая 484/160/280 блоков термояда); 0 необъяснённых |
| `loot.md` | 50 пулов 1.7 (`ItemPools*`) против `data/hbm/item_pool/*.json` порта, draw-сайты структур и `LootGenerator` | 50/50 пулов совпали построчно (порядок, min/max/weight, предметы, жидкости); 15/15 классов структур — те же пулы и количества; 14/14 loot-куч и 6/6 разбросов; 0 расхождений |
| `advancements.md` | 61 достижение 1.7 (`MainRegistry.load`), таблица `AchievementHandler`, `triggerAchievement`-сайты и переводы против `data/hbm/advancement/*.json` порта | 61/61 строк совпали по иконке/родителю/рамке/ключам; 24/24 строк `AchievementHandler` несут тот же набор предметов; 15/15 триггеров зарегистрированы и вызываются; 0 необъяснённых |
| `worldgen.md` | worldgen 1.7: конфиг `2.*`/`4.*`, жилы `HbmWorldGen`, глубинные залежи, bedrock-руда, поверхностные фичи, шумовые слои, подземелья против `ModBiomeModifiers`/`WorldgenKeys`/`LegacyDungeonDeclarations` и сгенерированных `worldgen/*` | 84 конфиг-ключа (63 привязаны, 21 мёртвый в самом 1.7, 0 расхождений значений); 41/42 жил совпали (медная руда сведена к ванильной); 81/81 фич configured и placed; 9/9 подземелий; 0 необъяснённых |
| `variants.md` | 1.7 `ItemEnumMulti`/`BlockEnumMulti`-семейства (метаданные 1.7) против развёрнутых id порта | 23+3 семейства, 312 подтипов, 0 пропавших id |
| `sounds.md` | `sounds.json` 1.7 (событие -> список ogg) против реестра порта, с нормализацией camelCase→snake_case и неймспейса | 345 событий, 0 потерянных (13 переименованы с тем же набором файлов); 0 расхождений volume/pitch/attenuation; все 507 ogg на месте |
| `textures.md` | декодированные RGBA-пиксели 1.7 против порта (пути 1.20 разошлись: `armor/*` → `entity/equipment/*`, руды пересажены на камень 1.20), плюс разрешение каждой ссылки blockstate→модель→текстура и item→модель→текстура | 6012 текстур 1.7 / 5825 порта: 4600 идентичны по тому же пути, 698 переехали, 26 руд перекомпонованы, 16 перерисованы, 2 изменён размер, 670 не отгружены — все 46 с живым id объяснены (39 OBJ-арт, 7 разбиты на варианты), 0 открытых; 1270 blockstates (3458 ссылок) и 4707 предметов (5781 ссылка) — 0 отсутствующих текстур |
| `live-check.md` | прогон в живом клиенте 1.20.1 Fabric: язык, иконки, экраны, модели в руке, звуки, небо, частицы, контейнеры, руды, worldgen-фичи, метеорит, ядерные бомбы, облако взрыва, а затем геймплейная волна (оружие, энергосети, переработка, логистика, RBMK, инструменты, космос, броня, аддоны и датапак) | 14 визуальных + 50 геймплейных сценариев PASS; найден и исправлен реальный дефект resistances; 3 дефекта самих сценариев; 3 отклонения от 1.7 задокументированы; серверные сценарии ещё не прогнаны |

## Осознанные отклонения порта (не пропуски контента)

| 1.7 | порт | почему |
|---|---|---|
| `ore_copper`, `block_copper`, `ingot_copper` | ванильные `copper_ore`, `copper_block`, `copper_ingot` | в 1.20 есть медь. Порт не заводит свою «промышленную медь» (`ingot_copper`) и её блок/руду: руда 1.7-структур ремапится в `LegacyStructurePalette`, дроп руды и пыль плавятся в `minecraft:copper_ingot`. Побочный эффект: у меди нет отдельного HBM-слитка, хотя 1.7 рисовал `items/ingot_copper.png` («Industrial Grade Copper Ingot»); крафты и теги (`c:ingots/copper`) закрывают это ванильным слитком. `docs/audit/id-map.md`: `vanilla` |
| `machine_boiler` | `heat_boiler` | id освобождён под legacy `machine_boiler_off` |
| `pump_electric/steam` | `machine_pump_electric/steam` | единая схема имён машин |
| `rbmk_rod*` | `rbmk_fuel_rod*` | единая схема имён RBMK |
| `ore_cinnebar` | `ore_cinnabar` | исправлена опечатка 1.7 (в структурах — ремап) |
| `machine_converter_he_rf/rf_he` | конверсия HE↔FE в кабельной сети | в 1.7 это были блоки; порт конвертирует на уровне сети (`config/MachineConfig`, 5 HE : 1 FE) |
| `rtty_card`, `oc_cable_paintable` | нет | это OpenComputers-интеграция; на 1.20.1 Fabric OC нет, периферия отдаётся CC: Tweaked |
| `fusion_shield_*` | нет | в 1.7 помечены `@Deprecated` (переделка термояда) |
| `explosive_lenses`, `early_explosive_lenses` | `man_explosive8`, `gadget_explosive8` | id по текстуре 1.7 |
| `cell_tritium`, `cell_sas3` (два предмета) | один `cell` + `hbm:cell_hazards` по жидкости | в 1.20 содержимое ячейки — компонент, а не отдельный id; опасности проверяются по жидкости (`hazards.md`) |
| `nuclear_waste_long/short*` (метаданные = класс отходов) | `nuclear_waste_*_<изотоп>` | метаданные 1.7 развёрнуты в отдельные предметы; опасности совпадают по всем 8 семействам |
| `rbmk_fuel_hep239` / `rbmk_pellet_hep239` (поля Java) | `rbmk_fuel_hep` / `rbmk_pellet_hep` | у 1.7 rod зарегистрирован под unlocalized-именем `rbmk_fuel_hep`; порт следует реальному id |
| `rod_zirnox_*_fuel_depleted`, `rod_zirnox_zfb_mox_depleted` | `rod_zirnox_depleted_*_fuel` | единая схема имён ZIRNOX |
| — | `ore_asbestos_deepslate` | добавлен deepslate-вариант руды 1.20; опасности те же |
| — | `powder_pb209`, `powder_pb209_tiny`, `powder_co60_tiny`, `powder_au198_tiny`, `powder_at209_tiny`, `ingot_i131`, `crystal_asbestos` | предметы из 1.12.2, которых в 1.7 нет; опасности взяты у соответствующих фреймов 1.12.2 и отмечены в `hazards.md` |
| `crucible.steelWrought/steelPig/steelMeteoric` | нет | все три строки в 1.7 под `if(Compat.isModLoaded(Compat.MOD_GT6))`; GT6 на 1.20.1 Fabric не существует |
| `ass.digimemer` | нет | строка 1.7 под `enableMekanismChanges && Mekanism`; интеграции с Mekanism в порте нет, ключа `enableMekanismChanges` тоже |
| `ass.package<fluid>`/`ass.unpackage<fluid>` (цикл по жидкостям) | runtime-правило `AssemblyMachineRecipes.arrange` | жидкости — динамический реестр; пары генерируются при загрузке, а не пишутся 300 JSON-строками |
| smithing: dusted-steel chain, 17 casting molds, cyanide, rename | `AnvilRecipes.codeSmithing` | эти рецепты в 1.7 завязаны на item data/форму, а не на пару стеков; порт держит их кодом, позиции `order` сохранены |
| `stickWood`-ветка пилорамы | скрытая строка `stick` | `c:rods/wooden` уже содержит `minecraft:stick` и идёт первой, поэтому строка не решает; добавлена для позиции |
| `ChunkRadiationHandlerSimple` (движок радиации 1.7 по умолчанию) | `RadiationSystemNT` (карманная модель 1.12.2) | правило пользователя: движок порта — `RadiationSystemNT`, PRISM не портирован. Прочие поверхности радиации (загрязнение, иммунитет, hazmat, ambient, трансформации, туман, ад, распад мира) сверены с X5894; подробности и все следствия — `radiation.md` |
| oil derrick shift-click (`mergeItemStack(5, 8, true)`) | `moveItemStackTo(5, 7, true)` | в 1.7 диапазон `5..8` включает индекс 7, а это первый слот **игрока**, не машины: при пустом слоте игрока апгрейд уезжал назад в инвентарь, а не в вышку. Порт заполняет два реально показанных слота (6, затем 5) и на машине останавливается. Живая проверка — `VisualContainers` |
| HIMARS: `type` — `int` в `writeToNBT` и `short` в `readFromNBT` | `type` — имя енума (`small`, `single`, ...), старый числовой читается как «пусто» | 1.7 сохраняла `setInteger("type")`, а читала `getShort`, поэтому после перезахода всегда получался вариант 0. Порт хранит имя (`SavedIds.putEnum`), и тип переживает перезаход. Живая проверка — `RcSpaceTurretMore` |

## Что осталось проверить

- Поведение, а не только наличие: константы машин, скорости, расход (радиация — `radiation.md`).
- Точные раскладки мультиблоков на уровне поведения (сборка уже покрыта GameTest'ами `fusionTorusLayout`, `watzLayout` и т.п.; структурные определения — `structures.md`).
- Ручная проверка 1:1 в живой игре: поведение, текстуры, модели, звуки, GUI.
- Полный GameTest: 1925 тестов. Один прогон на все 1925 упирается в OOM на 7.9 ГБ RAM, поэтому
  прогон делится на три непересекающихся диапазона имени (`hbm:[a-fA-F].*`, `hbm:[g-pG-P].*`,
  `hbm:[q-zQ-Z0-9_].*`); итоги — в `gt-split-summary.json` и `gt-report-*.xml`.
