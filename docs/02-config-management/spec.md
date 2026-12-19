# spec.md — Feature 02: Config Management

## Problem Statement
The CLI needs to remember the user's AI provider API key and model choice between runs, since the program exits after every invocation and holds nothing in memory. This config must live outside the project repo so secrets are never accidentally committed to git.

## Functional Requirements
- A `ConfigManager` class (in `com.devbrief.config`) that can read and write a config file at `~/.devbrief/config.json`.
- A `DevBriefConfig` data model holding at minimum: `apiKey` (String) and `model` (String).
- Support for setting the API key via a CLI subcommand: `devbrief config set-key <key>`.
- Support for setting the model via: `devbrief config set-model <model>`.
- If the config folder/file doesn't exist yet, create it automatically on first write (don't require the user to manually create `~/.devbrief/`).
- Config values must be readable by other modules (e.g. the future AI HTTP client) via a simple method call, not by re-parsing JSON themselves.

## API / CLI Contracts
- **Command:** `devbrief config set-key <value>` → writes/updates `apiKey` in the config file, prints confirmation (never prints the key itself back to the terminal).
- **Command:** `devbrief config set-model <value>` → writes/updates `model` in the config file, prints confirmation.
- **Internal contract:** `ConfigManager.load()` → returns a `DevBriefConfig` object (or a clearly-empty default if no file exists yet).
- **File location:** `~/.devbrief/config.json` — fixed path, not configurable by the user in this feature.

## Constraints
- No encryption of the API key in this feature (plain JSON on disk) — acceptable for a local single-user CLI tool, not a shared/multi-user system.
- No support for multiple named profiles/environments yet — one single active config only.
- Must never write config inside the project repo folder.

## Edge Cases & Error Handling
- **Config file doesn't exist yet (first run):** `load()` should not crash — return a default/empty `DevBriefConfig` instead.
- **Config file exists but is corrupted/invalid JSON:** fail with a clear, human-readable error message (not a raw Jackson stack trace), telling the user the file is invalid and where it's located.
- **`~/.devbrief/` folder doesn't exist:** create it automatically before writing, rather than erroring out.
- **User runs a command needing the API key before ever setting one:** show a clear message like "No API key set. Run `devbrief config set-key <key>` first," not a null-pointer crash.

## Acceptance Criteria
- [ ] `devbrief config set-key <value>` creates `~/.devbrief/config.json` if it doesn't exist, and writes the key.
- [ ] Running `set-key` again updates the existing file without destroying other saved fields (e.g. `model`).
- [ ] `ConfigManager.load()` returns a usable object both when the file exists and when it doesn't.
- [ ] Invalid/corrupted JSON produces a clear error message, not a crash with a raw stack trace.
- [ ] No API key or config content is ever committed to the project git repo.
