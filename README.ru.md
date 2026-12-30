<p align="center">
  <a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.zh.md">中文</a> · <b>Русский</b> · <a href="README.ja.md">日本語</a> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <a href="README.ar.md">العربية</a> · <a href="README.hi.md">हिन्दी</a> · <a href="README.ko.md">한국어</a> · <a href="README.tr.md">Türkçe</a> · <a href="README.fa.md">فارسی</a> · <a href="README.he.md">עברית</a> · <a href="README.ur.md">اردو</a>
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/brand/notecraft-social-dark.png">
    <img alt="NoteCraft для Android: официальная версия NoteCraft для Android. Чистая реконструкция OneNote для локальных файлов и синхронизации на ваших условиях." src="assets/brand/notecraft-social-light.png" width="100%">
  </picture>
</p>

<h1 align="center">NoteCraft for Android</h1>

<p align="center">
  <b>Официальная версия <a href="https://github.com/AlienTechSoftware/notecraft">NoteCraft</a> для Android.</b><br>
  Чистая реконструкция OneNote для локальных файлов и синхронизации на ваших условиях — теперь на телефонах и планшетах.
</p>

<p align="center">
  <img alt="Rust engine" src="https://img.shields.io/badge/engine-Rust-b7410e?style=flat-square">
  <img alt="Kotlin and Jetpack Compose UI" src="https://img.shields.io/badge/UI-Kotlin%20%2B%20Compose-7f52ff?style=flat-square">
  <img alt="Licensed MIT or Apache-2.0, at your option" src="https://img.shields.io/badge/licence-MIT%20OR%20Apache--2.0-3b5bdb?style=flat-square">
  <img alt="Status: alpha" src="https://img.shields.io/badge/status-alpha-orange?style=flat-square">
</p>

<p align="center">
  <sub>Присоединяйтесь к нашему сообществу в <a href="https://discord.gg/63P7scMPyt">Discord NoteCraft</a>. NoteCraft — независимый сторонний проект с открытым исходным кодом. Он не связан с Microsoft, ArtCraft, <a href="https://getartcraft.com/">getartcraft.com</a> или Discord ArtCraft и не одобрен и не спонсируется ими.</sub>
</p>

---

> Это перевод [README.md](README.md). Если они расходятся, актуальна английская версия.

## Что это

NoteCraft — приложение для блокнотов: блокноты, разделы, страницы, изображения и вложения — это обычные папки и файлы на вашем устройстве. Нет ни сервера NoteCraft, ни учётной записи. Как синхронизировать — решаете вы.

Этот репозиторий — официальное приложение для Android. Оно создано прежде всего для сенсорного управления, для планшетов так же, как для телефонов: на широком экране блокноты, разделы и страницы стоят рядом, на телефоне — по одному экрану за раз. На первом месте — родные жесты, крупные элементы, доступность и интеграция с Android. Это не настольный интерфейс на телефоне.

## Языки

Приложение говорит на английском, арабском, китайском (упрощённом), французском, немецком, иврите, хинди, японском, корейском, персидском, русском, испанском, турецком и урду и следует языку телефона или настройке языка приложения в Android 13. Переводы сделаны машиной и ждут проверки носителями языка; как помочь, описано в [docs/LOCALIZATION.md](docs/LOCALIZATION.md).

## Состояние

Альфа. Приложение на Kotlin и его мост на Rust собираются в APK в CI (`.github/workflows/android.yml`); на устройстве приложение ещё не проверялось. Известные ранние ошибки собраны в открытых задачах.

## Архитектура

- **Интерфейс:** Kotlin и Jetpack Compose, в `apps/notecraft-android/`.
- **Движок:** крейты Rust для модели, хранения, форматов, поиска, рукописного ввода, OCR, математики и диаграмм находятся в `crates/`. Они скопированы из настольного репозитория [notecraft](https://github.com/AlienTechSoftware/notecraft) на коммите `1919f68b`; происхождение записано в [NOTICE](NOTICE). Во время сборки из настольного репозитория ничего не загружается. Приложение для Android может расходиться с настольным; исправления, нужные обоим, переносятся вручную.
- **Ресурсы:** шрифты, демонстрационный и приветственный блокноты берутся из [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets), закреплены по коммиту и входят в пакет приложения. Приложение работает без сети.

Решения и этапы описаны в [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Сборка

Требования:

- JDK 21.
- Android SDK с платформой 37.0 и NDK `29.0.14206865`.
- `cargo-ndk` (`cargo install cargo-ndk --locked`).
- Набор инструментов Rust, указанный в `rust-toolchain.toml`, с целями Android: `rustup target add aarch64-linux-android x86_64-linux-android`.

Один раз клонируйте ресурсы на закреплённом коммите:

```sh
git clone https://github.com/AlienTechSoftware/notecraft-assets .notecraft-assets
git -C .notecraft-assets checkout 2edf421d624ea6cc01ac81756a3316b40565ac60
```

Так они окажутся там, где их ищет сборка, — в корне репозитория в `.notecraft-assets/`. Чтобы хранить их в другом месте, задайте `NOTECRAFT_ASSETS` с путём к этой папке.

Затем из корня репозитория:

```sh
cargo test --workspace --locked        # тесты движка и моста на Rust
cd apps/notecraft-android
./gradlew :app:testDebugUnitTest :app:assembleRelease -Pnotecraft.abis=arm64-v8a
```

Gradle сам собирает нативную библиотеку: его задача `cargoBuild` запускает `cargo ndk` и копирует `libnotecraft_bridge.so` в приложение. Копировать `.so` вручную не нужно. Папка `jniLibs/` создаётся автоматически и игнорируется Git.

APK находится в `app/build/outputs/apk/release/`. Без `ANDROID_KEYSTORE` он подписывается отладочным ключом.

Некоторые тесты движка читают файлы, которые есть только в настольном репозитории (демонстрационные блокноты, модели OCR, примеры изображений). Они помечены `#[ignore]` с указанием причины и выполняются в настольном репозитории.

## Настольная версия и другие платформы

NoteCraft для компьютеров (Windows, macOS, Linux, FreeBSD) находится в [AlienTechSoftware/notecraft](https://github.com/AlienTechSoftware/notecraft). Оба приложения читают и записывают одни и те же файлы блокнотов.

## Связанные репозитории

- [notecraft](https://github.com/AlienTechSoftware/notecraft): настольное приложение и общий движок на Rust.
- [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets): общие статические ресурсы.

## Лицензия

NoteCraft для Android распространяется по лицензии [MIT](LICENSE-MIT) или [Apache-2.0](LICENSE-APACHE) на ваш выбор. См. [NOTICE](NOTICE).
