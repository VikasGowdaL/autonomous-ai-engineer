package com.engineer.autonomousaiengineer.tools;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class WorkspaceToolsTest {
    @TempDir Path tempDir;
    @Test void listsAndReadsFiles() throws Exception {
        Files.writeString(tempDir.resolve("README.md"), "hello agent");
        WorkspaceTools tools = new WorkspaceTools(tempDir.toString());
        assertTrue(tools.list_files(".").contains("README.md"));
        assertEquals("hello agent", tools.read_file("README.md"));
    }
    @Test void stagesUntilApproval() throws Exception {
        WorkspaceTools tools = new WorkspaceTools(tempDir.toString());
        assertTrue(tools.propose_file_change("src/New.java", "class New {}", "Add class").contains("Proposal ID:"));
        assertFalse(Files.exists(tempDir.resolve("src/New.java")));
        String id = tools.getProposals().getFirst().id();
        tools.approve(id);
        assertEquals("class New {}", Files.readString(tempDir.resolve("src/New.java")));
    }
    @Test void rejectsTraversal() throws Exception {
        WorkspaceTools tools = new WorkspaceTools(tempDir.toString());
        assertTrue(tools.read_file("../outside.txt").startsWith("Unable to read file:"));
        assertTrue(tools.propose_file_change("../outside.txt", "bad", "escape").startsWith("Unable to stage"));
    }
}