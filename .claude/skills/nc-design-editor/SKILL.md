---
name: nc-design-editor
description: Make every change to a page's content on Android go through the editor's history, so Undo and Redo take it back - typing, formatting, lists, tables, pictures, ink, boxes and any command that rewrites the page. Use when adding or changing anything that edits a page, and when an edit does not undo.
license: MIT
metadata:
  version: "0.0.20261230"
  ported_from: "AlienTechSoftware/notecraft SKILLS/nc-design-editor, adapted for this repository"
  related_skills: [nc-dom-ser, nc-uiux-drawing, nc-prod]
---

# nc-design-editor - Every edit can be undone

## Rule

Every change to what a page contains is recorded in an undo history. If Undo does not reverse a
change, that is a bug, whatever the feature.

## The two histories

| History | Where | What it records |
|---|---|---|
| Page text and blocks | `ui/PageEditor.kt`: `remember(group)`, `undo()`, `redo()`, `restore()` | A snapshot of the blocks (and title) before a change. Up to 200 steps. |
| Ink | `ui/InkLayer.kt`: `undo()`, `redo()` | The list of strokes before a change. |

`ui/PageScreen.kt` wires the toolbar's Undo and Redo: when the ink tools are open
(`inkSteps != null`) they act on the ink history, otherwise on the page editor. After either,
the screen tells the view model (`vm.edited()` or `vm.inkEdited()`) so the page is saved.

## What to check for any change

1. **Recorded once per user action.** `PageEditor.remember(group = true)` folds typing within one
   second into one step. A drag, a pinch or a multi-event gesture is one step, recorded when it
   ends, not one per pointer event.
2. **Recorded before the change.** Call `remember` before you modify the blocks, so the snapshot
   is the state the user wants back.
3. **Undo restores exactly.** The blocks, the title, and the caret or selection where the editor
   keeps them.
4. **Redo restores it, and a new change clears redo.** `remember` clears the redo stack; keep that
   for any new path.
5. **Ink and text together.** An action that changes both (for example deleting a box that has ink
   over it) is two histories today. Decide which history takes the step, and test Undo for it.
   Do not leave one half unrecorded.
6. **Saved after Undo and Redo.** An undo is an edit: it goes through `vm.edited()` or
   `vm.inkEdited()` so the file on disk matches what is shown.
7. **Derived data stays out.** Showing an OCR overlay or a preview changes the view, not the page,
   and is not a step. Copying derived text into the page is an edit and is recorded.
8. **Cancelled half way records nothing**, unless the change was already made.

## Tests

Write a JVM unit test for each new kind of edit: do it, Undo, check the page is back as it was,
Redo, check it again. `PageEditorTest`, `PicturesTest`, `InkTest` and `LassoTest` in
`app/src/test` show the pattern. They run on the host with `:app:testDebugUnitTest`.

## Review checklist

- Does the action reach `PageEditor.remember` or the ink history? Name the call in the review.
- Is there an Undo then Redo test?
- Does the change survive closing and reopening the page after Undo?
