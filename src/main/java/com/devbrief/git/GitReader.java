package com.devbrief.git;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.diff.DiffFormatter;
import org.eclipse.jgit.diff.Edit;
import org.eclipse.jgit.lib.Constants;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.ObjectReader;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.patch.FileHeader;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.revwalk.RevWalk;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.eclipse.jgit.treewalk.AbstractTreeIterator;
import org.eclipse.jgit.treewalk.CanonicalTreeParser;
import org.eclipse.jgit.treewalk.EmptyTreeIterator;
import org.eclipse.jgit.treewalk.FileTreeIterator;
import org.eclipse.jgit.treewalk.filter.AndTreeFilter;
import org.eclipse.jgit.treewalk.filter.NotIgnoredFilter;
import org.eclipse.jgit.treewalk.filter.TreeFilter;
import org.eclipse.jgit.util.io.DisabledOutputStream;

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

    /**
     * Reads all staged and unstaged changes in the working tree relative to {@code HEAD}.
     *
     * @return a {@link DiffResult} containing all changed files (empty if working tree is clean)
     */
    public DiffResult getCurrentDiff() {
        try (DiffFormatter diffFormatter = new DiffFormatter(DisabledOutputStream.INSTANCE)) {
            diffFormatter.setRepository(repository);
            diffFormatter.setPathFilter(AndTreeFilter.create(TreeFilter.ANY_DIFF, new NotIgnoredFilter(1)));

            AbstractTreeIterator headTree = prepareHeadTree();
            AbstractTreeIterator workingTree = new FileTreeIterator(repository);

            List<DiffEntry> entries = diffFormatter.scan(headTree, workingTree);
            List<FileChange> changes = new ArrayList<>(entries.size());

            for (DiffEntry entry : entries) {
                changes.add(toFileChange(diffFormatter, entry));
            }

            return new DiffResult(changes);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read repository diff.", e);
        }
    }

    private AbstractTreeIterator prepareHeadTree() throws IOException {
        ObjectId headId = repository.resolve(Constants.HEAD);
        if (headId == null) {
            return new EmptyTreeIterator();
        }
        try (RevWalk revWalk = new RevWalk(repository);
             ObjectReader reader = repository.newObjectReader()) {
            RevCommit commit = revWalk.parseCommit(headId);
            CanonicalTreeParser treeParser = new CanonicalTreeParser();
            treeParser.reset(reader, commit.getTree().getId());
            return treeParser;
        }
    }

    private static FileChange toFileChange(DiffFormatter diffFormatter, DiffEntry entry) throws IOException {
        String path = entry.getChangeType() == DiffEntry.ChangeType.DELETE
                ? entry.getOldPath()
                : entry.getNewPath();

        FileHeader fileHeader = diffFormatter.toFileHeader(entry);
        if (fileHeader.getPatchType() != FileHeader.PatchType.UNIFIED) {
            return new FileChange(path, ChangeType.BINARY, 0, 0);
        }

        ChangeType changeType = mapChangeType(entry.getChangeType());
        int addedLines = 0;
        int removedLines = 0;
        for (Edit edit : fileHeader.toEditList()) {
            addedLines += edit.getLengthB();
            removedLines += edit.getLengthA();
        }

        return new FileChange(path, changeType, addedLines, removedLines);
    }

    private static ChangeType mapChangeType(DiffEntry.ChangeType jgitType) {
        return switch (jgitType) {
            case ADD, COPY -> ChangeType.ADDED;
            case DELETE -> ChangeType.DELETED;
            case MODIFY, RENAME -> ChangeType.MODIFIED;
        };
    }

    /**
     * Reads up to {@code count} recent commits reachable from {@code HEAD}, newest first.
     *
     * @param count maximum number of commits to return
     * @return list of {@link CommitInfo} DTOs, or an empty list if there are no commits yet
     */
    public List<CommitInfo> getRecentCommits(int count) {
        if (count <= 0) {
            return List.of();
        }

        try {
            if (repository.resolve(Constants.HEAD) == null) {
                return List.of();
            }

            List<CommitInfo> commits = new ArrayList<>();
            Iterable<RevCommit> log = Git.wrap(repository)
                    .log()
                    .setMaxCount(count)
                    .call();

            for (RevCommit commit : log) {
                String message = commit.getFullMessage().strip();
                String author = commit.getAuthorIdent() != null
                        ? commit.getAuthorIdent().getName()
                        : "";
                long timestamp = commit.getCommitTime();
                commits.add(new CommitInfo(message, author, timestamp));
            }
            return List.copyOf(commits);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read commit history.", e);
        } catch (GitAPIException e) {
            throw new IllegalStateException("Failed to read commit history.", e);
        }
    }

    @Override
    public void close() {
        repository.close();
    }
}
