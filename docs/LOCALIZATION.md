# Localization

NoteCraft for Android's interface is available in English and thirteen other languages, the same
set as the desktop app: Arabic, Chinese (Simplified), French, German, Hebrew, Hindi, Japanese,
Korean, Persian, Russian, Spanish, Turkish and Urdu.

## Where the strings are

| What | Where |
|---|---|
| English, the only source of the wording | `app/src/main/res/values/strings.xml` and `values/widget.xml` |
| Each language | `app/src/main/res/values-<lang>/strings.xml` (Hebrew is `values-iw`) |
| The language list for Android 13's per-app language setting | generated at build time (`androidResources.generateLocaleConfig`) |
| Pseudo-locales `en-XA` and `ar-XB` | generated in debug builds (`isPseudoLocalesEnabled`) |

The rules for adding or changing a string are in
[`.claude/skills/nc-uiux-i18n/SKILL.md`](../.claude/skills/nc-uiux-i18n/SKILL.md). In short: add the
English to `values/strings.xml`, add the same name to all thirteen `values-<lang>/strings.xml`,
and use it from Kotlin by its resource ID. Android Lint's `MissingTranslation` check fails the
build when a language is missing a string.

## Status of the translations

| Language | Status |
|---|---|
| All thirteen | Machine-translated. Not yet reviewed by a fluent speaker. |

About 120 of the 288 strings reuse the desktop app's translations, where the English is the same,
so both apps use the same words for the same things (notebook, section, page, the ribbon
commands). The rest were translated for this app with the desktop's terms. A fluent speaker's
review is welcome for every language: open a pull request that changes that language's
`strings.xml`.

Checked on an emulator (API 35, phone): the app starts and Settings opens in every language,
right-to-left languages mirror the layout, and `en-XA` shows no interface text that was missed.

## Not translated yet

- Pen and highlighter colour names, and pen names such as "Red pen" (`engine/Ink.kt`,
  `ui/InkLayer.kt`). They are built from a colour and a pen kind, which needs one string per
  combination in most languages.
- Error messages that come from the Rust engine (`CoreError`), and the fallbacks in
  `engine/NoteCraftEngine.kt`.
- The words drawn inside an exported PDF (`ui/PagePdf.kt`).
- Page and section colour names read by TalkBack (`NoteColors.names`), which are internal names.
- Two messages that should use plural forms (`pdf_too_long`, `table_too_big`; Lint's
  `PluralsCandidate`).

## Not translated, on purpose

Notebook content (including the Welcome notebook, which carries its own languages), page and file
names, recording file names, font names, format names (HTML, Markdown, PDF) and internal keys.
