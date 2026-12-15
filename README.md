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
  <sub>Join our community on <a href="https://discord.gg/KZfCj8SDr">NoteCraft Discord</a>. NoteCraft is an independent, third-party open-source project. It is not affiliated with, endorsed by or sponsored by Microsoft, ArtCraft, <a href="https://getartcraft.com/">getartcraft.com</a> or the ArtCraft Discord.</sub>
</p>

---

## What this is

NoteCraft is a notebook app: notebooks, sections, pages, pictures and attachments are ordinary folders and files on your device. There is no NoteCraft server or account. Sync is your choice.

This repository is the official Android app. It is designed for touch first and for tablets as well as phones: on a wide screen the notebooks, sections and pages sit side by side; on a phone they take one screen at a time. Native gestures, large targets, accessibility and Android platform integration come first. It is not the desktop interface on a phone.

## Status

Alpha. The Kotlin app and its Rust bridge build as APKs in CI (`.github/workflows/android.yml`); the app has not been tested on a device yet. Known early bugs are tracked in the open issues.

## Architecture

- **UI:** Kotlin and Jetpack Compose, in `apps/notecraft-android/`.
- **Engine:** Rust crates for the shared model, storage, formats, search and ink. These come from the desktop [notecraft](https://github.com/AlienTechSoftware/notecraft) repository as pinned dependencies, never as forked copies.
- **Assets:** fonts, the demo notebook, and the welcome notebook come from [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets), pinned by commit and shipped in the app package. The app works offline.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the decisions and milestones.

## Build

Requirements: JDK 21, the Android SDK (platform 37.0, NDK 29.0.14206865), `cargo-ndk`, and the Rust toolchain named in `rust-toolchain.toml`. Clone [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets) to `.notecraft-assets/` (or set `NOTECRAFT_ASSETS`), then:

```sh
rustup target add aarch64-linux-android
cargo test --workspace --locked
cd apps/notecraft-android
./gradlew :app:testDebugUnitTest :app:assembleRelease -Pnotecraft.abis=arm64-v8a
```

The APK is at `app/build/outputs/apk/release/`. Without `ANDROID_KEYSTORE` it is signed with the debug key.

## Desktop and other platforms

NoteCraft for desktop (Windows, macOS, Linux, FreeBSD) lives in [AlienTechSoftware/notecraft](https://github.com/AlienTechSoftware/notecraft). Both apps read and write the same notebook files.

## Related repositories

- [notecraft](https://github.com/AlienTechSoftware/notecraft): desktop app and shared Rust engine.
- [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets): shared static assets.

## License

NoteCraft for Android is dual-licensed under [MIT](LICENSE-MIT) or [Apache-2.0](LICENSE-APACHE), at your option. See [NOTICE](NOTICE).
