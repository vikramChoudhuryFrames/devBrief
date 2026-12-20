# design.md — Feature 03: JGit Reader

## Objective
Build a self-contained module that opens the local git repository and exposes its current diff and recent commit history as clean, framework-agnostic Java objects — hiding all JGit-specific types behind a simple internal API.

## Tech Stack
Java 17, JGit (`org.eclipse.jgit`) for repository access. No new dependencies beyond what's already declared in `build.gradle`.

## High-Level Architecture
```
com.devbrief.git/
├── GitReader.java        (public API — open(), getCurrentDiff(), getRecentCommits())
├── DiffResult.java        (DTO: list of FileChange)
├── FileChange.java        (DTO: path, changeType, addedLines, removedLines)
├── ChangeType.java         (enum: ADDED, MODIFIED, DELETED, BINARY)
└── CommitInfo.java         (DTO: message, author, timestamp)
```
`GitReader` is the only class that imports JGit types internally; everything it returns is a plain DTO from this same package, safe to pass anywhere else in the app.

## Data Model / File Format
No persisted file format — all data is in-memory, transient per invocation. The DTOs exist purely to decouple callers from JGit's object model:
```java
record FileChange(String path, ChangeType changeType, int addedLines, int removedLines) {}
record CommitInfo(String message, String author, long timestamp) {}
record DiffResult(List<FileChange> changes) {}
```

## Core Design Decisions
- **JGit over shelling out to the `git` CLI:** avoids fragile text-parsing of human-readable command output that can change between git versions; JGit gives typed, structured access to the repo's object model directly.
- **DTOs instead of exposing JGit types:** keeps `com.devbrief.git` as a clean boundary — later features (`core`, `cli`) depend only on simple, stable data shapes, so JGit could theoretically be swapped out later without touching any other package.
- **Read-only by design:** this module never writes to the repo — deliberately narrow scope, since write access introduces risk (accidental commits/checkouts) with no benefit to this feature's goal.
- **Custom exception over raw JGit exceptions:** `NotAGitRepositoryException` gives calling code (and eventually the CLI's error messages) something meaningful to catch and display, rather than leaking JGit's internal exception types.

## Functional Flows
1. **Opening the repo:** `GitReader.open(projectDir)` walks up from `projectDir` to find the nearest `.git` folder (JGit's `FileRepositoryBuilder.findGitDir()`), opens it as a `Repository`, and wraps it in a `GitReader` instance. Throws `NotAGitRepositoryException` if none is found.
2. **Reading the diff:** uses JGit's `Git.diff()` (comparing working tree + index against HEAD) to get a list of `DiffEntry` objects internally, then maps each to a `FileChange` DTO (path + change type), optionally computing added/removed line counts via JGit's diff formatter for text files only (binary files get `ChangeType.BINARY` with no line counts).
3. **Reading commit history:** uses JGit's `Git.log().setMaxCount(n).call()` to walk the commit graph from HEAD, mapping each `RevCommit` to a `CommitInfo` DTO (message, author name, commit timestamp).
4. **Returning to caller:** both methods return fully-built DTOs; the underlying `Repository`/`Git` objects never leave the `git` package.

## Development Plan

**Task 1 — DTOs and enums:** Create `ChangeType`, `FileChange`, `CommitInfo`, `DiffResult` as simple data-holding classes/records.

**Task 2 — Repository opening:** Implement `GitReader.open(Path)`, including the custom `NotAGitRepositoryException` and the logic to locate `.git` from any subdirectory.

**Task 3 — Diff reading:** Implement `getCurrentDiff()` — map JGit's diff entries to `FileChange` DTOs, handling added/modified/deleted and binary files distinctly.

**Task 4 — Commit history reading:** Implement `getRecentCommits(int count)` — map JGit's commit log to `CommitInfo` DTOs, handling repos with zero or fewer-than-requested commits.

**Task 5 — Manual verification:** Test against a real local repo with a mix of staged/unstaged changes and multiple commits; confirm no JGit types are referenced outside `com.devbrief.git` (a quick manual import-check across the other packages).
