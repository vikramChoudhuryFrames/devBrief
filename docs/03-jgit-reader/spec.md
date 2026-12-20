# spec.md — Feature 03: JGit Reader

## Problem Statement
Later features (candidate detection, intent extraction, repo verification) all need to know what actually changed in the project — the diff, the recent commit history, and basic signals like whether tests were touched. Rather than every later feature re-implementing git access, this feature builds one reliable, reusable module that reads local repo state as clean Java objects.

## Functional Requirements
- A `GitReader` class (in `com.devbrief.git`) that can open the current directory as a git repository.
- Ability to retrieve the current diff: all unstaged and staged file changes (file path, change type — added/modified/deleted, and the actual changed lines where feasible).
- Ability to retrieve the last N commits (configurable, default small number e.g. 5) with: commit message, author, timestamp.
- Output must be plain Java data objects (DTOs) — no JGit-specific types (`RevCommit`, `DiffEntry`, etc.) should leak outside the `git` package.
- Must work when run from any subdirectory inside the project, not just the repo root.

## API / CLI Contracts
- **Internal contract:** `GitReader.open(Path projectDir)` → returns a `GitReader` instance bound to that repo, or throws a clear exception if no `.git` folder is found.
- **Internal contract:** `gitReader.getCurrentDiff()` → returns a `DiffResult` object (list of `FileChange`, each with `path`, `changeType`, `addedLines`, `removedLines`).
- **Internal contract:** `gitReader.getRecentCommits(int count)` → returns a `List<CommitInfo>` (each with `message`, `author`, `timestamp`).
- No CLI-facing command yet — this feature is purely the reading layer other features will call into (wired into the actual CLI in Feature 07).

## Constraints
- Local repo access only — no network calls, no GitHub API, no remote operations (push/pull/fetch).
- Read-only — this feature must never modify the repo (no commits, no staging, no checkout).
- No shelling out to the `git` binary via `ProcessBuilder` — must use JGit exclusively, per GEMINI.md.

## Edge Cases & Error Handling
- **Not a git repository:** `GitReader.open(...)` should fail with a clear, custom exception (e.g. `NotAGitRepositoryException`), not a raw JGit stack trace.
- **No commits yet (freshly initialized repo):** `getRecentCommits()` should return an empty list, not throw.
- **No changes at all (clean working tree):** `getCurrentDiff()` should return a `DiffResult` with an empty file list, not throw or return null.
- **Binary files in the diff:** should be represented with a change type but without attempting to extract line-level text diffs (avoid garbling binary content).
- **Detached HEAD state:** reading commits/diff should still work; no assumption that a named branch is checked out.

## Acceptance Criteria
- [ ] `GitReader.open()` succeeds when run inside a valid git repo (including from a subdirectory).
- [ ] `GitReader.open()` throws a clear custom exception when run outside any git repo.
- [ ] `getCurrentDiff()` correctly lists changed files with the right change type (added/modified/deleted) for a manually-tested set of changes.
- [ ] `getRecentCommits(n)` returns exactly `n` commits (or fewer if the repo has less history), newest first.
- [ ] No class outside `com.devbrief.git` ever directly references a JGit type (`Repository`, `RevCommit`, `DiffEntry`, etc.).
- [ ] Running against a clean working tree (no changes) returns an empty, non-null `DiffResult`.
