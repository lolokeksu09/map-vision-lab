# map-vision-lab — карта репозитория

Автономная Android-симуляция тактической карты на синтетических данных. Карта охватывает основные точки входа ветки `main`.

## Где искать по задаче

| Задача | С чего начать |
|---|---|
| Состояние и поведение симуляции | [MapViewModel.kt](app/src/main/java/com/ventry/mapvision/MapViewModel.kt) → [Simulation.kt](app/src/main/java/com/ventry/mapvision/Simulation.kt) → [SimulationTest.kt](app/src/test/java/com/ventry/mapvision/SimulationTest.kt) |
| Отображение карты | [MainActivity.kt](app/src/main/java/com/ventry/mapvision/MainActivity.kt) → [SimulationCheck.kt](tools/SimulationCheck.kt) |
| Нативный модуль и сборка APK | [lib.rs](native/src/lib.rs) → [Cargo.toml](native/Cargo.toml) → [build.yml](.github/workflows/build.yml) |

## Дерево ключевых файлов

- [.github/workflows/](.github/workflows)
  - [build.yml](.github/workflows/build.yml)
- [app/src/](app/src)
  - [main/java/com/ventry/mapvision/](app/src/main/java/com/ventry/mapvision)
    - [MainActivity.kt](app/src/main/java/com/ventry/mapvision/MainActivity.kt)
    - [MapViewModel.kt](app/src/main/java/com/ventry/mapvision/MapViewModel.kt)
    - [Simulation.kt](app/src/main/java/com/ventry/mapvision/Simulation.kt)
  - [test/java/com/ventry/mapvision/SimulationTest.kt](app/src/test/java/com/ventry/mapvision/SimulationTest.kt)
- [native/](native)
  - [Cargo.toml](native/Cargo.toml)
  - [src/lib.rs](native/src/lib.rs)
- [README.md](README.md)
- [tools/SimulationCheck.kt](tools/SimulationCheck.kt)

## Как продолжить работу

Чтобы посмотреть остальные отслеживаемые файлы выбранной части проекта, выполните из корня:

```sh
git ls-files -- app/src/main/java/com/ventry/mapvision
```

Структура сверена с коммитом `2696039d5dbb`. Чтобы найти добавленные, перенесённые и удалённые файлы после этой ревизии:

```sh
git diff --name-status --diff-filter=ADR -M 2696039d5dbb HEAD
```

При переносе указанного файла или появлении нового основного модуля обновите его маршрут в карте вместе с изменением.
