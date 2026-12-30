<p align="center">
  <b>English</b> · <a href="README.es.md">Español</a> · <a href="README.zh.md">中文</a> · <a href="README.ru.md">Русский</a> · <a href="README.ja.md">日本語</a> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <a href="README.ar.md">العربية</a> · <a href="README.hi.md">हिन्दी</a> · <a href="README.ko.md">한국어</a> · <a href="README.tr.md">Türkçe</a> · <a href="README.fa.md">فارسی</a> · <a href="README.he.md">עברית</a> · <a href="README.ur.md">اردو</a>
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/brand/notecraft-social-dark.png">
    <img alt="NoteCraft for Android: the official Android version of NoteCraft. A clean-room OneNote recreation for local files and sync on your terms." src="assets/brand/notecraft-social-light.png" width="100%">
  </picture>
</p>

<h1 align="center">NoteCraft for Android</h1>

<p align="center">
  <b>The official Android version of <a href="https://github.com/AlienTechSoftware/notecraft">NoteCraft</a>.</b><br>
  A clean-room OneNote recreation for local files and sync on your terms, now on phones and tablets.
</p>

<p align="center">
  <img alt="Rust engine" src="https://img.shields.io/badge/engine-Rust-b7410e?style=flat-square">
  <img alt="Kotlin and Jetpack Compose UI" src="https://img.shields.io/badge/UI-Kotlin%20%2B%20Compose-7f52ff?style=flat-square">
  <img alt="Licensed MIT or Apache-2.0, at your option" src="https://img.shields.io/badge/licence-MIT%20OR%20Apache--2.0-3b5bdb?style=flat-square">
  <img alt="Status: alpha" src="https://img.shields.io/badge/status-alpha-orange?style=flat-square">
</p>

<p align="center">
  <sub>Join our community on <a href="https://discord.gg/63P7scMPyt">NoteCraft Discord</a>. NoteCraft is an independent, third-party open-source project. It is not affiliated with, endorsed by or sponsored by Microsoft, ArtCraft, <a href="https://getartcraft.com/">getartcraft.com</a> or the ArtCraft Discord.</sub>
</p>

---

## What this is

NoteCraft is a notebook app: notebooks, sections, pages, pictures and attachments are ordinary folders and files on your device. There is no NoteCraft server or account. Sync is your choice.

This repository is the official Android app. It is designed for touch first and for tablets as well as phones: on a wide screen the notebooks, sections and pages sit side by side; on a phone they take one screen at a time. Native gestures, large targets, accessibility and Android platform integration come first. It is not the desktop interface on a phone.

## Languages

The app speaks English, Arabic, Chinese (Simplified), French, German, Hebrew, Hindi, Japanese, Korean, Persian, Russian, Spanish, Turkish and Urdu, following the phone's language or Android 13's per-app language setting. The translations are machine-made and wait for fluent reviewers; see [docs/LOCALIZATION.md](docs/LOCALIZATION.md) to help.

## Status

Alpha. The Kotlin app and its Rust bridge build as APKs in CI (`.github/workflows/android.yml`); the app has not been tested on a device yet. Known early bugs are tracked in the open issues.

## Architecture

- **UI:** Kotlin and Jetpack Compose, in `apps/notecraft-android/`.
- **Engine:** the Rust crates for the model, storage, formats, search, ink, OCR, maths and diagrams live in `crates/`. They were copied from the desktop [notecraft](https://github.com/AlienTechSoftware/notecraft) repository at commit `1919f68b`; [NOTICE](NOTICE) records the origin. Nothing is fetched from the desktop repository at build time. The Android app may diverge from desktop; fixes that should reach both are ported by hand.
- **Assets:** fonts, the demo notebook, and the welcome notebook come from [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets), pinned by commit and shipped in the app package. The app works offline.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the decisions and milestones.

## Build

Requirements:

- JDK 21.
- The Android SDK with platform 37.0 and NDK `29.0.14206865`.
- `cargo-ndk` (`cargo install cargo-ndk --locked`).
- The Rust toolchain named in `rust-toolchain.toml`, with the Android targets: `rustup target add aarch64-linux-android x86_64-linux-android`.

Clone the assets once, at the pinned commit:

```sh
git clone https://github.com/AlienTechSoftware/notecraft-assets .notecraft-assets
git -C .notecraft-assets checkout 2edf421d624ea6cc01ac81756a3316b40565ac60
```

This puts them where the build looks for them, at the repository root in `.notecraft-assets/`. To keep them elsewhere, set `NOTECRAFT_ASSETS` to that folder instead.

Then, from the repository root:

```sh
cargo test --workspace --locked        # the Rust engine and bridge tests
cd apps/notecraft-android
./gradlew :app:testDebugUnitTest :app:assembleRelease -Pnotecraft.abis=arm64-v8a
```

Gradle builds the native library itself: its `cargoBuild` task runs `cargo ndk` and copies `libnotecraft_bridge.so` into the app. You don't copy any `.so` by hand. The `jniLibs/` folder is generated and git-ignored.

The APK is at `app/build/outputs/apk/release/`. Without `ANDROID_KEYSTORE` it is signed with the debug key.

Some engine tests read desktop-only files (the demo notebooks, the OCR models, sample images). They are marked `#[ignore]` with the reason and run in the desktop repository.

## Desktop and other platforms

NoteCraft for desktop (Windows, macOS, Linux, FreeBSD) lives in [AlienTechSoftware/notecraft](https://github.com/AlienTechSoftware/notecraft). Both apps read and write the same notebook files.

## Related repositories

- [notecraft](https://github.com/AlienTechSoftware/notecraft): desktop app and shared Rust engine.
- [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets): shared static assets.

## License

NoteCraft for Android is dual-licensed under [MIT](LICENSE-MIT) or [Apache-2.0](LICENSE-APACHE), at your option. See [NOTICE](NOTICE).
