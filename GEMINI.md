# GEMINI.md — DevBrief CLI

## 1. Context
Local CLI a dev runs before sending a status update; reads the local repo to produce a short, honest summary instead of pasting raw AI chat output.

## 2. Architecture
`cli/`=Picocli commands only. `core/`=pure logic (diff-read, jargon-strip, intent-extract). `git/`=JGit wrappers. `ai/`=HTTP calls. `config/`=`~/.devbrief/config.json`.

## 3. Coding Style & Stack
Java 17, plain — no Spring Boot (no DI/server needed here). Gradle + Shadow plugin for a single fat-jar.

## 4. Preferred Libraries
Picocli (CLI/prompts), JGit (no git shell-out), Jackson (JSON), java.net.http.HttpClient (AI calls). No DB — config is one JSON file, not Postgres/SQLite.

## 5. Commands
Build: `./gradlew build` · Run: `java -jar build/libs/devbrief.jar` · Test: `./gradlew test`

## 6. Critical Rules
- Implement ONLY the single task specified from `docs/0X-feature/design.md` — nothing adjacent.
- After finishing, output ONLY a 3–5 bullet summary of what changed/why — no tutorials, quizzes, or long explanations.
- No Spring Boot, no DB, no frontend, no unnecessary deps — stay minimal.
- Never commit `~/.devbrief/config.json` or API keys to the repo.