---
name: nc-devx
description: Set up a machine for NoteCraft for Android and run its checks - JDK 21, the Android SDK and NDK, cargo-ndk, the pinned Rust, the pinned notecraft-assets checkout - plus the daily commands (Rust tests, Kotlin tests, Android Lint, APK builds, installing on a device), the quality levels, and what each CI job checks. Use when a build or check fails locally, before a commit or push, or when CI disagrees with your machine.
license: MIT
metadata:
  version: "0.0.20261230"
  ported_from: "AlienTechSoftware/notecraft SKILLS/nc-devx, rewritten for this repository"
  related_skills: [nc-code-rust, nc-uiux-testing, nc-release-signoff]
---

# nc-devx - Build, check and run NoteCraft for Android

## One-time setup

| Tool | Version | Notes |
|---|---|---|
| JDK | 21 | Gradle needs 17 or later. `JAVA_HOME` wins over `PATH`: if `java -version` says 21 but Gradle says "configured to use JVM 11", fix `JAVA_HOME`. |
| Android SDK | platform `android-37.0` | `compileSdk = 37`, `targetSdk = 36`, `minSdk = 26` in `app/build.gradle.kts` |
| Android NDK | `29.0.14206865` | `ndkVersion` in `app/build.gradle.kts`; CI reads both values from that file |
| Rust | the channel in `rust-toolchain.toml` (`1.100.1`, with clippy and rustfmt) | rustup installs it on first use |
| Rust Android targets | `aarch64-linux-android`, `x86_64-linux-android` (and `armv7-linux-androideabi` for 32-bit) | `rustup target add ...` |
| cargo-ndk | 4.x | `cargo install cargo-ndk --locked` |
| notecraft-assets | the commit in `NOTECRAFT_ASSETS_REF` (`.github/workflows/android.yml`) | see below |

Point Gradle at the SDK with `ANDROID_HOME` or `apps/notecraft-android/local.properties`
(`sdk.dir=...`, not tracked). On Windows the SDK is usually `%LOCALAPPDATA%\Android\Sdk`.

The assets (Welcome notebook, KaTeX faces, fonts) are cloned once and checked out at the pin:

```sh
git clone https://github.com/AlienTechSoftware/notecraft-assets .notecraft-assets
git -C .notecraft-assets checkout <NOTECRAFT_ASSETS_REF>
```

`.notecraft-assets/` is git-ignored. `NOTECRAFT_ASSETS` points the build elsewhere. When the pin
moves, check out the new commit, or the local APK ships older assets than CI's.

On Linux the Rust workspace also needs `libwayland-dev libxkbcommon-dev pkg-config` (the copied
`setup` crate).

## Daily commands

From the repository root:

```sh
cargo fmt --all --check
cargo clippy --workspace --all-targets --locked -- -D warnings
cargo test --workspace --locked
```

From `apps/notecraft-android`:

```sh
./gradlew :app:testDebugUnitTest                                  # Kotlin unit tests (JVM)
./gradlew :app:lintRelease -Pnotecraft.abis=arm64-v8a             # Android Lint; fails on errors
./gradlew :app:assembleRelease -Pnotecraft.abis=arm64-v8a         # release APK
./gradlew :app:installDebug -Pnotecraft.abis=arm64-v8a            # debug build on a connected phone
```

- `-Pnotecraft.abis` picks the native ABIs (default `arm64-v8a,x86_64`). One ABI builds faster.
  Use `x86_64` for an emulator.
- Gradle builds the Rust library itself (`cargoBuild<Variant>` runs `cargo ndk`), generates the
  Kotlin bindings (`uniffiBindgen<Variant>`), packs the Welcome notebook (`welcomeAsset<Variant>`)
  and copies the fonts. Never copy a `.so` by hand; `jniLibs/` is generated and ignored.
- Without `ANDROID_KEYSTORE` a release APK is signed with the debug key. It installs, but it
  cannot update a release-signed install.
- The debug build's package is `com.alientechsoftware.notecraft.debug`, so it installs beside a
  release build.
- The version comes from `[workspace.package] version` in `Cargo.toml`; Gradle derives
  `versionName` and `versionCode` (MAJOR*1000000 + MINOR*1000 + PATCH). Do not set them in Gradle.

## Quality levels

| Level | When | What |
|---|---|---|
| L0 | after each task | rustfmt, clippy and tests for the crates you changed; the Kotlin unit tests if you changed Kotlin |
| L1 | before a commit | L0 for everything you changed, plus `:app:lintRelease` when you changed Kotlin, resources or Gradle |
| L2 | before a push | the full local set above and an APK build; the smoke test on an emulator when startup, storage or the Welcome notebook changed |
| L3 | pull request | the Android workflow (below) must be green |
| L4 | release | `nc-release-signoff` |

Never skip a failing check, never push while CI is red, and report the exact commands you ran
and their results.

## CI (`.github/workflows/android.yml`)

| Job | What it checks | Time |
|---|---|---|
| `checks` | actionlint (workflow files, with shellcheck at warning level), rustfmt, clippy with `-D warnings` | a few minutes |
| `apk` (arm64, arm32, x86_64) | builds each release APK; arm64 also runs `cargo test --workspace`, the Kotlin unit tests and Android Lint, and uploads the lint report | 5 to 8 minutes |
| `smoke` | installs the x86_64 APK on an API 35 emulator, starts it, checks the Welcome notebook appears and no fatal exception is logged (`apps/notecraft-android/smoke.sh`) | a few minutes |

Pull requests build with the debug key and see no secrets. Pushes to `main` and manual runs use
the `android-signing` environment and fail if its keystore secrets are missing. `release.yml`
reuses `android.yml` (`workflow_call`) to build the signed APKs for a release.

Dependabot (`.github/dependabot.yml`) opens weekly grouped updates for GitHub Actions and Gradle.
Cargo is left out on purpose: the engine crates follow the desktop's pins.

## Git

- Branch names: `<type>/<name>`, where type is one of `feat fix docs test chore refactor perf ci build release`.
- Commit subjects: `type(scope): what`, as in the history (`ci: ...`, `feat(android): ...`).
- One feature per branch. Do not commit, push, merge or release without the owner's permission.
- Do not commit `local.properties`, keystores or anything under `.notecraft-assets/`.
