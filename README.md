<p align="center">
  <img alt="NoteCraft for Android" src="assets/brand/notecraft-512.png" width="160">
</p>

<h1 align="center">NoteCraft for Android</h1>

<p align="center">
  A touch-optimized Android version of NoteCraft. A clean-room OneNote recreation for local files and sync on your terms.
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

This repository is the Android app. It is designed for touch first: large targets, native gestures, accessibility, and Android platform integration. It is not the desktop interface on a phone.

## Status

Alpha. The app is not usable yet. Early work is tracked in the open issues on this repository.

## Architecture

- **UI:** Kotlin and Jetpack Compose, in `apps/notecraft-android/`.
- **Engine:** Rust crates for the shared model, storage, formats, search and ink. These come from the desktop [notecraft](https://github.com/AlienTechSoftware/notecraft) repository as pinned dependencies, never as forked copies.
- **Assets:** fonts, the demo notebook, and the welcome notebook come from [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets), pinned by commit and shipped in the app package. The app works offline.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the decisions and milestones.

## Related repositories

- [notecraft](https://github.com/AlienTechSoftware/notecraft): desktop app and shared Rust engine.
- [notecraft-assets](https://github.com/AlienTechSoftware/notecraft-assets): shared static assets.

## License

NoteCraft for Android is dual-licensed under [MIT](LICENSE-MIT) or [Apache-2.0](LICENSE-APACHE), at your option. See [NOTICE](NOTICE).
