# design.md — Feature 02: Config Management

## Objective
Build a small, reliable module that persists user configuration (API key, model) to a local JSON file outside the repo, and exposes a simple read/write API the rest of the app can depend on.

## Tech Stack
Java 17, Jackson (`ObjectMapper`) for JSON read/write, `java.nio.file` (`Path`, `Files`) for file I/O. No database, no external services.

## High-Level Architecture
```
com.devbrief.config/
├── DevBriefConfig.java    (plain data model — apiKey, model)
└── ConfigManager.java     (load/save logic, path resolution)
```
`ConfigManager` is the only class other packages (`cli/`, `ai/`) are allowed to call. No other class should read/write the JSON file directly — this keeps file-format knowledge contained to one place.

## Data Model / File Format
`~/.devbrief/config.json`:
```json
{
  "apiKey": "sk-...",
  "model": "claude-sonnet-4-6"
}
```
Maps directly to a `DevBriefConfig` POJO with matching field names, so Jackson can (de)serialize with no custom annotations needed.

## Core Design Decisions
- **Home-directory JSON file over project-local config:** keeps secrets out of the git repo entirely, avoiding any risk of accidental commits — no `.gitignore` reliance needed for safety.
- **Single flat file over a database (e.g. SQLite):** config is tiny (a couple of fields), accessed rarely, and never needs querying — a database would be unjustified overhead for this scale.
- **One `ConfigManager` gatekeeper class:** rather than letting `cli/` or `ai/` read the JSON file directly, centralizing load/save logic means the file format can change later (e.g. add a field) without touching every caller.
- **Return a default object instead of `null` when no config exists:** avoids forcing every caller to null-check; callers can just check `config.getApiKey() == null` instead of the whole object being null.

## Functional Flows
1. **Setting a value:** `devbrief config set-key <value>` → CLI command calls `ConfigManager.load()` (gets existing config or a fresh default) → updates the `apiKey` field → calls `ConfigManager.save(config)`, which ensures `~/.devbrief/` exists, then writes JSON via Jackson.
2. **Reading a value (used by future features):** any module calls `ConfigManager.load()` → gets a `DevBriefConfig` object → calls `.getApiKey()` or `.getModel()` directly, with no JSON knowledge required.
3. **Corrupted file handling:** `load()` attempts to parse the file; if Jackson throws a parsing exception, it's caught and re-thrown as a clear, custom message rather than bubbling up a raw stack trace to the user.

## Development Plan
**Task 1 — Data model:** Create `DevBriefConfig.java` with `apiKey` and `model` fields, plus getters/setters (or public fields, matching project convention), ready for Jackson to map.

**Task 2 — ConfigManager load/save:** Implement `ConfigManager.load()` (read file if exists, else return default `DevBriefConfig`) and `ConfigManager.save(DevBriefConfig)` (create folder if missing, write JSON via `ObjectMapper`).

**Task 3 — Error handling:** Wrap Jackson's parsing call in a try/catch, converting raw exceptions into a clear custom message when the file exists but is invalid JSON.

**Task 4 — Wire into CLI (minimal, just enough to test):** Add a temporary `set-key`/`set-model` entry point (can be a simple Picocli command stub, even if full CLI wiring happens properly in Feature 07) so this feature can be manually tested end-to-end.
