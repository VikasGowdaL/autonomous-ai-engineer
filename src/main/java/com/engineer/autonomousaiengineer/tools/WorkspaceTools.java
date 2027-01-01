package com.engineer.autonomousaiengineer.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

@Component
public class WorkspaceTools {
    private static final Set<String> IGNORED = Set.of(".git", "node_modules", "target", "dist", ".idea");
    private final Path root;
    private final Map<String, FileChangeProposal> proposals = new ConcurrentHashMap<>();

    public WorkspaceTools(@Value("${agent.workspace-root:./workspace}") String workspaceRoot) throws IOException {
        root = Path.of(workspaceRoot).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    @Tool(description = "List files in a workspace-relative directory. Use '.' for the root.")
    public String list_files(String relativeDirectory) {
        try {
            Path dir = resolve(relativeDirectory == null || relativeDirectory.isBlank() ? "." : relativeDirectory);
            if (!Files.isDirectory(dir)) return "Not a directory.";
            List<String> entries = new ArrayList<>();
            try (Stream<Path> stream = Files.list(dir)) {
                stream.sorted(Comparator.comparing(p -> p.getFileName().toString()))
                    .filter(p -> !IGNORED.contains(p.getFileName().toString())).limit(200)
                    .forEach(p -> entries.add((Files.isDirectory(p) ? "[DIR] " : "[FILE] ")
                        + root.relativize(p).toString().replace('\\', '/')));
            }
            return entries.isEmpty() ? "Directory is empty." : String.join("\n", entries);
        } catch (Exception e) { return "Unable to list directory: " + safeMessage(e); }
    }

    @Tool(description = "Read a UTF-8 text file in the workspace using a relative path.")
    public String read_file(String relativePath) {
        try {
            Path file = resolve(relativePath);
            if (!Files.isRegularFile(file)) return "File not found.";
            if (Files.size(file) > 1_000_000) return "File too large (1 MB maximum).";
            String content = Files.readString(file, StandardCharsets.UTF_8);
            return content.length() > 30000 ? content.substring(0, 30000) + "\n...[truncated]" : content;
        } catch (Exception e) { return "Unable to read file: " + safeMessage(e); }
    }

    @Tool(description = "Stage a complete file creation or replacement for human approval. Does not write the file.")
    public String propose_file_change(String relativePath, String content, String reason) {
        try {
            Path target = resolve(relativePath);
            if (content == null || content.length() > 100000) return "Proposal rejected: content missing or too large.";
            String id = UUID.randomUUID().toString();
            FileChangeProposal proposal = new FileChangeProposal(id,
                root.relativize(target).toString().replace('\\', '/'), content,
                reason == null ? "No reason supplied" : reason, Files.exists(target));
            proposals.put(id, proposal);
            return "Proposal staged for human approval. Proposal ID: " + id + "; path: " + proposal.path()
                + ". The file has NOT been changed.";
        } catch (Exception e) { return "Unable to stage proposal: " + safeMessage(e); }
    }

    @Tool(description = "Run only the Maven test suite in this workspace using ./mvnw test or mvn test. No arbitrary commands are accepted.")
    public String run_maven_tests() {
        if (!Files.isRegularFile(root.resolve("pom.xml"))) return "pom.xml not found at workspace root.";
        List<String> command = Files.isRegularFile(root.resolve("mvnw"))
            ? List.of("bash", "./mvnw", "test") : List.of("mvn", "test");
        Path log = null;
        try {
            log = Files.createTempFile(root, ".agent-test-", ".log");
            Process process = new ProcessBuilder(command).directory(root.toFile())
                .redirectErrorStream(true).redirectOutput(log.toFile()).start();
            if (!process.waitFor(180, TimeUnit.SECONDS)) {
                process.destroyForcibly(); process.waitFor(5, TimeUnit.SECONDS);
                return "Maven test execution timed out after 180 seconds.";
            }
            String output = Files.readString(log, StandardCharsets.UTF_8);
            if (output.length() > 12000) output = output.substring(output.length() - 12000);
            return "Exit code: " + process.exitValue() + "\n" + output;
        } catch (Exception e) { return "Unable to run tests: " + safeMessage(e); }
        finally { if (log != null) try { Files.deleteIfExists(log); } catch (IOException ignored) { } }
    }

    public List<FileChangeProposal> getProposals() {
        return proposals.values().stream().sorted(Comparator.comparing(FileChangeProposal::id)).toList();
    }
    public FileChangeProposal approve(String id) throws IOException {
        FileChangeProposal proposal = proposals.remove(id);
        if (proposal == null) throw new IllegalArgumentException("Proposal not found or already processed.");
        Path target = resolve(proposal.path());
        Files.createDirectories(target.getParent());
        Files.writeString(target, proposal.content(), StandardCharsets.UTF_8,
            StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        return proposal;
    }
    public boolean reject(String id) { return proposals.remove(id) != null; }

    private Path resolve(String relative) {
        if (relative == null || relative.isBlank()) throw new IllegalArgumentException("Relative path required.");
        Path supplied = Path.of(relative);
        if (supplied.isAbsolute()) throw new SecurityException("Absolute paths are not allowed.");
        Path resolved = root.resolve(supplied).normalize();
        if (!resolved.startsWith(root)) throw new SecurityException("Path escapes workspace.");
        return resolved;
    }
    private String safeMessage(Exception e) { return e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage(); }
    public record FileChangeProposal(String id, String path, String content, String reason, boolean existingFile) { }
}
