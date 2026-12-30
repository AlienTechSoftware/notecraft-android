---
name: nc-arch-x-products
description: NoteCraft for Android as one product shell over the shared NoteCraft core. Use for any change that crosses the Kotlin and Rust boundary (crates/bridge, the UniFFI bindings, engine/NoteCraftEngine.kt), changes what Kotlin owns versus what Rust owns, ports a fix to or from the desktop notecraft repository, or touches the notebook format, the Welcome notebook or the assets pin.
license: MIT
metadata:
  version: "0.0.20261230"
  ported_from: "AlienTechSoftware/notecraft SKILLS/nc-arch-x-products (2026-12-11), adapted for this repository"
  related_skills: [nc-code-rust, nc-dom-ser, nc-devx, nc-release-signoff]
---

# nc-arch-x-products - One core, this app is a shell

## Job to be done

Keep NoteCraft for Android one product with the desktop app underneath. The Android app has the
UI that fits a phone or tablet. The parts that must match the desktop (the model, the notebook
format, the engine commands, the Welcome notebook) stay in the shared Rust core.

Use this skill for any change that adds or changes a bridge call, moves logic between Kotlin and
Rust, ports work to or from the desktop repository, or changes what the APK ships.

## Where this repository sits

| Product | Repository | Shell | Final build |
|---|---|---|---|
| Desktop (Windows, macOS, Linux, FreeBSD) and the web demo | `AlienTechSoftware/notecraft` | egui | Cargo, the desktop packaging workflow |
| **Android (phone and tablet)** | **this repository** | **Kotlin and Jetpack Compose** | **Gradle, `.github/workflows/android.yml` and `release.yml`** |
| iOS | `notecraft-ios` | Swift | Xcode |

The desktop repository also holds an older egui Android build (`android/` there). This app is the
official Android app. Do not port egui UI code into it.

## The rules

1. **One core.** Model, engine, formats, store, search, ink, math, diagrams and OCR are the Rust
   crates in `crates/`. They hold no Kotlin and no UI code.
2. **The core is a copy, ported by hand.** `crates/` was copied from the desktop repository at
   commit `1919f68b` (see `NOTICE`). Nothing is fetched from the desktop at build time. A fix that
   both apps need is made in one repository and ported to the other by hand, with the source
   commit named in the commit message (for example `(notecraft#1010)`).
3. **One notebook format.** A notebook made here opens the same on the desktop, and the reverse.
   A format change is a core change; make it in the desktop repository first, or port it there in
   the same release. Never let the Android copy of `crates/formats` or `crates/store` write
   something the desktop cannot read. See `nc-dom-ser`.
4. **The bridge is the seam.** Kotlin reaches the core only through `crates/bridge`
   (`notecraft-android-bridge`). UniFFI generates the Kotlin bindings at build time
   (`crates/bindgen`, Gradle task `uniffiBindgen<Variant>`). The Kotlin side wraps them in
   `engine/NoteCraftEngine.kt`. No other Kotlin file calls the generated `core` package.
5. **The bridge stays thin.** Every user action is an engine command (`NoteCraftCore.run` with a
   command name and JSON parameters). A page goes to Kotlin as the shared block model (`blocks`).
   Add a dedicated bridge function only for what a command cannot carry well (binary data, a
   rendered picture, a file the platform hands over). Logic that grows on the Kotlin side only is
   a second core. Before adding page, text or file rules in Kotlin, check whether the engine
   already has them.
6. **Nothing crosses the bridge as a crash.** Every bridge function returns `Result<_, CoreError>`.
   `guard` catches a panic that escapes the engine. The crate denies `unwrap`, `expect`, `panic`,
   `todo`, `unimplemented` and `unreachable`. On the Kotlin side `NoteCraftEngine.call` turns a
   `CoreException` into an `EngineException` with a message for the user.
7. **Calls are slow.** A bridge call reads and writes files. Kotlin runs it off the main thread
   (the view model's `io { }` helper), never in a composable body.
8. **Offline first.** The APK ships complete: the native library, the Welcome notebook (both
   `html` and `cmgfm` editions, packed by the `WelcomeAsset` Gradle task), the KaTeX faces and the
   shared fonts. Nothing core is downloaded on demand.
9. **Assets are pinned.** `notecraft-assets` is pinned by commit in `NOTECRAFT_ASSETS_REF`
   (`.github/workflows/android.yml`) and in the README. Move both in one change, in step with the
   desktop's pin.
10. **Undecided is undecided.** Do not choose an owner, a bridge scope, or a retirement date for
    the egui Android build that the owner has not chosen. Record the question and ask.

## Where code goes

| What | Where |
|---|---|
| Shared behaviour, the format, engine commands | `crates/*`, and the desktop repository |
| Calls the app needs that a command cannot carry | `crates/bridge/src/*.rs` (UniFFI `#[uniffi::export]`) |
| The Kotlin face of the bridge | `apps/notecraft-android/app/src/main/java/.../engine/` |
| Screens, gestures, Android services (share, widgets, PDF, recording) | `.../ui/` and `MainActivity.kt` |
| Android-only Rust (storage folders, logging to logcat) | `crates/bridge`, behind `#[cfg(target_os = "android")]` where it must not build on the host |

Kotlin files have no platform suffix: the whole app is Android. The `<feature>.<platform>.rs`
rule of the desktop repository applies only to the Rust crates, if one of them needs an Android
branch that the desktop also builds.

## The bridge contract

- The exported surface is the `#[uniffi::export]` items in `crates/bridge/src/`. The crate docs
  (`lib.rs`) describe it. Name every new call there, with its types and its errors.
- Text, time and file rules stay in the core. Kotlin passes values (paths, offsets, JSON
  parameters) and shows results.
- A bridge change needs a green `cargo test --workspace --locked` and a build of the APK, because
  the Kotlin bindings are regenerated from the library and a renamed call fails only at that step.
- Keep `crates/bridge` buildable on the host. The Rust tests run on the CI runner, not on Android.

## Checklist for a cross-product change

1. Name the products affected: this app only, or the desktop too.
2. Core first: write the shared behaviour and its test in `crates/*` before the Kotlin.
3. If the change crosses the bridge, name the new or changed call.
4. If the format or the engine changes, name the desktop commit it matches or the desktop change
   that must follow, and say so in the pull request.
5. Check that the Welcome notebook still opens (the emulator smoke test checks first use).
6. Report what was built and run, with the exact commands. Do not claim a build that was not run.

## Open decisions (owner)

1. Is the desktop repository's egui Android build retired, and when?
2. Who reviews bridge changes?
3. How much of this app's Kotlin is shared with the iOS shell, if any?
