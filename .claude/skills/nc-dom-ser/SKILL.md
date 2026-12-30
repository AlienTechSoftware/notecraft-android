---
name: nc-dom-ser
description: Keep NoteCraft pages the same on Android and the desktop - the shared block model, the HTML and CMGFM page formats, the JSON the bridge sends to Kotlin (crates/bridge/src/blocks.rs), ink files, page properties, and round trips. Use before changing how a page is read, edited, saved or shown, on either side of the bridge.
license: MIT
metadata:
  version: "0.0.20261230"
  ported_from: "AlienTechSoftware/notecraft SKILLS/nc-dom-ser (2026-11-22), adapted for this repository"
  related_skills: [nc-arch-x-products, nc-code-rust, nc-design-editor]
---

# nc-dom-ser - Pages, formats and the bridge model

## Job to be done

A page saved on Android opens on the desktop exactly as it was, and the reverse. Both page
formats (HTML and CMGFM) stay in step. The Kotlin editor never loses what it does not show.

## The hard rule (shared with the desktop)

HTML (`index.html`) and CommonMark with GitHub extensions (CMGFM, `index.md`) hold the same
notebook structure, content, assets, metadata and links. The only difference is the page file and
its format declaration. Never add a block kind, a mark or a page property to one format only.

## Where the page lives

| Layer | Where | Owner |
|---|---|---|
| Files on disk | a page is a folder: `index.html` or `index.md`, its files in `assets/`; folders carry `_node.toml` | `crates/store` |
| Shared model | `notecraft_formats::markdown::{Block, Span}` | `crates/formats` |
| Read and write | `crates/formats/src/html.rs`, `markdown.rs`, `frontmatter.rs`, `boxes.rs`, `ink.rs` | `crates/formats` |
| Bridge JSON | `crates/bridge/src/blocks.rs`: the one place that turns blocks into JSON and back | `crates/bridge` |
| Kotlin model | `engine/Model.kt` (`Block`, `Span`, `PageDoc`), edited in `ui/PageEditor.kt` | the app |
| Save | `NoteCraftEngine.savePage(doc, expectedBody, blocks, boxes, columns, justify)` | the app, through the bridge |
| Ink | `NoteCraftEngine.saveInk(path, strokes, expected)`; `engine/Ink.kt` on the Kotlin side | both |

The block JSON keys (`t`, `emoji`, `spans`, `b`, `i`, `s`, `u`, `code`, `math`, `script`, `size`,
`family`, `colour`, `highlight`, `link`, `image`, and the per-kind fields) are listed in the
module docs of `blocks.rs`. That list is the contract. Change it there, in `Model.kt`, and in the
tests of both, in one change.

## Rules

1. **Format work is core work.** A new block kind, mark or page property is added in
   `crates/formats` with a reader and a writer for both HTML and CMGFM and a round-trip test, in
   step with the desktop (see `nc-arch-x-products`). Then it crosses the bridge. Then Kotlin shows
   it.
2. **Kotlin never drops what it does not understand.** Reading back in `blocks.rs` is total: a
   missing or wrong field takes its default. That makes it easy to lose data silently. When Kotlin
   does not edit a field, it must still send it back unchanged. Add a test that loads a page with
   the field, saves it from Kotlin's model, and finds the field still there.
3. **Saves check what they overwrite.** `savePage` takes the body the app last read
   (`expectedBody`), and `saveInk` takes `expected`. If the file changed underneath (a sync tool,
   the desktop app), the save must not overwrite it blindly. Keep this when you change saving.
4. **Page properties are head metadata.** `justify`, `columns`, `read-only` and the paper are page
   properties, written in the HTML `<meta>` head or the CMGFM front matter, never in the body.
   Absent means the default; setting the default removes the line. A body save keeps them. The
   app reads them with engine commands (`page.justify`, `page.columns`, `page.paper`).
5. **Derived data is not page content.** OCR text and other generated data live in sidecar files
   beside their source and never enter the page unless the user asks (see `nc-prod`).
6. **Assets are relative.** Both formats refer to the same asset file by the same relative path.
   Pictures and files go in through the engine (`page.attach`), not by Kotlin writing into the
   page folder itself.

## Tests

- Rust round trips: `crates/formats/tests/` (`drawing_roundtrip.rs`, `structure_on_save.rs`,
  `block_emoji.rs`, `literal_text.rs`, `csv_multiline.rs`) and unit tests in the crate.
- `format_parity.rs` compares whole demo notebooks. Its demo tests are `#[ignore]` here because the
  demo sources live in the desktop repository; run them there when the format changes.
- Bridge JSON: tests in `crates/bridge/src/blocks.rs`.
- Kotlin side: JVM unit tests such as `SpanEditTest`, `PageEditorTest`, `TableEditTest`,
  `DrawingsTest` in `app/src/test`.

## Checklist before merging

- [ ] The change is in both formats, with round-trip tests, or it touches neither.
- [ ] The bridge JSON contract in `blocks.rs` and `Model.kt` agree, and both have tests.
- [ ] A field Kotlin does not edit survives a save from Android.
- [ ] Page properties stay in the head, and a body save keeps them.
- [ ] The matching desktop change is named in the pull request, or the desktop needs none.
