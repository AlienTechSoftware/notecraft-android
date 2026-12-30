---
name: nc-uiux-testing
description: Choose and write the right test for an Android UI change - JVM unit tests for the logic behind the screens, Rust tests for the engine and bridge, the emulator smoke test for startup, and device checks for pen, keyboard and TalkBack - and record what was checked by hand. Use when adding a feature or fixing a UI bug, and before claiming a UI change works.
license: MIT
metadata:
  version: "0.0.20261230"
  ported_from: "AlienTechSoftware/notecraft SKILLS/nc-uiux-testing (2026-11-02), adapted for this repository"
  related_skills: [nc-devx, nc-runtime-diagnostics, nc-design-editor]
---

# nc-uiux-testing - Proving a UI change works

## Choose the smallest reliable layer

| Layer | What it proves | Where | Run |
|---|---|---|---|
| Rust tests | engine commands, formats, the bridge JSON | `crates/*/src` and `crates/*/tests` | `cargo test --workspace --locked` |
| JVM unit tests | the Kotlin logic behind a screen: editing, spans, tables, ink hit tests, links, names, PDF layout | `apps/notecraft-android/app/src/test/` | `./gradlew :app:testDebugUnitTest` |
| Android Lint | resource and API misuse, missing translations | the app | `./gradlew :app:lintRelease` |
| Emulator smoke test | the APK installs, starts, adds the Welcome notebook, logs no fatal exception | `apps/notecraft-android/smoke.sh`, the `smoke` CI job | `bash apps/notecraft-android/smoke.sh <apk>` with an emulator running |
| Device check by hand | pen pressure, the S Pen, the on-screen and hardware keyboards, TalkBack, real performance | a phone or tablet | record it |

Prefer the lowest layer that can show the behaviour. Keep logic that needs testing out of
composables, in plain Kotlin classes (`PageEditor`, `SpanEdit`, `TableEdit`, `InkLayer`, `Links`),
so a JVM test can reach it.

## Rules

- **Test first for features and fixes.** Write the test for the acceptance criteria, see it fail,
  then make it pass. A bug fix gets a regression test whenever the behaviour can be tested.
- **No mocks.** Use the real classes and real data. The JVM tests use `org.json` and real
  temporary folders where they need files. Do not add mocks or test-only hooks to app code.
- **Tests own their state.** No shared folders, no order dependence.
- **The JVM has no Android.** `android.*` classes are stubs in JVM tests. Code that needs a
  `Context`, resources or the bridge library is not reachable there; that is a reason to keep logic
  apart from it, not to mock it.
- **Screenshots are evidence, not tests.** Do not commit golden images. When a change is visual,
  take a screenshot (`adb exec-out screencap -p > shot.png`) at a stated device size, theme and
  font scale, and look at it.
- **Say what was not run.** An emulator has no real pressure, no S Pen and a different keyboard.
  A claim about those needs a device, or it is recorded as not checked.

## Device checks worth repeating

- Phone portrait and a tablet or a wide window (the side-by-side layout).
- Light and dark theme; the largest font scale.
- TalkBack: every control has a spoken name; the main flows work without sight (issue 10).
- On-screen keyboard: it opens when a text field is focused and stays open while typing
  (issues 6, 7 and 9); composition (predictive text, IME languages) commits the right text.
- Pen: drawing does not open the keyboard; pressure shows.
- A right-to-left language and a pseudo-locale (see `nc-uiux-i18n`).

## Recording

Write down the command or the steps, the device or emulator (model, Android version, API level),
the build (version and variant), and the result. Put it in the pull request.
