package com.devbrief.git;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;

/**
 * Read-only facade over a local JGit {@link Repository}.
 * All JGit types are kept internal to {@code com.devbrief.git}.
 */
public final class GitReader implements AutoCloseable {

    private final Repository repository;

    private GitReader(Repository repository) {
        this.repository = repository;
    }

    /**
     * Opens the git repository containing {@code projectDir}, walking up parent
     * directories if necessary to locate the {@code .git} directory.
     *
     * @param projectDir directory inside (or at the root of) a git repository
     * @return a {@link GitReader} bound to the discovered repository
     * @throws NotAGitRepositoryException if {@code projectDir} is invalid or not inside a git repository
     */
    public static GitReader open(Path projectDir) {
        if (projectDir == null) {
            throw new NotAGitRepositoryException("Project directory must not be null.");
        }

        Path normalized = projectDir.toAbsolutePath().normalize();
        if (!Files.isDirectory(normalized)) {
            throw new NotAGitRepositoryException("Not a directory: " + projectDir);
        }

        File startDir = normalized.toFile();
        FileRepositoryBuilder builder = new FileRepositoryBuilder()
                .findGitDir(startDir);

        if (builder.getGitDir() == null) {
            throw new NotAGitRepositoryException(
                    "No git repository found at or above: " + projectDir);
        }

        try {
            Repository repository = builder
                    .setMustExist(true)
                    .build();
            return new GitReader(repository);
        } catch (IOException e) {
            throw new NotAGitRepositoryException(
                    "Failed to open git repository at: " + projectDir, e);
        }
    }

    @Override
    public void close() {
        repository.close();
    }
}
