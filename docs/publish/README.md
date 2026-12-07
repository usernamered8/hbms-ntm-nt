# Публикация

- `github.md` — репозиторий, ссылки, тег и релиз.
- `modrinth.md` — страница проекта, зависимости, галерея и чек-лист.
- `modrinth-body.md` — тело страницы Modrinth как оно загружено.

Публикация **не начинается**, пока не пройдена живая проверка в игре и пользователь не
подтвердил её. Что уже сделано 07.12.2026:

- **GitHub:** `usernamered8/hbms-ntm-nt` — запушен `main` (389 коммитов, полная история),
  тег `1.0.8`, релиз
  <https://github.com/usernamered8/hbms-ntm-nt/releases/tag/1.0.8> с шестью файлами:
  `hbm-fabric-1.0.8+1.20.1.jar` (71 684 944 Б, релизная сборка без GameTest),
  `hbmnt-showcase-datapack.zip`, `HBM-NTM-New-Times-Modern-template.zip` и три аддона.
  Описание и topics заданы.
- **Modrinth:** проект `hbmsntmnts` (id `u4PfDtZq`), иконка и три скриншота, версия `1.0.8`
  (`dO0axlN5`) с тем же jar, Fabric API — required, Indium — optional. Проект отправлен на
  модерацию (`status: draft`, `requested_status: approved`); публичной страница станет после
  проверки.
- **CurseForge:** не публикуем, пока нет своего project id.

Токены в репозиторий не попадают: GitHub — только в URL push, Modrinth — в `MODRINTH_TOKEN`.
