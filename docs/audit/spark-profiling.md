# Профайлинг клиента через spark

spark уже лежит в инстансе: `mods/spark-1.10.53-fabric.jar` (Fabric 1.20.1).
Он работает и на клиенте (в одиночной игре), и на сервере.

## Важно перед замерами

1. **FpsReducer искажает цифры.** В `config/fpsreducer.json` стоит `idleFps: 10`,
   `reducingInBackground: true`, `reducingInGameMenu: true`. В меню, настройках и при
   неактивном окне мод режет FPS до 10 — отсюда «11 FPS». На время замеров либо
   закрой настройки и кликни по окну игры, либо выключи мод (`"enableFpsReducer": false`).
2. Замеряй через 2–3 минуты после входа в мир: первые минуты идёт генерация чанков,
   LOD-ов Distant Horizons и карты Xaero — это не показатель.
3. Смотри F3, не переключая окно.

## Быстрые команды

| Команда | Что показывает |
|---|---|
| `/spark tps` | TPS и MSPT серверного потока (в одиночной — встроенного сервера) |
| `/spark health` | CPU, память, средние тики, GC |
| `/spark heapsummary` | из чего состоит heap (кто держит память) |
| `/spark gc` | принудительный GC (сравнить паузы) |

## Профайлер: два потока по очереди

В мире, окно в фокусе, стоим на месте ~5 секунд:

```
/spark profiler start --timeout 60 --thread "Render thread"
```

Подождать 60 секунд (можно ходить/крутить камеру), затем:

```
/spark profiler stop
```

spark выдаст ссылку — открыть в браузере. Повторить для серверного потока:

```
/spark profiler start --timeout 60 --thread "Server thread"
/spark profiler stop
```

Аллокации (кто мусорит и вызывает GC-паузы):

```
/spark profiler start --alloc --timeout 60 --thread "Render thread"
/spark profiler stop
```

## Как читать результат

- Большой процент в `sodium`/`iris`/`gl_render` на Render thread → упираемся в GPU/рендер:
  дальность, шейдеры, DH, текстурные паки.
- Большой процент в `distanthorizons` → LOD-генерация; подождать или уменьшить радиус.
- `xaeroworldmap`/`journeymap` → генерация карты; подождать или оставить одну карту.
- `com.hbm` на Server thread → машины, радиация, взрывы, генерация структур HBM.
- Много времени в `java.lang.Object.clone`/`GC` → память/аллокации; смотреть `--alloc`.
- Render thread почти всё время `park`/`sleep` → кадры ограничены (VSync, maxFps, FpsReducer),
  а не производительностью.

## Если нужен сервер

Тот же spark можно положить в `mods` серверного набора и мерить `/spark tps`,
`/spark profiler start --timeout 60` (там по умолчанию серверный поток).
