---
name: nc-runtime-diagnostics
description: Diagnose NoteCraft for Android failures from runtime evidence - logcat (Kotlin and Rust both log under the tag NoteCraft), crashes, freezes and ANRs, the notebooks folder on the device, the smoke test's report, and bug reports from users - while keeping the user's notes and paths private. Use for "it freezes", "it cannot open anything", a crash report, or before adding logging.
license: MIT
metadata:
  version: "0.0.20261230"
  ported_from: "AlienTechSoftware/notecraft SKILLS/nc-runtime-diagnostics (2026-11-01), adapted for this repository"
  related_skills: [nc-prod, nc-code-rust, nc-devx, nc-uiux-testing]
---

# nc-runtime-diagnostics - What happened on the phone

## Job to be done

Find out why the app failed on a real device or an emulator, from evidence, not guesses, and
report what was observed, what was inferred and what is still unknown.

The desktop app has a log file, telemetry sessions and collection levels. **The Android app has
none of these.** Its only runtime record is logcat. Do not ask a user for `notecraft.log`, a
telemetry folder or a session ID.

## Where the evidence is

| Evidence | How to get it |
|---|---|
| App log (Kotlin `Log.w(TAG, ...)` with `TAG = "NoteCraft"`, and Rust `log::*` through `android_logger`, tag `NoteCraft`, level Info and up) | `adb logcat -s NoteCraft` |
| Crashes (uncaught Kotlin exceptions) | `adb logcat -s AndroidRuntime:E`, look for `FATAL EXCEPTION` |
| Native crashes (the Rust library) | `adb logcat -s DEBUG libc` (tombstone summary) |
| Freezes (ANR, the main thread blocked for 5 s) | `adb logcat -s ActivityManager` for "ANR in com.alientechsoftware.notecraft"; the full traces are in `adb bugreport` |
| A panic caught by the bridge | `caught a panic in the bridge: ...` under tag `NoteCraft`; the user sees a `CoreError` message instead of a crash |
| The notebooks folder | `/storage/emulated/0/Android/data/com.alientechsoftware.notecraft/files/NoteCraft` (`adb shell ls ...`); the debug build's package ends in `.debug` |
| The app's private files and settings | `adb shell run-as com.alientechsoftware.notecraft.debug ls files` (debug builds only) |
| CI's first-launch evidence | the `smoke-report` artifact of the Android workflow: `report.txt`, `logcat.txt`, `first-launch.png` |

## Fast triage

1. **Identify the build.** Version (`adb shell dumpsys package com.alientechsoftware.notecraft | grep versionName`),
   release or debug, where it came from (a GitHub release, a CI artifact, a local build), the
   device, the Android version, and whether the pen or keyboard was involved.
2. **Reproduce with logcat open.** Clear it first (`adb logcat -c`), reproduce once, then save
   `adb logcat -d > logcat.txt`.
3. **Read from app start to the failure:** the `NoteCraft` lines (the notebooks folder it chose,
   engine calls that failed), then `AndroidRuntime`, `ActivityManager` and native crash lines.
4. **Freeze or ANR:** look for work on the main thread. Bridge calls read and write files and must
   run in the view model's `io { }`, never in a composable or on the main thread. A lock held
   across a slow call is the next suspect.
5. **"Cannot open anything":** check the notebooks folder exists and holds the Welcome notebook,
   then the engine error under `NoteCraft` for the open call, then the intent and URI if the open
   came from another app.
6. **Write the report:** observed (with log lines), inferred, unknown, and the exact commands.

## Rules for adding diagnostics

- Log with the tag `NoteCraft` in Kotlin and `log::` macros in Rust. Never `println!`.
- Log failures at `warn` or `error` with what failed, not the user's content. No page text, no
  notebook titles, no clipboard contents. Prefer a path relative to the notebooks folder.
- A failure to log must never stop the app opening or saving.
- User-facing errors are short sentences without paths; technical detail goes in the log.
- NoteCraft uploads nothing. Do not add crash reporting, analytics or remote logging without the
  owner's approval (see `nc-prod`).

## Evidence from users

- Ask for the steps, the device, the Android version and the app version first. Ask for logcat
  only when needed, and explain how (developer options and `adb`, or a bug report).
- Logcat can contain other apps' data and the user's paths. Read it before quoting it, keep only
  the NoteCraft lines and the crash, and redact names and paths in anything you post publicly.
- Never ask for a user's notebook. If a damaged page is the cause, ask for a minimal copy they
  choose to share.

## Completion checklist

- [ ] Build, device and Android version identified.
- [ ] Logcat captured from start to failure, and the relevant lines quoted.
- [ ] Observed facts, inferences and unknowns kept apart.
- [ ] Anything shared publicly checked for personal data.
- [ ] A fix has a test (JVM, Rust, or the smoke test) and the CI gate is green.
