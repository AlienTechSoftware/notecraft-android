<p align="center">
  <a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.zh.md">中文</a> · <a href="README.ru.md">Русский</a> · <a href="README.ja.md">日本語</a> · <a href="README.fr.md">Français</a> · <b>Deutsch</b> · <a href="README.ar.md">العربية</a> · <a href="README.hi.md">हिन्दी</a> · <a href="README.ko.md">한국어</a> · <a href="README.tr.md">Türkçe</a> · <a href="README.fa.md">فارسی</a> · <a href="README.he.md">עברית</a> · <a href="README.ur.md">اردو</a>
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/brand/notecraft-social-dark.png">
    <img alt="NoteCraft für Android: die offizielle Android-Version von NoteCraft. Ein Clean-Room-Nachbau von OneNote für lokale Dateien und Synchronisation nach Ihren Regeln." src="assets/brand/notecraft-social-light.png" width="100%">
  </picture>
</p>

<h1 align="center">NoteCraft for Android</h1>

<p align="center">
  <b>Die offizielle Android-Version von <a href="https://github.com/AlienTechSoftware/notecraft">NoteCraft</a>.</b><br>
  Ein Clean-Room-Nachbau von OneNote für lokale Dateien und Synchronisation nach Ihren Regeln, jetzt auf Smartphones und Tablets.
</p>

<p align="center">
  <img alt="Rust engine" src="https://img.shields.io/badge/engine-Rust-b7410e?style=flat-square">
  <img alt="Kotlin and Jetpack Compose UI" src="https://img.shields.io/badge/UI-Kotlin%20%2B%20Compose-7f52ff?style=flat-square">
  <img alt="Licensed MIT or Apache-2.0, at your option" src="https://img.shields.io/badge/licence-MIT%20OR%20Apache--2.0-3b5bdb?style=flat-square">
  <img alt="Status: alpha" src="https://img.shields.io/badge/status-alpha-orange?style=flat-square">
</p>

<p align="center">
  <sub>Machen Sie mit in der <a href="https://discord.gg/63P7scMPyt">NoteCraft-Community auf Discord</a>. NoteCraft ist ein unabhängiges Open-Source-Projekt eines Drittanbieters. Es ist nicht mit Microsoft, ArtCraft, <a href="https://getartcraft.com/">getartcraft.com</a> oder dem ArtCraft-Discord verbunden und wird von keinem davon unterstützt oder gesponsert.</sub>
</p>

---

> Dies ist eine Übersetzung von [README.md](README.md). Wenn sie voneinander abweichen, gilt die englische Fassung.

## Was das ist

NoteCraft ist eine Notizbuch-App: Notizbücher, Abschnitte, Seiten, Bilder und Anlagen sind gewöhnliche Ordner und Dateien auf Ihrem Gerät. Es gibt keinen NoteCraft-Server und kein Konto. Wie Sie synchronisieren, entscheiden Sie.

Dieses Repository ist die offizielle Android-App. Sie ist zuerst für die Bedienung per Touch gemacht, für Tablets ebenso wie für Smartphones: Auf einem breiten Bildschirm stehen Notizbücher, Abschnitte und Seiten nebeneinander; auf einem Smartphone nehmen sie jeweils einen Bildschirm ein. Native Gesten, große Bedienelemente, Barrierefreiheit und die Einbindung in Android stehen an erster Stelle. Es ist nicht die Desktop-Oberfläche auf einem Telefon.

## Sprachen

Die App spricht Englisch, Arabisch, Chinesisch (vereinfacht), Französisch, Deutsch, Hebräisch, Hindi, Japanisch, Koreanisch, Persisch, Russisch, Spanisch, Türkisch und Urdu und folgt der Sprache des Telefons oder der App-Spracheinstellung von Android 13. Die Übersetzungen sind maschinell erstellt und warten auf Prüfung durch Muttersprachler; wie Sie helfen können, steht in [docs/LOCALIZATION.md](docs/LOCALIZATION.md).

## Status

Alpha. Die Kotlin-App und ihre Rust-Brücke werden in der CI als APKs gebaut (`.github/workflows/android.yml`); auf einem Gerät wurde die App noch nicht getestet. Bekannte frühe Fehler stehen in den offenen Issues.

## Architektur

- **Oberfläche:** Kotlin und Jetpack Compose, in `apps/notecraft-android/`.
- **Engine:** Die Rust-Crates für Modell, Speicherung, Formate, Suche, Freihand, OCR, Mathematik und Diagramme liegen in `crates/`. Sie wurden aus dem Desktop-Repository [notecraft](https://github.com/AlienTechSoftware/notecraft) bei Commit `1919f68b` kopiert; [NOTICE](NOTICE) hält die Herkunft fest. Beim Build wird nichts aus dem Desktop-Repository geholt. Die Android-App darf vom Desktop abweichen; Korrekturen, die beide brauchen, werden von Hand übertragen.
- **Assets:** Schriften, das Demo-Notizbuch und das Willkommens-Notizbuch kommen aus [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets), sind per Commit festgelegt und im App-Paket enthalten. Die App funktioniert offline.

Die Entscheidungen und Meilensteine stehen in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Bauen

Voraussetzungen:

- JDK 21.
- Das Android SDK mit Plattform 37.0 und NDK `29.0.14206865`.
- `cargo-ndk` (`cargo install cargo-ndk --locked`).
- Die in `rust-toolchain.toml` genannte Rust-Toolchain mit den Android-Zielen: `rustup target add aarch64-linux-android x86_64-linux-android`.

Klonen Sie die Assets einmal, beim festgelegten Commit:

```sh
git clone https://github.com/AlienTechSoftware/notecraft-assets .notecraft-assets
git -C .notecraft-assets checkout 2edf421d624ea6cc01ac81756a3316b40565ac60
```

Damit liegen sie dort, wo der Build sie sucht: im Repository-Stamm unter `.notecraft-assets/`. Um sie anderswo abzulegen, setzen Sie stattdessen `NOTECRAFT_ASSETS` auf diesen Ordner.

Dann, vom Repository-Stamm aus:

```sh
cargo test --workspace --locked        # die Tests der Rust-Engine und der Brücke
cd apps/notecraft-android
./gradlew :app:testDebugUnitTest :app:assembleRelease -Pnotecraft.abis=arm64-v8a
```

Gradle baut die native Bibliothek selbst: Seine Aufgabe `cargoBuild` führt `cargo ndk` aus und kopiert `libnotecraft_bridge.so` in die App. Sie kopieren keine `.so` von Hand. Der Ordner `jniLibs/` wird erzeugt und von Git ignoriert.

Die APK liegt unter `app/build/outputs/apk/release/`. Ohne `ANDROID_KEYSTORE` wird sie mit dem Debug-Schlüssel signiert.

Einige Engine-Tests lesen Dateien, die es nur im Desktop-Repository gibt (die Demo-Notizbücher, die OCR-Modelle, Beispielbilder). Sie sind mit Begründung als `#[ignore]` markiert und laufen im Desktop-Repository.

## Desktop und andere Plattformen

NoteCraft für den Desktop (Windows, macOS, Linux, FreeBSD) befindet sich in [AlienTechSoftware/notecraft](https://github.com/AlienTechSoftware/notecraft). Beide Apps lesen und schreiben dieselben Notizbuch-Dateien.

## Verwandte Repositories

- [notecraft](https://github.com/AlienTechSoftware/notecraft): Desktop-App und gemeinsame Rust-Engine.
- [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets): gemeinsame statische Assets.

## Lizenz

NoteCraft für Android steht nach Ihrer Wahl unter [MIT](LICENSE-MIT) oder [Apache-2.0](LICENSE-APACHE). Siehe [NOTICE](NOTICE).
