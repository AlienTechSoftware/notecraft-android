---
name: nc-prod
description: Check an Android change against NoteCraft's product promises - notebooks are plain local files the user owns, both page formats stay in step, nothing is uploaded, nothing is paid, derived data never silently becomes the user's content, and the app is touch-first on phones and tablets. Use when deciding what to build, reviewing a feature, or when a shortcut would bend one of these.
license: MIT
metadata:
  version: "0.0.20261230"
  ported_from: "AlienTechSoftware/notecraft SKILLS/nc-prod (owner decisions 2026-10-17 and 2026-10-19), adapted for this repository"
  related_skills: [nc-arch-x-products, nc-dom-ser, nc-runtime-diagnostics]
---

# nc-prod - Product principles, on Android

## Job to be done

Decide whether a change keeps NoteCraft's promises to the person using it. These principles were
set by the product owner for every NoteCraft product. Bending one needs the owner's written
approval.

## Principles

### 1. Local files the user owns (hard requirement)

- A notebook is a folder; sections and pages are folders and plain files (HTML or Markdown, TOML,
  pictures). No database, no binary page format, no server, no account.
- On Android the notebooks are in the app's external files folder when the device has one
  (`Android/data/com.alientechsoftware.notecraft/files/NoteCraft`), so the user can reach them
  with a file manager, a USB cable or a sync app. The bridge chooses the folder
  (`crates/bridge/src/storage.rs`); do not move it without a migration and the owner's approval.
- Sync is the user's choice. NoteCraft does not sync, and does not require any sync app.
- Opening a damaged page never silently replaces or drops the user's file. Ask before a repair,
  and keep the original recoverable.

### 2. Format parity

HTML and CMGFM pages stay identical in structure and content; only the file format differs. A
feature goes into both formats or neither. See `nc-dom-ser`.

### 3. One product with the desktop

A notebook moves between the phone and the desktop without loss. Behaviour and content match the
desktop; layout may differ. A feature the phone cannot have yet says so in the UI; it is never
silently dropped.

### 4. Touch-first, OneNote-familiar

- Built for touch first: large targets, native gestures, phone and tablet layouts (side by side on
  a wide screen, one level at a time on a phone). It is not the desktop UI shrunk.
- Familiar to OneNote users: notebooks, sections and pages; a ribbon; click to edit; autosave;
  undo and redo (see `nc-design-editor`).
- Works with a stylus (pressure, the S Pen), a hardware keyboard and the on-screen keyboard.

### 5. Accessible and multilingual

- TalkBack users can use the app: every control has a spoken name, and nothing is only colour.
- The interface can be translated (see `nc-uiux-i18n`), and right-to-left text and caret behaviour
  are held to the desktop's bar: best in class for Arabic, Hebrew, Persian and Urdu.

### 6. Private by default

- No telemetry, no analytics, no crash upload. Logs stay on the device (logcat).
- The app declares no `INTERNET` permission (`AndroidManifest.xml`); its only runtime permission
  is `RECORD_AUDIO`, asked for when the user records. Adding any permission, above all network,
  needs the owner's approval and an explicit user action behind it.

### 7. Free and open

No paid tier and no feature gating. MIT OR Apache-2.0.

### 8. Offline and complete

The APK carries everything it needs: the engine, the Welcome notebook, fonts. Nothing core is
downloaded later.

## Generated data versus user content

OCR text, previews, thumbnails and other derived data live beside their source as sidecar files,
can be deleted and rebuilt, and never enter the user's text unless the user asks. A reversible
crossing goes on the undo history. A permanent one is marked as such in its menu.

## Priority when they conflict

1. Local files the user owns.
2. Format parity, and one product with the desktop.
3. Never losing the user's content (saves, syncs, repairs).
4. Accessibility and right-to-left excellence.
5. Touch-first look and feel.

Never trade the first three for speed or convenience.

## Using this skill

- Designing: say which principles the feature touches and how it keeps them.
- Reviewing: name the principle a change bends, and ask for the owner's approval if it does.
- Tempted by a shortcut ("store it in SharedPreferences", "drop that field for now", "only the
  HTML format"): that is the moment to stop and check this list. Settings that are app state, not
  notebook content, may live in SharedPreferences; notebook content may not.
