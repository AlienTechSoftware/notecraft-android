# CLAUDE.md

Read [`AGENTS.md`](AGENTS.md) first. It holds the rules for this repository and the list of skills
in [`.claude/skills/`](.claude/skills).

Quick map:

- Kotlin app: `apps/notecraft-android/` (UI in `app/src/main/java/.../ui`, the bridge wrapper in `.../engine`).
- Rust: `crates/bridge` (the library the app loads) and the engine crates copied from the desktop.
- Before finishing a change: run the checks in `AGENTS.md` and look at any screen you changed.
