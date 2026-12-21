package com.devbrief.git;

/**
 * Thrown when a git repository cannot be found or opened at the given path.
 */
public class NotAGitRepositoryException extends RuntimeException {

    public NotAGitRepositoryException(String message) {
        super(message);
    }

    public NotAGitRepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
