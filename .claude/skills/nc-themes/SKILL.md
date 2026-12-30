---
name: nc-themes
description: Use and extend the NoteCraft for Android colour system - the Chrome tokens and accent colours in ui/Theme.kt, light and dark from the system, contrast, state colours, and the widgets' night resources - so no screen hard-codes a colour. Use for any colour, surface, border or state styling change.
license: MIT
metadata:
  version: "0.0.20261230"
  ported_from: "AlienTechSoftware/notecraft SKILLS/nc-themes (2026-10-24), adapted for this repository"
  related_skills: [nc-uiux-testing, nc-uiux-drawing]
---

# nc-themes - Colours on Android

## Where the colours are

| What | Where |
|---|---|
| App chrome tokens (`data class Chrome`: navigation, ribbon, page, text and state colours) and the accent | `ui/Theme.kt` |
| The Compose theme | `NoteCraftTheme(dark = isSystemInDarkTheme())` in `ui/Theme.kt` |
| Home screen widgets and the launch theme | `res/values/colors.xml`, `themes.xml`, `widget.xml` and their `values-night/` copies |
| Ink and highlight colours the user picks | the palettes in `ui/Ribbon.kt` and `engine/Ink.kt`; these are content, not theme |

The desktop has twelve themes; Android has light and dark, following the system setting.

## Rules

- **Tokens only.** Screens take colours from the `Chrome` tokens or `MaterialTheme.colorScheme`,
  never `Color(0x...)` in a screen. A new need gets a token in `Theme.kt`, with a light and a dark
  value.
  Known debt (2026-12-30): about 40 `Color(0x...)` literals outside `Theme.kt` (most in
  `PageScreen.kt`, `Ribbon.kt` and `Links.kt`). Some are content colours (tag glyphs, palettes)
  and may stay; move the chrome ones to tokens when you touch that code. Do not add more.
- **Both modes.** Every token has a light and a dark value, and every widget colour has a
  `values-night` value. Check both before calling a change done.
- **States are visible.** Normal, pressed, focused, selected and disabled are distinguishable in
  both modes. Borders stay visible on light surfaces.
- **Not colour alone.** Pair a state colour with a shape, an icon or text, for colour-blind users
  and for TalkBack (which reads text, not colour).
- **Contrast.** Text and icons meet WCAG AA against their background (4.5:1 for text, 3:1 for
  large text and icons) in both modes.
- **Content keeps its colours.** Ink, highlights and text colours on a page are the user's
  content. Do not recolour them by theme, except where the desktop does the same.

## Verification

Look at the changed screen in light and dark, at the largest font scale, and on a tablet width.
Take screenshots for the pull request; do not commit them. Run `:app:lintRelease`.
