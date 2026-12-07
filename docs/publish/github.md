# Публикация на GitHub

Репозиторий форка: **`usernamered8/hbms-ntm-nt`** (public, GPL-3.0, issues включены; создан
пустым, с одним `Initial commit`).

Исходный апстрим — `Warfactory-Official/NTM-Continuum`; в локальном клоне он остаётся
`origin`. Форк публикуется отдельным remote, история не переписывается.

## 1. Что уже готово в репозитории

- `README.md` — название, описание форка, сборка, отличия.
- `LICENSE` — GPL-3.0; `LICENSE.LESSER` остаётся от апстрима.
- `gradle.properties` — `mod.id=hbm`, `mod.name=HBM's NTM New Times`, `mod.license=GPL-3.0`,
  ссылки на `usernamered8/hbms-ntm-nt`.
- `docs/audit/` — 15 аудитов 1:1 и список осознанных отклонений.
- `docs/publish/modrinth.md` — готовая страница Modrinth.
- `dist/hbmnt-showcase-datapack.zip` — стенд-мир структурами.
- `addons/` — три аддона, собираются отдельно: `./gradlew -p addons build`.
- `tools/pack/publish_repo.py` — создаёт репозиторий через `gh` или печатает ручные шаги.

## 2. Пуш в существующий репозиторий

Репозиторий уже создан, поэтому нужен только push. С `gh`:

```bash
gh auth login
git remote add fork https://github.com/usernamered8/hbms-ntm-nt.git
git push -u fork main
```

Без `gh`, с токеном в URL (он попадёт в `.git/config`, поэтому такой remote лучше не
коммитить и удалить после):

```bash
git push -u https://x-access-token:<token>@github.com/usernamered8/hbms-ntm-nt.git main
```

Существующий `Initial commit` перезапишется обычным fast-forward push, только если он
предок `main`; иначе репозиторий придётся force-push'нуть (`--force-with-lease`), что для
пустого репозитория безопасно.

**Сделано 07.12.2026:** клон был shallow (обрзан на `f668a56`), из-за чего первый push
упал с `did not receive expected object`. Лечится `git fetch --unshallow` с апстрима;
после него ушло 389 коммитов, репозиторий перезаписан `--force-with-lease` (там был только
`Initial commit` с `LICENSE`).

3. В настройках репозитория:
   - Description: `1:1 port of HBM's Nuclear Tech Mod 1.7.10 (X5894) to Minecraft 1.20.1 Fabric`.
   - Topics: `minecraft`, `fabric`, `hbm`, `nuclear-tech`, `1-20-1`, `mod`, `port`.

## 3. Ссылки

Уже сделано в `gradle.properties`:

```properties
mod.homepage=https://github.com/usernamered8/hbms-ntm-nt
mod.sources=https://github.com/usernamered8/hbms-ntm-nt
mod.issues=https://github.com/usernamered8/hbms-ntm-nt/issues
```

После любого изменения этих строк jar пересобирается, чтобы `fabric.mod.json` внутри нёс
новые ссылки.

## 4. Релиз

1. Поднимите `mod.version` в `gradle.properties` и добавьте секцию `## <version>` в
   `CHANGELOG.md` (workflow берёт только её).
2. Соберите узел:

```bash
./gradlew :1.20.1-fabric:build
```

3. Приложите к GitHub Release (всё, кроме мода, уже лежит в `dist/`):
   - **`versions/1.20.1-fabric/build/release/hbm-fabric-<version>+1.20.1.jar`** — именно
     `build/release`, а не `build/libs`: `libs` — dev-jar с GameTest-классами и
     intermediary-именами, `release` — тот же jar без `com/hbm/gametest/`, для игроков;
   - `dist/hbmnt-showcase-datapack.zip`;
   - `dist/HBM-NTM-New-Times-Modern-template.zip` (шаблон ресурспака);
   - `dist/hbmnt-fixed-1.0.0.jar`, `dist/hbmnt-emc-1.0.0.jar`, `dist/hbmnt-configured-1.0.0.jar`.

   **Сделано 07.12.2026:** тег `1.0.8` и релиз
   <https://github.com/usernamered8/hbms-ntm-nt/releases/tag/1.0.8> с этими шестью файлами.

   После правок аддонов пересоберите их (`./gradlew -p addons build`) и обновите копии в `dist/`.

4. Токены Modrinth/CurseForge **не** коммитятся. Для `publishMods` они читаются из
   `MODRINTH_TOKEN` / `CURSEFORGE_TOKEN` или `~/.gradle/gradle.properties`; идентификатор
   проекта Modrinth — в `gradle.properties` (`golem.build.publish.modrinthProject=hbmsntmnts`).
   CurseForge-поле остаётся пустым: своего проекта там нет.

## 5. Проверка перед публикацией

- [x] `./gradlew :1.20.1-fabric:build` проходит.
- [x] jar запускается в клиенте 1.20.1 Fabric с Golem Core, Fabric API и Indium (при Sodium).
- [x] В списке модов отображается **HBM's NTM New Times**, id остался `hbm`.
- [x] `mod.license=GPL-3.0`, ссылки на исходники ведут на новый репозиторий.
- [x] `docs/audit/live-check.md` содержит свежий прогон.
- [x] Страница Modrinth проверена по чек-листу `docs/publish/modrinth.md`.
