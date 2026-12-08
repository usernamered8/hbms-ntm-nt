<!-- Источник: dist/hbmnt-server-kit/README.md. Сам набор (219 МБ) в git не хранится. -->

Серверный набор лежит в `dist/hbmnt-server-kit/` и `dist/hbmnt-server-kit.zip`
(SHA-256 `5942499523775F63150A9113E1E93024DAC214E07C1B53EE4B0328746A809B20`).
Ниже — README, который едет вместе с набором.

# HBM's NTM New Times — серверный набор (Fabric 1.20.1)

Готовый выделенный сервер для телефона на Android (Termux) или для ПК.
Клиент — тот же инстанс `hbm1211`, ничего в нём менять не нужно (кроме отключения
клиентских модов на сервере, они сюда и не положены).

> **Проверено на ПК 08.12.2026, два прогона:**
> - первый запуск, пустой мир: `Done (49.860s)! For help, type "help"`, 64 мода,
>   спавн сгенерирован за 40,8 с;
> - повторный запуск с настройками телефона (`-Xms512M -Xmx1536M`, готовый `world`):
>   `Done (2.206s)`, 66 модов (со spark), весь старт 25 с.
>
> Единственный ERROR — известный `No data fixer registered for anomaly`; плюс обычные
> предупреждения `cookTime` и `online-mode=false`. Длительная игра и подключение клиента
> на телефоне пока не проверялись.

## Что внутри

```
fabric-server-launch.jar   Fabric Loader 0.20.1
server.jar                 ванильный сервер 1.20.1
libraries/                 библиотеки Fabric
mods/                      16 серверных модов (~111 МБ, включая spark)
server.properties          уже настроен под HBM и слабый CPU
eula.txt                   eula=true
start-termux.sh            запуск на Android
start.bat                  запуск на Windows (для проверки)
world/                     сгенерированный мир-спавн (13 МБ, уже в наборе)
```

## Требования к телефону

- Android (iPhone не подойдёт: там нет Java).
- **5 ГБ RAM хватает впритык** — но только с heap 1.5 ГБ и ~2.5 ГБ свободных. Для 8 ГБ
  комфортнее `2G`. Меньше 2 ГБ свободных — Android убьёт сервер.
- 1 ГБ свободного места, зарядка, Wi-Fi.
- Телефон будет греться — это нормально, но троттлинг возможен.

## Установка на Android

1. Поставить **Termux** (только с F-Droid, версия из Google Play устарела).
2. В Termux:
   ```bash
   pkg update && pkg upgrade
   pkg install openjdk-17 unzip
   ```
3. Скопировать папку `hbmnt-server-kit` на телефон (USB/MTP в `Download`), затем:
   ```bash
   termux-setup-storage
   cd ~
   cp -r /sdcard/Download/hbmnt-server-kit .
   cd hbmnt-server-kit
   bash start-termux.sh
   ```
4. Первый запуск: `Done (…)! For help, type "help"` — сервер готов.
5. Отключить для Termux оптимизацию батареи (Настройки → Приложения → Termux → Батарея →
   «Без ограничений»), иначе Android убьёт процесс в фоне.

`start-termux.sh` сам делает `termux-wake-lock` и запускает Java с `-Xms512M -Xmx1536M`
(это значение под телефон с 5 ГБ RAM и ~2.9 ГБ свободных). Если Android всё равно убьёт
процесс — `-Xmx1280M`; если телефон 8 ГБ — можно `-Xmx2G`.

## Запуск через PojavLauncher (если не Termux)

Pojav сам по себе — клиентский лаунчер, но если ваша сборка умеет выполнять `.jar`:

- открывать нужно именно `fabric-server-launch.jar` **из папки набора**, а не `server.jar`;
- рабочая папка должна быть папкой набора (рядом должны лежать `server.jar` и `libraries/`),
  иначе сервер упадёт с «unable to access server.jar»;
- в настройках Pojav выставить **1536 МБ** heap, аргумент `nogui`;
- не убивать процесс из списка задач: сохранение мира идёт по команде `stop` в консоли;
- если Pojav не даёт выбрать рабочую папку — используйте Termux, это надёжнее.

## Подключение с ПК

1. Узнать IP телефона в Wi-Fi: Настройки → Wi-Fi → сеть → IP (обычно `192.168.…`).
2. В Minecraft: «Сетевая игра» → «Прямое подключение» → `192.168.x.x:25565`.
3. Аккаунт TLauncher (offline) работает, потому что в `server.properties` стоит
   `online-mode=false`.

## Друзья через интернет

- **Tailscale** (проще): поставить на телефон и на ПК, войти в один аккаунт; подключаться
  по адресу `100.x.x.x:25565` из Tailscale. Бесплатно для личного использования.
- **playit.gg**: агент на телефоне в Termux, даёт публичный адрес.
- **Проброс порта** на роутере (TCP 25565) — только если есть белый IP; не открывайте
  `online-mode=false` сервер в интернет без пароля/whitelist.

## Почему такие настройки

| Параметр | Значение | Зачем |
|---|---|---|
| `online-mode` | `false` | бесплатный аккаунт TLauncher; для Microsoft-аккаунтов поставьте `true` |
| `allow-flight` | `true` | джетпаки/глайдеры HBM, иначе кик за «полёт» |
| `max-tick-time` | `-1` | вотчдог не должен убивать сервер на взрыве/структуре HBM |
| `view-distance` | `6` | CPU телефона |
| `simulation-distance` | `4` | CPU телефона |
| `sync-chunk-writes` | `false` | меньше дисковых залипаний |
| `spawn-protection` | `0` | чтобы можно было строить у спавна |
| `gamemode` | `creative` | для стройки/тестов; для выживания поставьте `survival` |

## Какие моды на сервере

`fabric-api`, `hbm`, `golemcore`, `hbmnt-fixed`, `BiomesOPlenty`, `TerraBlender`,
`GlitchCore`, `TechReborn` (RebornCore внутри), `quarry-reborn`, `oreharvester`,
`treeharvester`, `collective`, `worldedit`, `modernfix`, `ferritecore`, `spark`.

Ни в одном jar нет нативных библиотек — ARM64 подходит.

**Клиентские моды на сервер не ставятся:** Sodium, Iris, Indium, GemRender, Continuity,
FabricSkyboxes, FpsReducer, JourneyMap, Xaero World Map, JEI, Jade, Appleskin, MouseTweaks,
ModMenu, ImmediatelyFast, EntityCulling, JustZoom, Axiom, DurabilityTooltip,
Sound Physics Remastered, Celestial. Если положить их в серверные `mods`, часть просто
не загрузится, часть может уронить сервер.

## Свой мир вместо нового

1. Остановить сервер (`stop` в консоли).
2. Сделать бэкап: переименовать `world` → `world-new`.
3. Скопировать `D:\.minecraft\versions\hbm1211\saves\<мир>` в `hbmnt-server-kit\world`.
4. Запустить. Если в мире есть блоки/предметы из мода, которого нет в серверном наборе,
   сервер заменит их на воздух/камни. Для полного переноса нужен полный список
   контентных модов мира.

## Профайлинг сервера

spark уже в `mods`. В консоли сервера:
```
spark tps
spark profiler start --timeout 60
spark profiler stop
```
`spark tps` покажет, догоняет ли телефон 20 тиков/с; профайлер даст ссылку с самыми
горячими местами серверного потока.

## Известные ограничения

- Выделенный сервер этого порта новый: запуск проверен на ПК, но длительная игра
  на телефоне не тестировалась.
- Генерация чанков на ARM медленнее, чем на i5. Первый вход в новые земли — с паузами.
- Большие взрывы HBM на телефоне будут лагать: это не баг, а CPU.
