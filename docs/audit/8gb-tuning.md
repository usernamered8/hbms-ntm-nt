# Разбор краша и настройка hbm1211 под 8 ГБ

## Что произошло

`D:\.minecraft\versions\hbm1211\hs_err_pid14576.log`:

```
# There is insufficient memory for the Java Runtime Environment to continue.
# Native memory allocation (malloc) failed to allocate 1911200 bytes. Error detail: Chunk::new
...
Command Line: ... -Xmx5402M
Host: Intel Core i5-9300HF, 8 cores, 7G RAM
elapsed time: 428 seconds
```

Это **не краш мода и не исключение**. JVM убила себя, когда не смогла взять ещё ~1,8 МБ
нативной памяти. Причина — heap 5402 МБ на машине с 7,9 ГБ RAM: под Windows, драйвер NVIDIA,
126 модов, Distant Horizons с радиусом 256 чанков и JIT-компилятор оставалось ~2 ГБ, и
`malloc` в C2-компиляторе не прошёл.

Симптомы в `latest.log` перед этим: `Can't keep up! Running 27160ms or 543 ticks behind`,
загрузка мира 174 секунды.

Старые `crash-2026-12-04_*.txt` — другая история: `Golem Core ... requires Indium`, тогда
Indium ещё не стоял. Сейчас он есть, к текущему крашу отношения не имеет.

## Что изменено

Все правки с бэкапами `*.bak-8gb` рядом с файлом.

| Файл | Было | Стало |
|---|---|---|
| `AppData\Roaming\.tlauncher\tlauncher-2.0.properties` | `minecraft.memory.ram3=5402` | `4096` |
| `options.txt` | view 12, sim 12, FPS 120, тени, частицы все | view 8, sim 6, FPS 90, тени выкл., частицы уменьшены, mipmap 3 |
| `mods` | Distant Horizons 3.4.0 | убран в `mods-off` |
| `mods` | два одинаковых fabric-api (SHA-1 совпадал) | один, второй в `mods-off` |
| `config\sodium-options.json` | `cpu_render_ahead_limit 3`, потоки авто | `2`, `chunk_builder_threads 3` |

Distant Horizons выключен по вашему выбору: это самый большой потребитель памяти после heap.
`config\DistantHorizons.toml` тоже урезан (96 чанков, LOW, 2 потока) — если вернёте мод из
`mods-off`, он уже настроен под машину.

Шейдеры оставлены (`iris.properties`: `shaderPack=` пуст, `MakeUp-UltraFast` не активен).

## Как запустить

1. Открыть TLauncher — он прочитает `ram3=4096`.
2. В настройках профиля проверить, что память **4096 МБ**, а не 5402.
3. Запустить `hbm1211`.

## Если снова краш

- 4096 МБ может оказаться мало для 126 модов: попробуйте 3584 (меньше heap — больше нативной
  памяти, но чаще GC).
- Если повторится тот же `insufficient memory`, закройте браузер и другие Java-процессы:
  у вас занято ~3,7 ГБ из 7,9 ГБ ещё до запуска игры.
- Файл подкачки на D: 4–12 ГБ — этого мало при 8 ГБ RAM; лучше поставить 8192–16384 МБ.

## Второй заход (08.12): «11 FPS» и sky-пак

Игрок сообщил «чутка поменял настройки, 11 фпс». Разбор:

- **FpsReducer** (`config/fpsreducer.json`): `idleFps: 10`, `reducingInBackground: true`,
  `reducingInGameMenu: true`, профиль Eco. В меню/настройках и при неактивном окне мод режет
  кадры до 10 — «11 FPS» в экране настроек это его работа, а не производительность игры.
  Проверять FPS нужно в мире, с окном в фокусе, по F3.
- **Hyper Realistic Sky** (283 МБ): 541 скайбокс из 541 не загрузился
  (`No key schemaVersion … No key type`), 554 исключения в `latest.log`. Пак несовместим с
  FabricSkyboxes 0.7.3 и не даёт ничего, кроме трафика и памяти. Убран в `resourcepacks-off`,
  запись удалена из `options.txt` (`options.txt.bak-sky`).
- Distant Horizons игрок вернул в `mods` сам; его `DistantHorizons.toml` остался урезанным
  (96 / LOW / 2 потока).
- В логе `Can't keep up!` встретился только на входе в мир (загрузка 21,4 с) и на выходе
  (сохранение), а не в игре; сессия в мире длилась 2,5 минуты.
- Добавлен `spark-1.10.53-fabric.jar` для реального профайлинга: `docs/audit/spark-profiling.md`.
- Две карты одновременно (JourneyMap + Xaero World Map) — лишняя нагрузка на CPU/RAM.

Серверный набор для Android/Termux: `dist/hbmnt-server-kit/` (Fabric 1.20.1, loader 0.20.1,
только серверные моды, `max-tick-time=-1`, `allow-flight=true`, `online-mode=false`).
Проверка на ПК прошла: `Done (49.860s)`, 64 мода, спавн сгенерирован за 40,8 с,
единственный ERROR — известный `No data fixer registered for anomaly`.
Описание набора — `docs/publish/server-kit.md`, zip 219 МБ в `dist/`.
Под телефон с 5 ГБ RAM набор настроен на heap 1.5 ГБ (`start-termux.sh`) и `max-players=4`:
при ~2.9 ГБ свободных 2 ГБ heap + нативная память не влезают.
Повторный прогон ровно с телефонной конфигурацией (`-Xms512M -Xmx1536M`, готовый мир):
`Done (2.206s)`, 66 модов, весь старт 25 с; мир-спавн дописан в `world/` (13 МБ).
