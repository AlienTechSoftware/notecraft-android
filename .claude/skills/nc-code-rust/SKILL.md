---
name: nc-code-rust
description: Write and review the Rust in this repository (crates/ - the bridge, bindgen, and the engine crates copied from the desktop) to the project's conventions - no panics, no unsafe, logging through the log crate, tests with real data, rustfmt and clippy clean - and keep copied crates portable back to the desktop.
license: MIT
metadata:
  version: "0.0.20261230"
  ported_from: "AlienTechSoftware/notecraft SKILLS/nc-code-rust (2026-10-24), adapted for this repository"
  related_skills: [nc-arch-x-products, nc-dom-ser, nc-devx]
---

# nc-code-rust - Rust in NoteCraft for Android

## Job to be done

Make Rust changes that build on the host and for Android, never take the app down, pass rustfmt
and clippy, and can be ported to the desktop repository without rework.

## The crates

| Crate | Package | Role |
|---|---|---|
| `crates/bridge` | `notecraft-android-bridge` | The library the Kotlin app loads (`libnotecraft_bridge.so`). UniFFI exports. The only crate written for Android. |
| `crates/bindgen` | `notecraft-android-bindgen` | Runs UniFFI's Kotlin generator at build time. Host only. |
| `crates/model`, `formats`, `store`, `engine`, `search`, `ink`, `math`, `diagram`, `ocr`, `setup`, `voice-core` | `notecraft-*`, `craft-voice-core` | Copied from the desktop repository at `1919f68b` (see `NOTICE`). |

`default-members` is the bridge only, so a bare `cargo build` builds what the app ships. Use
`--workspace` for tests and lints.

## Rules (from the code, not from habit)

1. **Formatting is `rustfmt.toml`:** `max_width = 150`, `use_small_heuristics = "Max"`, the default
   four-space indent. Do not reformat copied crates by hand to another style; run `cargo fmt --all`.
2. **Never crash.** Every library crate starts with
   `#![deny(clippy::unwrap_used, clippy::expect_used, clippy::panic, clippy::unimplemented, clippy::todo, clippy::unreachable)]`
   (ink, ocr, search and setup do not yet; do not loosen the ones that do). `clippy.toml` allows
   these in tests only. Return `Result` for anything that touches files, user input or the
   platform.
3. **No unsafe.** `[workspace.lints.rust] unsafe_code = "forbid"`. Every crate opts in with
   `[lints] workspace = true`; a new crate does too.
4. **The bridge catches what escapes.** A bridge function returns `Result<_, CoreError>` and runs
   its work inside `guard`, which turns a panic into a `CoreError`. A poisoned lock is taken anyway
   because the session holds no half-made state between commands. Keep both properties when you
   add a call.
5. **Errors are words for the user.** `CoreError` messages reach the screen through
   `NoteCraftEngine.call`. Write them as a short sentence the user can act on. Put paths and
   technical detail in the log, not in the message.
6. **Log, never print.** Use `log::info!`, `warn!`, `error!`, `debug!`. On Android the bridge
   initialises `android_logger` with tag `NoteCraft` at `Info` (`init_logging` in `lib.rs`), so
   `adb logcat -s NoteCraft` shows it. `println!` and `eprintln!` go nowhere on a phone.
7. **No mocks.** Test with the real code and real data: real temporary folders, small checked-in
   fixtures, the shared block model. Do not add mocks, stubs or test-only hooks to product code.
8. **Tests that need desktop files are ignored, with the reason.** Some copied tests read the
   desktop's demo notebooks, OCR models or samples, which are not in this repository. They carry
   `#[ignore = "needs desktop-repo files ..."]` and run in the desktop repository. Do not delete
   them, and do not copy the desktop's large files in to make them run.
9. **Keep copied crates portable.** A change to a copied crate is a change the desktop will want.
   Keep it free of Android-only assumptions. If one is unavoidable, gate it with
   `#[cfg(target_os = "android")]` and say so in the pull request. Name the desktop commit when you
   port from there.
10. **Exact pins stay exact.** `ratex-*`, `mermaid-rs-renderer` and `resvg` are pinned with `=` to
    match the desktop. Move them only together with the desktop.
11. **The toolchain is pinned** in `rust-toolchain.toml` (`1.100.1`, with clippy and rustfmt).
    `rust-version` in `Cargo.toml` (`1.95`) is the floor. Raise the pin in a change of its own.

## File and code shape

- Module docs (`//!`) say what the module is for and its invariants.
- Order: docs, imports (std, external, workspace, crate), constants, the main type, helpers,
  `#[cfg(test)] mod tests` at the bottom.
- Comments say why, not what. Update docs in the same change as the code.
- Names: `snake_case` functions, `PascalCase` types, `SCREAMING_SNAKE_CASE` constants,
  `{Domain}Error` for error types.

## Before you finish

```sh
cargo fmt --all --check
cargo clippy --workspace --all-targets --locked -- -D warnings
cargo test --workspace --locked
```

On Linux the workspace needs `libwayland-dev libxkbcommon-dev pkg-config` (the copied `setup`
crate's file dialogs). A bridge change also needs an APK build, because the Kotlin bindings are
regenerated from the library (see `nc-devx`). CI runs all of these; the `checks` job runs the
first two.
