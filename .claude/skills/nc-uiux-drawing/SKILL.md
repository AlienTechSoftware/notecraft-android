---
name: nc-uiux-drawing
description: Design, build and review ink on Android - the DRAW tab's pens and highlighter, stylus and S Pen pressure, finger versus pen, erasing, lasso selection, moving ink, and how strokes are saved so the desktop draws them the same. Use for anything in ui/InkCanvas.kt, ui/InkLayer.kt, engine/Ink.kt or crates/ink, and for stylus and keyboard conflicts such as issue 9.
license: MIT
metadata:
  version: "0.0.20261230"
  ported_from: "AlienTechSoftware/notecraft SKILLS/nc-uiux-drawing (2026-10-26), adapted for this repository"
  related_skills: [nc-design-editor, nc-dom-ser, nc-themes]
---

# nc-uiux-drawing - Ink on a phone and a tablet

## Job to be done

Writing and drawing feel natural with a real pen, stay usable with a finger, and save strokes that
the desktop renders the same way.

Read the references first: [OneNote ink and pressure](references/onenote-ink-and-pressure.md)
(documented OneNote behaviour versus our clean-room decisions) and
[Ink scaling and edge treatment](references/ink-scaling-and-edge-treatment.md) (thickness steps,
the pressure curve, edges). They are shared with the desktop; do not redefine them here.

## Where ink lives

| Part | File |
|---|---|
| Pointer input, pressure, historical samples, erasing and lasso gestures | `ui/InkCanvas.kt` |
| Strokes on screen, the stroke being drawn, selection, ink undo and redo | `ui/InkLayer.kt` |
| Stroke model (`InkStroke`: tool, colour, width, gain, readings `x, y, pressure`), pens (`Nib`), hit tests, JSON | `engine/Ink.kt` |
| Outlines and the stored ink file | `crates/ink`, `crates/formats/src/ink.rs`, through `NoteCraftEngine.saveInk` |

## Interaction contract

- **Readings are kept, not baked in.** A stroke stores the device readings (x, y, pressure) and
  the pen's width at full pressure. The visible width is computed from them, so the desktop and a
  later sensitivity change draw the same stroke from the same data.
- **Pressure comes only from a pen.** `InkCanvas` uses `PointerInputChange.pressure` only when
  `type == PointerType.Stylus`, clamped to 0..1. A finger or mouse draws at pressure 1: a stable,
  usable line, never a hairline.
- **Use every sample.** Read `historical` samples as well as the current position; a fast pen
  stroke loses its shape otherwise.
- **Pressure is bounded and finite** before it reaches geometry or the file. NaN and infinity are
  dropped or clamped.
- **Light, medium and hard strokes look different** with a pressure pen, unless the tool is
  pressure-flat (the highlighter).
- **The pen and the keyboard do not fight.** A pen stroke on the page must not focus a text field
  or open the on-screen keyboard. Text entry with a stylus (renaming, typing in a block) must keep
  the keyboard open while the field is focused. This is the open report in issue 9.
- **The eraser end of a pen** reports `PointerType.Eraser`. Treat it as the eraser, whatever tool
  is picked. If it is not handled yet, say so rather than drawing with it.
- **Palm and second fingers:** while a pen is drawing, other touches must not draw or scroll the
  page.
- **Every ink change is one undo step** (see `nc-design-editor`).

## Verification

- JVM tests in `app/src/test` (`InkTest`, `LassoTest`, `DrawingsTest`, `PenRackTest`) for the
  stroke model, hit tests, lasso and pens. Add synthetic readings at pressure 0, 0.1, 0.25, 0.5,
  0.75 and 1, and NaN, infinity and out-of-range values.
- Rust round trips for the ink file: `crates/formats/tests/drawing_roundtrip.rs`.
- On a device with a pen (an S Pen phone or tablet): a light, a normal and a hard stroke with the
  same tool; the same with a finger; the eraser end; writing near a text block without the
  keyboard opening. Record the device and Android version. Say which of these were not run; an
  emulator has no real pressure.
- Reopen the page and check the strokes are unchanged, then open the same notebook on the desktop
  if the change touches the stored form.
