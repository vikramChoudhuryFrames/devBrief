# spec.md — Feature 01: Project Scaffold

## Problem Statement
Before any real logic (git reading, AI calls, CLI prompts) can be built, the project needs a working Java + Gradle skeleton that compiles, packages into a single runnable jar, and follows the package structure defined in GEMINI.md. Without this foundation, every later feature has nowhere consistent to live.

## Functional Requirements
- A Gradle project (Java 17) that builds successfully with `./gradlew build`.
- Package skeleton created: `com.devbrief.cli`, `com.devbrief.core`, `com.devbrief.git`, `com.devbrief.ai`, `com.devbrief.config`.
- Shadow plugin configured to produce a single fat-jar containing all dependencies.
- A `Main` class (in `cli/`) that runs and prints a confirmation message to prove the jar executes correctly.
- `.gitignore` set up for a standard Java/Gradle project (build output, IDE files).

## API / CLI Contracts
- **Input:** none (no arguments required for this feature).
- **Command:** `java -jar build/libs/devbrief.jar`
- **Expected Output:** a single line printed to stdout, e.g. `DevBrief CLI — scaffold OK`.
- **Exit code:** `0` on success.

## Constraints
- No business logic yet — this feature is setup only.
- No external dependencies beyond what GEMINI.md lists (Picocli, JGit, Jackson can be added to `build.gradle` now, but not used yet).
- No Spring Boot, no database, no network calls.

## Edge Cases & Error Handling
- **Wrong Java version installed:** build should fail clearly via Gradle's toolchain/version check rather than a cryptic compile error.
- **Missing Gradle wrapper permissions (Linux/Mac):** note in README that `chmod +x gradlew` may be needed.
- **Empty `src/` packages:** empty packages aren't tracked by git — add a placeholder (e.g., `package-info.java` or a `.gitkeep`) only if a package would otherwise be empty after this feature.

## Acceptance Criteria
- [ ] `./gradlew build` completes with no errors.
- [ ] `./gradlew build` produces a fat-jar under `build/libs/`.
- [ ] `java -jar build/libs/devbrief.jar` runs and prints the confirmation message.
- [ ] All five packages (`cli`, `core`, `git`, `ai`, `config`) exist in `src/main/java/com/devbrief/`.
- [ ] `.gitignore` excludes `build/`, `.gradle/`, and IDE-specific files.