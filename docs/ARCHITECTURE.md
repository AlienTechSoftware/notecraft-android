# Architecture: NoteCraft for Android

Status: decisions recorded at seed time (desktop `notecraft` main e0a94313). Updated as the app grows.

## Decisions

1. **Touch-native UI in Kotlin and Jetpack Compose.** The desktop egui interface is not touch-native, so Android gets its own UI rather than a port of it.
2. **Rust engine shared with desktop.** Model, store, formats, search and ink come from the desktop `notecraft` repository as pinned git dependencies. Copies are never forked.
3. **Initial Kotlin code seeded from PR #858.** The Kotlin phone app from bearinmindcat's PR AlienTechSoftware/notecraft#858 is ported in with credit. It is not merged as-is. Its duplicated core logic is replaced with the shared Rust crates. The PR is not closed or merged from this repository.
4. **Repository layout follows wordcraft-android.** `apps/` for applications, `crates/` for thin Rust bindings, one Cargo workspace for engine bindings. Structure and conventions are borrowed; no WordCraft code or assets are used.
5. **Assets are shared and pinned.** Fonts, the demo notebook and the welcome notebook come from `notecraft-assets`, pinned by commit. They ship in the app package (offline first). Fonts are copied for now and may later come from `storytold/craft-launcher-assets`.
6. **Licence: MIT OR Apache-2.0**, the same as desktop NoteCraft.

## Module map (planned)

```
apps/notecraft-android/   Kotlin + Jetpack Compose app (Gradle)
crates/                   thin FFI bindings to the shared engine only
assets/brand/             app icons and brand images
```

## Milestones

1. Seed repository: README, licences, brand icons, this document.
2. APK builds in CI.
3. Port PR #858 code; its checks pass in this repository.
4. Welcome notebook loaded from `notecraft-assets`.
5. Editing, ink and search on the shared engine.
6. Accessibility pass.

## Known early issues

Two bug reports from before this repository was seeded remain open for reference: freeze on launch (#1), and unable to open anything (#2).
