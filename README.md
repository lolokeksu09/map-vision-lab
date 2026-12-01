# Map Vision Lab 0.1.0

Автономная Android-симуляция тактической карты. Использует только синтетические данные. Не взаимодействует с другими приложениями, не требует разрешений и не подключается к игровым серверам.

## Сборка

Требуются JDK 17, Android SDK 35 и Gradle 8.9. Откройте проект в Android Studio или выполните `gradle :app:assembleDebug` из корня. APK: `app/build/outputs/apk/debug/app-debug.apk`. Gradle wrapper не включён.

Для сборки Rust JNI дополнительно нужны Rust, Android NDK и cargo-ndk:

```sh
rustup target add aarch64-linux-android x86_64-linux-android
cargo install cargo-ndk --locked
cd native
cargo ndk -t arm64-v8a -t x86_64 -o ../app/src/main/jniLibs build --release
cd ..
gradle :app:assembleDebug
```

При отсутствии native-библиотеки приложение использует эквивалентный Kotlin-алгоритм. Интерфейс показывает активный движок.

## Проверка без Android SDK

```sh
kotlinc app/src/main/java/com/ventry/mapvision/Simulation.kt tools/SimulationCheck.kt -include-runtime -d /tmp/mapvision-check.jar
java -jar /tmp/mapvision-check.jar
```

## Ограничения

Видимость круговая, без учёта стен и высоты; монстры — статические учебные метки. Последняя позиция хранится 50 тиков (5 секунд). Проверен JVM-движок; сборка Android, Rust и запуск на устройстве в текущей среде не проверены.

## GitHub Actions

Workflow `.github/workflows/build.yml` runs on pushes to `main` and on manual dispatch. It compiles the Rust engine for ARM64 and x86_64, runs Rust and JVM tests, assembles a debug-signed APK, checks its signature and packaged native libraries, and uploads `MapVision-0.1.0-debug` with a SHA-256 checksum. Debug signing is for installation/testing only; it is not a stable release signing identity. No connection to Wild Rift or other applications is implemented.
