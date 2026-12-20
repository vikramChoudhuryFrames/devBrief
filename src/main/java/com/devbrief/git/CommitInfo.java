package com.devbrief.git;

/**
 * Summary of a single git commit.
 *
 * @param message   commit message
 * @param author    commit author name
 * @param timestamp commit timestamp in epoch seconds/milliseconds
 */
public record CommitInfo(String message, String author, long timestamp) {
}
