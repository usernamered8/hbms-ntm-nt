# Публикация на GitHub

Репозиторий форка: **`<owner>/hbm-ntm-new-times`** (замените `<owner>` на аккаунт или
организацию, которая будет владельцем).

Исходный апстрим — `Warfactory-Official/NTM-Continuum`; в локальном клоне он остаётся
`origin`. Форк публикуется отдельным remote, история не переписывается.

## 1. Что уже готово в репозитории

- `README.md` — название, описание форка, сборка, отличия.
- `LICENSE` — GPL-3.0; `LICENSE.LESSER` остаётся от апстрима.
- `gradle.properties` — `mod.id=hbm`, `mod.name=HBM's NTM New Times`, `mod.license=GPL-3.0`.
- `docs/audit/` — 15 аудитов 1:1 и список осознанных отклонений.
- `docs/publish/modrinth.md` — готовая страница Modrinth.
- `dist/hbmnt-showcase-datapack.zip` — стенд-мир структурами.
- `addons/` — три аддона, собираются отдельно: `./gradlew -p addons build`.
- `tools/pack/publish_repo.py` — создаёт репозиторий через `gh` или печатает ручные шаги.

## 2. Создать репозиторий

Вариант с `gh` (нужен установленный и авторизованный GitHub CLI):

```bash
python tools/pack/publish_repo.py --owner <owner> --name hbm-ntm-new-times --dry-run
python tools/pack/publish_repo.py --owner <owner> --name hbm-ntm-new-times --yes
```

Вариант вручную:

1. Создайте репозиторий `https://github.com/new` с именем `hbm-ntm-new-times`,
   лицензией **GPL-3.0**, без README (он уже есть).
2. В `D:\hbmreforged\ntm-fabric`:

```bash
git remote add fork https://github.com/<owner>/hbm-ntm-new-times.git
git push -u fork main
```

3. В настройках репозитория:
   - Description: `1:1 port of HBM's Nuclear Tech Mod 1.7.10 (X5894) to Minecraft 1.20.1 Fabric`.
   - Topics: `minecraft`, `fabric`, `hbm`, `nuclear-tech`, `1-20-1`, `mod`, `port`.
   - Issues включены.

## 3. Обновить ссылки

После появления репозитория замените в `gradle.properties`:

```properties
mod.homepage=https://github.com/<owner>/hbm-ntm-new-times
mod.sources=https://github.com/<owner>/hbm-ntm-new-times
mod.issues=https://github.com/<owner>/hbm-ntm-new-times/issues
```

и в `README.md` — блок clone/build, если он ссылается на апстрим. Затем пересоберите jar,
чтобы `fabric.mod.json` внутри нёс новые ссылки.

## 4. Релиз

1. Поднимите `mod.version` в `gradle.properties` и добавьте секцию `## <version>` в
   `CHANGELOG.md` (workflow берёт только её).
2. Соберите узел:

```bash
./gradlew :1.20.1-fabric:build
```

3. Приложите к GitHub Release (всё, кроме мода, уже лежит в `dist/`):
   - `versions/1.20.1-fabric/build/libs/hbm-fabric-<version>+1.20.1.jar`;
   - `dist/hbmnt-showcase-datapack.zip`;
   - `dist/HBM-NTM-New-Times-Modern-template.zip` (шаблон ресурспака);
   - `dist/hbmnt-fixed-1.0.0.jar`, `dist/hbmnt-emc-1.0.0.jar`, `dist/hbmnt-configured-1.0.0.jar`.

   После правок аддонов пересоберите их (`./gradlew -p addons build`) и обновите копии в `dist/`.

4. Токены Modrinth/CurseForge **не** коммитятся. Для `publishMods` они читаются из
   `MODRINTH_TOKEN` / `CURSEFORGE_TOKEN` или `~/.gradle/gradle.properties`; идентификаторы
   проектов — в `gradle.properties` (`golem.build.publish.*`). Пока свои project id не
   получены, поля оставлены пустыми, чтобы случайно не опубликовать форк на странице
   апстрима.

## 5. Проверка перед публикацией

- [ ] `./gradlew :1.20.1-fabric:build` проходит.
- [ ] jar запускается в клиенте 1.20.1 Fabric с Golem Core, Fabric API и Indium (при Sodium).
- [ ] В списке модов отображается **HBM's NTM New Times**, id остался `hbm`.
- [ ] `mod.license=GPL-3.0`, ссылки на исходники ведут на новый репозиторий.
- [ ] `docs/audit/live-check.md` содержит свежий прогон.
- [ ] Страница Modrinth проверена по чек-листу `docs/publish/modrinth.md`.
