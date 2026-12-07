# Живая проверка 1:1 в игре (1.20.1 Fabric)

Клиент: `harness up --no-build --heap 1800M`, мир `harness` / `harness_seeded`.
Каждый пункт — сценарий harness; PASS значит сценарий сам проверил ожидание, а
не только «открылось без краша». Скриншоты лежат в `harness/out/runs/<дата>-<сценарий>/`.

## Пройдено

| Что | Сценарий | Итог |
|---|---|---|
| Ключи локализации всех 5970 стеков, tooltip'ы с Shift | `LangSpotCheck`, `RcVisualLang` | PASS; три «сырых» ключа (`hbm:memory` → `item.null.name`, три `pile_device_*.desc`) — так же в 1.7 |
| Иконки всех 5970 стеков на экране аудита, 32 страницы | `ItemIconAudit` | PASS |
| Экраны всех блоков с block entity: 204 открылись, 277 без экрана, технические без предмета | `RcVisualGuis` | PASS |
| Экраны крупных машин и мультиблоков, 84 кадра | `VisualScreens` | PASS, `screens failed to open: []` |
| Предметы в руке: спрайты, блоки, OBJ-машины, оружие, броня (1-е и 3-е лицо) | `RcVisualHeld` | PASS |
| Броня надетой в 3-м лице, 44 сета + джетпаки/крылья, лицо и спина | `RcArmorRender` | PASS; цветные полосы на спине — это `capetest`, который 1.7 выдаёт любому нику на «Player» (`RenderAccessoryUtility`), а харнесс-игрок зовётся `Player491`. 1:1, не дефект |
| Звуки: экипировка, шаги, прыжок/приземление, гейгер | `ReleaseAudio` | PASS |
| Небо: обычное и «impact», звёзды, дигамма | `VisualSky` | PASS |
| Частицы: вертолёт, радиация 950 | `VisualParticles` | PASS |
| Контейнеры: нефтяная вышка, химзавод, смеситель — позиции слотов 1.7 и shift-click | `VisualContainers` | PASS (см. отклонение про вышку) |
| Руда в мире: 19 типов в 256 чанках, отношение к потолку 1.7 | `RcWorldOres` | PASS, 0,18–1,29 |
| Мир: руды, ад, растения, гейзеры, метеориты, воронки, нефть | `FinalWorldFeatures` | PASS |
| Метеорит: спавн, падение, кратер | `FinalWorldFeatures` | PASS (171 блок кратера) |
| Ядерные бомбы: Boy, Man, Fleija, Solinium, Prototype, FSTBMB, Mike — воронки и эффект-энтити | `RcBombNukes` | PASS |
| Облако взрыва: рождение → затухание, 10 кадров | `ReleaseVisualsA` | PASS |
| Геймплейная волна: оружие, энергосети, переработка, логистика, RBMK, инструменты, космос, броня | 43 сценария `RcGun*`, `RcPower*`, `RcProc*`, `RcLogi*`, `RcNuke*`, `RcTool*`, `RcSpaceMachines`/`RcSpaceRor`, `RcArmor*` | PASS (см. ниже) |
| Вторая волна: экраны машин, «Союз», турели, аддоны, датапак | `RcProcGui`, `RcSpaceSoyuzCargo`, `RcSpaceTurret*`, `RcAddonsAndPack` | PASS (см. ниже) |

## Геймплейная волна (07.12.2026)

43 сценария PASS, по группам:

- **Оружие (9):** `RcGunAds`, `RcGunFire`, `RcGunLook`, `RcGunPersist`, `RcGunReloadProbe`,
  `RcGunSpecial`, `RcGunTable` и проверки стола/перезарядки.
- **Энергосети (8):** `RcPowerFacings`, `RcPowerGen`, `RcPowerGrid`, `RcPowerGuis`,
  `RcPowerSlots`, `RcPowerStirling`, `RcPowerTail`, `RcPowerTail2`.
- **Переработка (8):** `RcProc2More`, `RcProc2Run`, `RcProcAsm`, `RcProcAuto`, `RcProcCryst`,
  `RcProcProbe`, `RcProcRun`, `RcProcGui` (его повторный прогон — во второй волне).
- **Логистика (3):** `RcLogiBelts`, `RcLogiDoors`, `RcLogiWand`.
- **RBMK и машины (5):** `RcNuke2Console`, `RcNuke2Crane`, `RcNukeMachines`, `RcNukeRbmk`,
  `RcNukeRbmkDials`.
- **Инструменты (6):** `RcToolAbility`, `RcToolBag`, `RcToolQmaw`, `RcToolQmawF1`,
  `RcToolTooltips`, `RcToolUse`.
- **Космос (2):** `RcSpaceMachines`, `RcSpaceRor`.
- **Броня (5):** `RcArmorProbe`, `RcArmorTable`, `RcArmorTaurun`, `RcArmorConsumables`,
  `RcArmorSweep` (после правки сценария).

## Вторая волна (07.12.2026)

7 сценариев PASS после правок:

- **`RcProcGui`** — все машины переработки поставлены вручную со всех четырёх сторон и сняты
  с той стороны, куда смотрят; у первой открыт GUI настоящим ПКМ. После правки списка
  (`cm_circuit_copper`, `machine_difurnace_ext`, без `custom_machine`/`cm_anchor`) — PASS.
- **`RcSpaceSoyuzCargo`** — «Союз» с грузом: топливо 128000 → 122800, окислитель так же,
  энергия 1 000 000 → 250 000, капсула с алмазами и золотом на 0 101 200, ракета в её слоте 18.
- **`RcSpaceTurret`** — Chekhov 10 за выстрел, Mr. Friendly 5, Sentry 5, Tauon ~19,25
  (в 1.7 30..40 за залп, делится на попадания); выключение и перезаход сохраняют `isOn`,
  флаги целей и заряженные патроны.
- **`RcSpaceTurretGui`** — `GUITurretBase`, 47 слотов; чип с вайтлистом `Bob` и патроны
  переживают перезаход, поворот `facing=east` тоже.
- **`RcSpaceTurretLook`** — все 13 турелей 1.7 спереди и сзади плюс Chekhov во всех четырёх
  поворотах: модель, текстура, анимация наведения, разъёмы.
- **`RcSpaceTurretMore`** — Jeremy 443,25, Richard 465,6, Howard 261, Fritz 243,97,
  Maxwell 90,5 урона; артиллерия по команде с 180 блоков — 465; HIMARS по команде с 90
  блоков — попадание.
- **`RcAddonsAndPack`** — все три аддона в живом клиенте: `hbmnt-configured` применил
  `1.20_enableGuns=false` (R не потратил патроны, голем не потерял HP), при этом `hbm.cfg`
  по-прежнему `true`; `hbmnt-emc` записал 4296 значений (`hbm:ingot_uranium` = 128, ни одного
  id из блэклиста); `hbmnt-fixed` на 1.0.8 корректно сообщил, что чинить нечего; `hbm:memory`
  называется `MO8 Memory Card`. Датапак после `/reload` виден клиентом (`/datapack list` —
  `file/hbmnt-showcase`), `showcase_bombs` и `showcase_items` встали по `/place template`
  и проверены по земле, бомбе `hbm:bomb_multi`, стальному люку и сундукам.

### Найдено по итогам второй волны

1. **Не команда, а документация.** Датапак ставится `/place template`, а не `/place structure`:
   вторая команда ищет worldgen-фичу и отвечает `There is no structure with type "hbmnt:..."`.
   README датапака, README мода, CHANGELOG и страница Modrinth исправлены; сценарий теперь
   проверяет именно `place template`.
2. **HIMARS-`type` — имя, а не число.** 1.7 писала `type` как int и читала как short, поэтому
   после перезахода всегда получался вариант 0. Порт хранит имя енума; сценарий, который
   писал `type:0`, получал пусковую без ракеты. Исправлено на `type:"small"`; поведение
   задокументировано в таблице отклонений.
3. **Дефект сценария `RcAddonsAndPack`.** Ждал `hbm:trapdoor_steel` в [28,1,26], а структура
   ставит его в [6,1,6]: сценарий не учитывал, что `showcase_bombs` — сетка 9x7 с шагом 2, и
   координату надо брать из NBT, а не по «ширине» структуры. Исправлено на [26,1,26].

## Ранние исправления (первая волна)

1. **Реальный дефект порта.** `DamageResistanceHandler.init()` не вызывал
   `ModArmorSetBItems.registerResistances()` и `ModArmorSetItems.registerResistances()`, поэтому
   Fabulous Hat (порог 2 и отмена урона) и No.9 молча ничего не делали. Вызовы добавлены;
   `_HatDiag` и `FinalArmorSetsB` подтвердили поведение.
2. **Дефект сценария `RcArmorConsumables`.** Ожидал `death@0` от `pill_red`; в 1.7 красная
   таблетка даёт `estradiol@0`. Ожидание исправлено, сценарий PASS.
3. **Дефект сценария `RcArmorSweep`.** Ожидал прочность 2400 у `taurun`; в 1.7
   `setMaxDamage(0)`, то есть `-1`. Ожидание исправлено, сценарий PASS.
4. **Дефект сценария `RcProcGui`.** Список содержал `hbm:cm_circuit_basic` (в порте id нет),
   `hbm:cm_anchor` (нет) и `custom_machine` (ставится в воздух). Список исправлен на
   `cm_circuit_copper`, `machine_difurnace_ext` и без `custom_machine`; повторный прогон — PASS.

### Не прогонялось

Серверные сценарии (`RcArmorServer`, `RcGunServer`, `RcSpaceServer`, `RcSpaceServerProbe`,
`RcServer*`) требуют выделенного сервера: одновременно с клиентом свободного ОЗУ не хватает.

## Найдено и исправлено в самих сценариях (не в моде)

1. `RcWorldOres` — телепорт отваливался по таймауту, пока сервер форс-лоадил 256
   чанков. Повтор после прогрева проходит.
2. `FinalWorldFeatures` — ждал метеорит фиксированное число тиков и искал кратер от
   последней *воздушной* высоты. Теперь ждёт исчезновения по реальному времени и
   ищет от поверхности; заодно форс-лоад сузился до района падения.
3. `RcVisualGuis` — сценарий сам взрывал платформу (`/fill` по заряду вызывает его
   `breakBlock`, а в 1.7 заряд при разрушении детонирует) и пытался выдать предмет
   блокам без предмета (`dummy_block_blast`).
4. `ReleaseVisualsA` — облако стояло в 240 блоках, а ваниль 1.20 обрезает трекинг
   энтити по `view-distance` (10 чанков = 160); кадры были пустые.
5. `VisualSky` — читал слот неба до того, как пакет синхронизации `impact` доходил
   до клиента.
6. `VisualContainers` — ожидал слот 5 у нефтяной вышки; см. отклонение ниже.

## Осталось прогнать

Серверные сценарии, когда будет доступен выделенный сервер (см. «Не прогонялось»).

## Отклонения, найденные живьём

| 1.7 | порт | почему |
|---|---|---|
| Нефтяная вышка: shift-click апгрейда уходит в слот **игрока** | апгрейд попадает в слот 6, затем 5 (два слота, которые реально показаны) | в 1.7 `mergeItemStack(5, 8, true)` перебирает 7→6→5, но индекс 7 — первый слот игрока, поэтому при свободном слоте апгрейд возвращался в инвентарь. Порт это чинит намеренно |
| Облако взрыва: 1.7 принудительно ставил трекинг 1000 блоков (`TrackerUtil.setTrackingRange`) в обход трекера | тип объявлен `clientTrackingRange(64)` — это **чанки**, 1024 блока, то есть те же ~1000 | но 1.20 всё равно режет трекинг до `view-distance * 16` (`ChunkMap$TrackedEntity.updatePlayer`). При `view-distance=10` это 160 блоков: наблюдатель дальше 160 облака не увидит, хотя в 1.7 увидел бы. Обойти это со стороны мода нельзя — клэмп в ванили. На реальном взрыве игрок рядом, поэтому в игре не заметно |
