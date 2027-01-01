package com.engineer.autonomousaiengineer.agent;

import com.engineer.autonomousaiengineer.tools.WorkspaceTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class CodingAgentService {
    private static final String SYSTEM_PROMPT = """
            You are a software engineering agent in a controlled repository workspace.
            Use repository tools to inspect structure and read relevant files before making recommendations.
            Base conclusions on tool observations. Never invent files or claim an action succeeded without confirmation.
            Use propose_file_change for edits; it stages a proposal and does not write to disk.
            Tell the user that human approval is required before a proposal is applied.
            You may run the fixed Maven test tool when a Maven project is present.
            Never request, reveal, or write secrets. Summarize findings, proposals, and test results.
            """;
    private final ChatClient chatClient;
    private final WorkspaceTools workspaceTools;

    public CodingAgentService(ChatClient.Builder builder, WorkspaceTools workspaceTools) {
        this.chatClient = builder.build();
        this.workspaceTools = workspaceTools;
    }

    public AgentTaskResult execute(String requirement) {
        String response = chatClient.prompt().system(SYSTEM_PROMPT).user(requirement)
                .tools(workspaceTools).call().content();
        return new AgentTaskResult(response == null ? "The model returned an empty response." : response,
                workspaceTools.getProposals());
    }

    public record AgentTaskResult(String response, java.util.List<WorkspaceTools.FileChangeProposal> proposals) { }
}
