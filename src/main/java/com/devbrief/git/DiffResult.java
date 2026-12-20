package com.devbrief.git;

import java.util.List;

/**
 * Result of reading the current repository diff.
 *
 * @param changes immutable list of changed files in the diff
 */
public record DiffResult(List<FileChange> changes) {
    public DiffResult {
        changes = changes == null ? List.of() : List.copyOf(changes);
    }
}
