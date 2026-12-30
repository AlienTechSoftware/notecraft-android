# Agents contract: NoteCraft for Android

Rules for AI agents working in this repository. The desktop repository
(`AlienTechSoftware/notecraft`) has its own `AGENTS.md`; this one is for the Android app.

## What this is

The official Android app of NoteCraft: a Kotlin and Jetpack Compose UI
(`apps/notecraft-android/`) over the shared NoteCraft Rust engine (`crates/`), which was copied
from the desktop repository and is ported by hand. Notebooks are plain folders and files on the
device. See [`README.md`](README.md) and [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

## Working rules

- **Understand first.** Check the branch and status, read the code, the tests and the relevant
  skill below. State the problem and its likely cause before changing code.
- **Test first** for features and fixes: write the test for the acceptance criteria, see it fail,
  then make it pass.
- **No mocks.** Test with real code and real data (temporary folders, small fixtures).
- **Never crash.** No `unwrap`, `expect`, `panic` and friends outside tests in Rust; no `unsafe`.
  The bridge returns errors, never panics.
- **Everything the user changes on a page can be undone.** See `nc-design-editor`.
- **UI text is a string resource**, translated into all thirteen languages. See `nc-uiux-i18n`.
- **Honesty.** Mark what was verified and what was assumed. Never claim a build, a test, a device
  check or a platform that was not run.
- **Personal data.** No owner name, email or real notebook contents in tracked files.
- **Clean room.** Use only Microsoft's published specifications for anything OneNote.
- **Versions.** The version lives only in `[workspace.package]` in `Cargo.toml`, in step with the
  core NoteCraft release. Change it only when the owner says so, for that release.
- **Git.** One feature per branch, `<type>/<name>` (`feat fix docs test chore refactor perf ci
  build release`). Commit subjects `type(scope): what`. Do not commit, push, merge, tag or release
  without the owner's permission. Never skip or weaken a check to get past it.

## Checks

```sh
cargo fmt --all --check
cargo clippy --workspace --all-targets --locked -- -D warnings
cargo test --workspace --locked
cd apps/notecraft-android
./gradlew :app:testDebugUnitTest :app:lintRelease :app:assembleRelease -Pnotecraft.abis=arm64-v8a
```

CI (`.github/workflows/android.yml`) runs all of these, three APK builds and an emulator smoke
test. Setup and the quality levels are in `nc-devx`.

## Skills

The skills are in [`.claude/skills/`](.claude/skills). Claude Code loads them by name; other
agents can read the `SKILL.md` files. They were ported from the desktop repository's `SKILLS/` and
rewritten for this app. Use the smallest set that covers the task.

| Skill | Owns | Routes to |
|---|---|---|
| `nc-prod` | Product promises: local files, format parity, privacy, touch-first, accessible, free | everything else |
| `nc-arch-x-products` | This app as a shell over the shared core; the bridge contract; porting to and from the desktop | `nc-code-rust`, `nc-dom-ser` |
| `nc-code-rust` | Rust conventions in `crates/`: no panics, no unsafe, logging, tests, portability | `nc-arch-x-products` |
| `nc-dom-ser` | Pages, HTML and CMGFM, the bridge's block JSON, page properties, round trips | `nc-code-rust`, `nc-design-editor` |
| `nc-design-editor` | Every page edit goes through undo and redo | `nc-dom-ser`, `nc-uiux-drawing` |
| `nc-uiux-drawing` | Ink: pens, pressure, the S Pen, erasing, lasso, stored strokes | `nc-design-editor`, `nc-themes` |
| `nc-themes` | Colour tokens, light and dark, contrast, states | `nc-uiux-testing` |
| `nc-uiux-i18n` | String resources, the thirteen languages, pseudo-locales, per-app language | `nc-uiux-testing` |
| `nc-uiux-testing` | Which test layer proves a UI change; device checks; evidence | `nc-devx` |
| `nc-runtime-diagnostics` | Logcat, crashes, freezes and ANRs, evidence from users | `nc-prod`, `nc-code-rust` |
| `nc-devx` | Machine setup, daily commands, quality levels, CI jobs, Git conventions | `nc-release-signoff` |
| `nc-release-signoff` | Release gates, signing, install and upgrade checks, the release record | `nc-devx` |

For a substantial change, go in this order: `nc-prod`, `nc-arch-x-products`, the specialist
skill, then `nc-code-rust` or the Kotlin work, then `nc-uiux-testing`.
