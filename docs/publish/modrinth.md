# Страница Modrinth

Черновик для проекта **HBM's NTM New Times**. Поля ниже — то, что уходит в форму Modrinth и в
API при создании страницы (slug `hbmsntmnts`, GitHub `usernamered8/hbms-ntm-nt`).

## Название

```
HBM's NTM New Times
```

## Slug

```
hbmsntmnts
```

## Краткое описание (summary, до 256 символов)

```
A 1:1 port of HBM's Nuclear Tech Mod 1.7.10 (X5894) to Minecraft 1.20.1 Fabric: same content, balance, recipes, sounds and IDs. New display name only.
```

## Категории

- Technology
- World Generation
- Equipment
- Adventure

## Версии и загрузчики

| Поле | Значение |
|---|---|
| Minecraft | 1.20.1 |
| Loader | Fabric |
| Fabric Loader | 0.20.1 или новее |
| Java | 17 или новее |
| Лицензия | GPL-3.0 |
| Среда | Client and server |

## Описание

```markdown
# HBM's NTM New Times

**HBM's NTM New Times** — это порт **HBM's Nuclear Tech Mod 1.7.10 (X5894)** на
**Minecraft 1.20.1 Fabric**, сделанный на базе NTM Continuum.

Название изменено только визуально. Внутренний id мода остался `hbm`, все registry id,
рецепты, NBT, теги и совместимость — прежние. Мир, постройки и аддоны, рассчитанные на
Continuum 1.20.1, продолжают работать.

## Что внутри

Порт повторяет эталон 1.7.10 X5894, а не более позднюю ветку 1.12.2:

- руды, нефть, геологические пласты, метеориты, подземелья и структуры;
- машины, мультиблоки, энергосети, логистика, переработка, RBMK, ZIRNOX, WATZ, DFC;
- ядерные бомбы, ракеты, спутники, турели, оружие и броня;
- радиация, загрязнение, защита, эффекты и звуки;
- рецепты, дроп, достижения и конфиг `hbm.cfg` с теми же ключами и значениями.

Подробности и список осознанных отклонений — в [`docs/audit/`](https://github.com/usernamered8/hbms-ntm-nt/tree/main/docs/audit).

## Установка

1. Установите **Fabric Loader 0.20.1+** для Minecraft **1.20.1**.
2. Положите в `mods/`:
   - `hbm-fabric-<version>+1.20.1.jar`;
   - **Fabric API**;
   - **Golem Core** (обязательная библиотека порта);
   - **GemRender** (нужен для рендера машин; без него часть моделей не рисуется).
3. Если используете **Sodium**, обязательно добавьте **Indium**: без него кабели, столбы,
   бочки и окрашенные блоки могут быть невидимы.
4. Запустите игру. В списке модов мод называется **HBM's NTM New Times**, id — `hbm`.

Серверу нужны те же моды, что и клиенту, кроме клиентских рендер-модов.

## Аддоны

- **NT:Fixed** — чинит баги, которые порт намеренно оставляет 1:1 (в частности, пропущенную
  регистрацию сопротивлений финальной брони в сборках до 1.0.8 и «сырые» ключи предметов).
- **NT:EMC** — выдаёт EMC всем предметам и блокам, кроме редких и коллекционных; работает с
  ProjectE, если он установлен, и всегда пишет `values.json`.
- **NT:Configured** — хранит переопределения `hbm.cfg` в отдельном JSON, чтобы обновление
  мода или сборки их не потеряло.

Аддоны необязательны и не входят в основной jar.

## Стенд-мир

В релизе лежит `hbmnt-showcase-datapack.zip` — датапак со структурами всех блоков и
предметов. Установите его в `<мир>/datapacks/`, выполните `/reload` и поставьте площадки:

```
/place template hbmnt:showcase_blocks   ~ ~ ~
/place template hbmnt:showcase_items    ~ ~ ~
/place template hbmnt:showcase_machines ~ ~ ~
```

Категории: `showcase_machines`, `showcase_reactors`, `showcase_bombs`, `showcase_world`,
`showcase_decor`, `showcase_misc`. Содержимое сундуков перечислено в `items-index.txt`.

## Ресурспак

`HBM-NTM-New-Times-Modern-template.zip` — **шаблон** для перерисовки: в нём лежат
оригинальные текстуры по реальным путям и размерам. Художник может закрасить их, не меняя
модели и JSON. Это не готовый «Modern»-пак, а стартовая точка.

## Совместимость

- **Sodium + Indium** — рекомендуется; без Indium часть chunk-моделей невидима.
- **JEI / REI / EMI** — поддерживаются как необязательные просмотрщики рецептов.
- **CC: Tweaked** — периферия поддерживается.
- **AE2, Pipez, KubeJS, Jade** — интеграции через Golem Core, необязательны.
- Миры и аддоны Continuum 1.20.1 совместимы: id не менялись.

## Лицензия и кредиты

Код — **GPL-3.0**. Мод — производная работа от HBM's Nuclear Tech Mod.

Кредиты: HbMinecraft и команда HBM's Nuclear Tech Mod 1.7.10, NTM Community Edition,
NTM Reloaded, NTM NEXT, NTM Continuum и Golem Core.

Проект не связан с Mojang, Microsoft, HbMinecraft или командой Continuum; это форк
сообщества.

## Ссылки

- Исходники: <https://github.com/usernamered8/hbms-ntm-nt>
- Ошибки: <https://github.com/usernamered8/hbms-ntm-nt/issues>
- Аудиты 1:1: <https://github.com/usernamered8/hbms-ntm-nt/tree/main/docs/audit>
```

## Галерея

Рекомендуемый набор скриншотов (снять в стенд-мире):

1. Обложка: площадка `showcase_machines` сверху, днём.
2. Руды и геология: `showcase_world`.
3. Реакторы: `showcase_reactors` (RBMK, ZIRNOX, WATZ, DFC).
4. Бомбы: `showcase_bombs`.
5. Сундуки: `showcase_items`.
6. Интерфейс машины (например, сборочная машина или PUREX).
7. Броня и оружие в руках.
8. Сравнение текстур: оригинал и шаблон ресурспака.

## Зависимости на странице

| Проект | Тип | id |
|---|---|---|
| Fabric API | Required | `P7dR8mSH` |
| Indium (нужен вместе с Sodium) | Required | `Orvt0mRa` |
| Golem Core | Required, на Modrinth нет | GitHub `Warfactory-Official/Golem-Core` |
| GemRender | Required, на Modrinth нет | CurseForge `gemrender` |
| JEI / REI / EMI | Optional | — |
| CC: Tweaked | Optional | — |
| ProjectE | Optional, только для NT:EMC | — |

## Чек-лист публикации

- [x] Создан проект `hbmsntmnts` (id `u4PfDtZq`), id прописан в `gradle.properties`
      (`golem.build.publish.modrinthProject`).
- [x] Ссылки ведут на `usernamered8/hbms-ntm-nt`; иконка, описание и три скриншота загружены.
- [x] Версия `1.0.8` (`dO0axlN5`) с релизным jar; Fabric API — required, Indium — optional.
- [x] В `fabric.mod.json` имя **HBM's NTM New Times**, id `hbm`, лицензия GPL-3.0.
- [ ] Модерация Modrinth: проект отправлен (`draft`, `requested_status: approved`), страница
      станет публичной после проверки.
- [ ] Загружены три аддона отдельными версиями (если публикуются).
- [ ] Приложены датапак и шаблон ресурспака к странице Modrinth (сейчас они только в GitHub
      Release; на Modrinth это отдельные версии, не файлы мода).
- [x] Проверены ссылки на аудиты и issues.
