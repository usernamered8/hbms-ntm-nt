# Порт HBM's Nuclear Tech Mod → Minecraft 1.20.1 Fabric

## Решение

База порта — **NTM Continuum** (Warfactory-Official), узел `1.20.1-fabric`.
Это полный открытый порт (GPL-3.0, ~592k LOC, 4426 Java-файлов, 314 GameTest),
который сам следует оригиналу 1.7.10 (X5894) и содержит исправления точности.

Рабочая копия: `D:\hbmreforged\ntm-fabric`
Обязательный соседний проект: `D:\hbmreforged\Golem-Core` (композитная сборка).

## Почему сменили 1.16.5

- Полный ручной порт 446k LOC официального исходника давал >30 000 ошибок компиляции
  только на промежуточном этапе; блоки — ~16k ошибок (BlockState/meta и рендер).
- Continuum уже содержит рабочий порт всех систем, включая 1.20.1-forge/fabric.
- Требование «1:1» теперь выполняется не переписыванием, а **сверкой и исправлением
  расхождений** относительно официального исходника.

## Эталоны точности

| Источник | Версия | Роль |
|---|---|---|
| `reference/ntm-1.7.10-official` (git tag `1.0.27_X5687`) | X5687 | исходники, совпадающие с исходным jar пользователя |
| `reference/ntm-1.7.10-official` (последний master) | X5894+ | эталон, которому следует Continuum |
| `HBM-NTM-[1.0.27_X5687].jar` | X5687 | байткод-эталон поведения |
| `reference/ntm-1.18.2` (MartinTheDragon) | 1.18.2 | архитектурная справка (Kotlin) |
| Wiki `nucleartech.wiki` | — | описание механик, рецептов, прогресса |

Расхождение X5687 → X5894 нужно учитывать: Continuum новее присланного jar.

**Решение (2026-12-02): эталон — X5894.** Continuum построен на X5894 и содержит отдельные
тесты `X5894GameTests`/`X5894ContentGameTests`; откат к X5687 означал бы вырезать этот слой.
Сверка ведётся против X5894, а отличия от X5687 документируются как версионная дельта
(пример: `docs/audit/fluids.md`).

## Лицензия

Официальный репозиторий — **GPL-3.0** (файлы `LICENSE` и `LICENSE.LESSER`).
Continuum также распространяется под GPL-3.0. Наш форк обязан оставаться GPL-3.0;
нельзя перелицензировать в LGPL/MIT.

## Сборка

```
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot
cd D:\hbmreforged\Golem-Core
gradlew ":1.20.1-fabric:build"
cd D:\hbmreforged\ntm-fabric
gradlew ":1.20.1-fabric:build"
```

Клиент 1.20.1 Fabric требует **Indium** вместе с Sodium, иначе кабели, столбы,
бочки и покрашенные блоки невидимы (известная проблема Continuum #212).

### Генерация данных (рецепты, свойства жидкостей)

Upstream генерирует датапак узлом `26.1-neoforge`: `src/recipes` написан в форме 26.1,
а `processResources` каждого узла зависит от чужой задачи. В этом воркспейсе генератор
перенесён на сам Fabric-узел:

- `build.fabric.gradle.kts` объявляет source set `recipes` и Loom-run `generateData`
  (headless-сервер, `-Dgolem.data.output=build/generated/data`);
- `golem.build.generatedData.generator=:1.20.1-fabric:runGenerateData` в `gradle.properties`;
- `gradlew :1.20.1-fabric:build` запускает генерацию сам, вручную её вызывать не нужно
  (`gradlew :1.20.1-fabric:runGenerateData` — если нужно пересобрать только данные).

Так как `src/recipes` написан под 26.1, 15 файлов адаптированы к API 1.20.1:
`Identifier` → `ResourceLocation`, `DataResult#getOrThrow()` → `result().orElseThrow()`,
`Registry#getValue` → `get`, `Blocks.SHORT_GRASS` → `Blocks.GRASS`. Это форк-локальное
изменение; при мерже upstream его придётся повторить.

### Подводные камни Stonecutter

- Дерево `src/` хранится **в форме активной версии** (в upstream — 26.1).
- Переключать версию нужно только задачей `gradlew "Set active project to <node>"`,
  а не правкой строки `stonecutter active` в `stonecutter.gradle.kts`.
- В `settings.gradle.kts` узел, в форме которого сейчас лежит дерево, должен быть
  зарегистрирован, иначе: `Version '26.1-neoforge' is not registered`.
- Continuum на этапе конфигурации требует собранный jar Golem-Core
  (`Golem-Core/versions/1.20.1-fabric/build/libs/golemcore-fabric-1.0.8+1.20.1.jar`),
  поэтому Golem-Core всегда собирается первым.

## Проверка 1:1 (обязательное условие)

1. Статический аудит: сравнить состав классов, реестры блоков/предметов/жидкостей,
   числовые константы машин, рецепты, радиацию/загрязнение с оригиналом.
2. Диффы по классам с одинаковыми именами (структура пакетов в основном совпадает).
3. GameTest: 314 существующих теста + новые тесты на каждую проверенную механику.
4. Ручная проверка в игре по вики и оригинальным значениям.
