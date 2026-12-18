# design.md — Feature 01: Project Scaffold

## Objective
Stand up a minimal, correctly structured Java + Gradle project that builds into a single executable jar, establishing the package layout every later feature will build into.

## Tech Stack
Java 17, Gradle (with Shadow plugin for fat-jar packaging). Picocli, JGit, and Jackson added as dependencies now (so later features don't need build-file changes), but unused in this feature's code.

## High-Level Architecture
```
devbrief/
├── build.gradle
├── settings.gradle
├── src/main/java/com/devbrief/
│   ├── cli/      (Main.java lives here)
│   ├── core/
│   ├── git/
│   ├── ai/
│   └── config/
└── .gitignore
```
No module talks to any other module yet — this feature only proves the skeleton compiles and runs.

## Data Model / File Format
N/A — no data is read, written, or persisted in this feature.

## Core Design Decisions
- **Gradle over Maven:** chosen specifically for the Shadow plugin's simplicity in producing a fat-jar, and because Gradle's build scripts stay leaner for a small, dependency-light CLI project.
- **Empty packages created upfront:** rather than letting packages emerge organically, defining all five now locks in the architecture from GEMINI.md and prevents future features from improvising a different structure.
- **`Main` placed in `cli/`, not root package:** keeps the entry point consistent with the rule that `cli/` owns all user-facing invocation, even at this trivial stage.
- **Dependencies added now, unused yet:** avoids repeatedly touching `build.gradle` in every future feature; keeps each later feature's diff focused on actual logic, not dependency wiring.

## Functional Flows
1. Gradle reads `build.gradle`, resolves dependencies (Picocli, JGit, Jackson), and compiles `src/main/java`.
2. Shadow plugin's `shadowJar` task bundles compiled classes + dependencies into one jar under `build/libs/`.
3. Running the jar invokes `Main.main()`, which prints the confirmation string and exits with code 0.

## Development Plan
**Task 1 (single shot — pure setup, no breakdown needed):**
- Initialize Gradle project (`build.gradle`, `settings.gradle`) targeting Java 17.
- Apply the Shadow plugin and configure the `shadowJar` task.
- Add Picocli, JGit, and Jackson as dependencies.
- Create the five package directories under `src/main/java/com/devbrief/`.
- Add `Main.java` in `cli/` with a `main()` method printing the confirmation message.
- Add a standard Java/Gradle `.gitignore`.
- Verify: run `./gradlew build` then `java -jar build/libs/devbrief.jar` and confirm output + exit code.