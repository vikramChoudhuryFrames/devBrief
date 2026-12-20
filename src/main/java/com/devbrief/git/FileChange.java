package com.devbrief.git;

/**
 * Represents a single changed file in a git diff.
 *
 * @param path         repository-relative path of the changed file
 * @param changeType   type of change (added, modified, deleted, or binary)
 * @param addedLines   number of added lines (0 for binary files)
 * @param removedLines number of removed lines (0 for binary files)
 */
public record FileChange(String path, ChangeType changeType, int addedLines, int removedLines) {
}
