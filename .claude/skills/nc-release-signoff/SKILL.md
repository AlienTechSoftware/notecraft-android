---
name: nc-release-signoff
description: Sign off a NoteCraft for Android release - the version in step with the core NoteCraft release, the assets pin, green CI, the three signed APKs from release.yml, signing identity, checksums, install and upgrade on a device, and a written record. Use before tagging or running the Release workflow, and to review a release draft.
license: MIT
metadata:
  version: "0.0.20261230"
  ported_from: "AlienTechSoftware/notecraft SKILLS/nc-release-signoff (2026-10-24), adapted for this repository"
  related_skills: [nc-devx, nc-arch-x-products, nc-uiux-testing]
---

# nc-release-signoff - Is this Android release ready?

## Job to be done

Decide, from evidence, that a release of NoteCraft for Android is ready, and record that evidence.
Nothing is tagged, published or released without the owner's explicit approval for that release.

## How a release is made

- The Android version follows the core NoteCraft release: same version, same `v<version>` tag.
  The version lives only in `[workspace.package] version` in `Cargo.toml`; Gradle derives
  `versionName` and `versionCode` from it.
- `.github/workflows/release.yml` runs in one of two ways:
  1. pushing a tag `v<version>`, or
  2. running it by hand from `main` with the version.
  Either way it stops unless the version matches `Cargo.toml`. It reuses `android.yml` to build
  the three signed APKs (arm64, arm32, x86_64), checks there are exactly three, writes
  `SHA256SUMS`, and publishes a GitHub release. 0.x versions are marked pre-release. It refuses to
  overwrite an existing release.
- Signing secrets live in the `android-signing` environment. That environment allows the `main`
  branch only, so a tag-triggered run waits or fails until `v*` tags are allowed there. A manual
  run from `main` is not affected.

## Signoff gates

1. **Version.** `Cargo.toml` has the release version, it matches the core release, and the
   owner approved this bump. No agent bumps the version on its own judgement.
2. **Branch and tree.** `main` is up to date, the working tree is clean, no stray files.
3. **Assets.** `NOTECRAFT_ASSETS_REF` in `android.yml` and the README name the same
   `notecraft-assets` commit, and it matches what the core release ships.
4. **CI.** The Android workflow is green on the release commit: checks, the three APK builds,
   the Rust and Kotlin tests, Android Lint, and the emulator smoke test.
5. **Artifacts.** The release has exactly `notecraft-<version>-android-arm64.apk`, `-arm32.apk`,
   `-x86_64.apk` and `SHA256SUMS`, and `sha256sum -c SHA256SUMS` passes on the downloads.
6. **Signing.** `apksigner verify --print-certs` on each APK shows the release certificate, not
   "Android Debug". The certificate SHA-256 is the same as the previous release's, or an update
   in place will fail on users' phones.
7. **Install and upgrade on a device.** Install the arm64 APK on a real phone over the previous
   release: it updates in place, the notebooks are still there, the Welcome notebook names the new
   version. Then a clean install: first launch adds the Welcome notebook. Record device and
   Android version.
8. **Smoke on the device.** Open a page, type, draw with a finger and a pen if available, undo,
   reopen. Open a notebook made on the desktop.
9. **Privacy.** No new permission in `AndroidManifest.xml` without the owner's approval; no network.
10. **Notes.** The release notes match the change; known gaps are listed, not hidden.

## Record

Copy this into the release record and replace each `NOT RUN` with the result and where the
evidence is.

| Target | CI build | Tests and lint | Smoke (emulator) | Signed (release cert) | Install / upgrade on device | Uploaded |
|---|---|---|---|---|---|---|
| arm64-v8a | NOT RUN | NOT RUN | n/a | NOT RUN | NOT RUN | NOT RUN |
| armeabi-v7a | NOT RUN | n/a | n/a | NOT RUN | NOT RUN | NOT RUN |
| x86_64 | NOT RUN | n/a | NOT RUN | NOT RUN | n/a | NOT RUN |

Record the commit, the tag, the workflow run URLs, the certificate SHA-256, and anything not run,
with the reason. Do not call the release ready while a gate is red or not run without a reason
the owner accepted.
