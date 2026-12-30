---
name: nc-uiux-i18n
description: Translate the NoteCraft for Android interface - English wording only in res/values/strings.xml, the same thirteen languages as the desktop in res/values-xx/strings.xml, plurals and placeholders, Android's en-XA and ar-XB pseudo-locales for audits, the per-app language setting, reusing the desktop's translations, and Lint's MissingTranslation gate. Use whenever UI text is added or changed, or a language is added.
license: MIT
metadata:
  version: "0.0.20261230"
  ported_from: "AlienTechSoftware/notecraft SKILLS/nc-uiux-i18n (2026-11-05), adapted for Android resources"
  related_skills: [nc-uiux-testing, nc-themes, nc-prod]
---

# nc-uiux-i18n - The interface in every language

## Goal

Every string the interface shows can be translated: labels, buttons, menu items, messages,
errors, empty states, content descriptions (what TalkBack reads), widget text. A translation keeps
the meaning and behaviour of the English.

Not interface strings, and never translated: the user's page content, notebook and page names,
file names, format tokens (`html`, `cmgfm`), engine command names and JSON keys, log messages,
and font names.

## Design (Android's own system, not a port of the desktop's)

The desktop keeps TSV catalogs and the `craft-i18n` runtime. Android has a complete localisation
system, so this app uses it ("union, not intersection"):

- **English lives only in `res/values/strings.xml`** (and the widget strings in
  `res/values/widget.xml`). Kotlin passes resource IDs, never English sentences. No English
  fallback is written next to a lookup.
- **Thirteen languages, the desktop's set:** `ar`, `de`, `es`, `fa`, `fr`, `he`, `hi`, `ja`, `ko`,
  `ru`, `tr`, `ur`, `zh`, in `res/values-<lang>/strings.xml`. Hebrew's folder is `values-iw`
  (the code older Android versions report). Chinese is Simplified (`values-zh`).
- **Pseudo-locales come from the build:** `isPseudoLocalesEnabled = true` on the debug build
  makes `en-XA` (accented and lengthened) and `ar-XB` (mirrored, right to left) from the English
  strings. Choose them in the device's developer options or language settings. Text that shows
  plain English in `en-XA` was never extracted. (The desktop keeps hand-written pseudo catalogs
  because its runtime cannot generate them; here the platform does, and only from extracted
  strings, so the audit still finds what was missed.)
- **Per-app language:** `androidResources { generateLocaleConfig = true }` and
  `res/resources.properties` (`unqualifiedResLocale=en`) give Android 13 and later the system
  "App languages" setting for NoteCraft. There is no in-app language picker.
- **Missing translations fail the build.** Lint's `MissingTranslation` is an error and CI runs
  `:app:lintRelease`, so a string added to `values/strings.xml` without its thirteen translations
  fails CI. A string that must not be translated has `translatable="false"`.

## Writing strings

- **Names** are `snake_case` and say where and what: `ribbon_bold`, `page_menu_delete`,
  `msg_page_locked`, `cd_undo` (a content description). Keep a name when the wording changes.
- **Whole sentences.** Never join translated pieces. Use positional placeholders, `%1$s`, `%2$d`,
  so translators can reorder them. Escape apostrophes (`\'`) and do not use straight quotes as
  typography.
- **Plurals** use `<plurals>` and `pluralStringResource(R.plurals.x, n, n)`. Never pick
  "item" or "items" in Kotlin.
- **In a composable:** `stringResource(R.string.x)`, `stringResource(R.string.x, arg)`.
- **Outside composition** (the view model, widgets, notifications): `context.getString(...)`.
  `AppViewModel` is an `AndroidViewModel`, so `getApplication<Application>().getString(...)`.
- **Content descriptions are interface text** and are translated like captions. An icon-only
  button always has one.
- **Engine messages.** Errors from the Rust core (`CoreError`, shown through
  `NoteCraftEngine.EngineException`) are English today. Do not translate them in Kotlin by
  matching their text. A message the app shows itself is a string resource.

## Reusing the desktop's translations

The desktop's catalogs (`i18n/<locale>.tsv` in `AlienTechSoftware/notecraft`) are keyed by the
English text. When an Android string's English is the same as a desktop row, use that row's
translation, so the two apps say the same thing. Otherwise translate it, and mark the language
as machine-translated until a fluent reviewer has checked it.

## A change that adds or edits UI text

1. Add or edit the English in `values/strings.xml`.
2. Add or edit the row in all thirteen `values-<lang>/strings.xml`. Same name, same placeholders.
3. Use it from Kotlin by ID.
4. Run `./gradlew :app:lintRelease` (MissingTranslation, format strings) and the unit tests.
5. Look at the screen in `en-XA` (nothing plain English is left), `ar-XB` (the layout mirrors and
   nothing is cut off), and one real right-to-left language.
6. In the pull request, list the new or changed names.

## Right-to-left

`android:supportsRtl="true"` is set. Use `start` and `end`, not `left` and `right`, in layouts and
`Modifier` padding. Compose mirrors layouts in a right-to-left locale; icons that point a direction
(back, forward, indent) must mirror too. A right-to-left translation does not prove the app is
right-to-left ready; check it on a device.

## Status

Track which languages are reviewed by a fluent speaker and which are machine-translated in the
pull request that adds them, and in `docs/` once a localisation page exists. Never call a language
complete because its file exists.
