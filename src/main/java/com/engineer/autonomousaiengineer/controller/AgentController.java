package com.engineer.autonomousaiengineer.controller;

import com.engineer.autonomousaiengineer.agent.CodingAgentService;
import com.engineer.autonomousaiengineer.dto.AgentTaskRequest;
import com.engineer.autonomousaiengineer.dto.AgentTaskResponse;
import com.engineer.autonomousaiengineer.tools.WorkspaceTools;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/agent")
public class AgentController {
    private final CodingAgentService agentService;
    private final WorkspaceTools workspaceTools;
    public AgentController(CodingAgentService agentService, WorkspaceTools workspaceTools) {
        this.agentService = agentService;
        this.workspaceTools = workspaceTools;
    }
    @PostMapping("/tasks")
    public AgentTaskResponse runTask(@Valid @RequestBody AgentTaskRequest request) {
        var result = agentService.execute(request.getRequirement());
        return new AgentTaskResponse("COMPLETED", result.response(), result.proposals());
    }
    @GetMapping("/proposals")
    public List<WorkspaceTools.FileChangeProposal> proposals() { return workspaceTools.getProposals(); }
    @PostMapping("/proposals/{id}/approve")
    public ResponseEntity<?> approve(@PathVariable String id) throws IOException {
        var proposal = workspaceTools.approve(id);
        return ResponseEntity.ok(Map.of("status", "APPLIED", "path", proposal.path()));
    }
    @PostMapping("/proposals/{id}/reject")
    public ResponseEntity<?> reject(@PathVariable String id) {
        if (!workspaceTools.reject(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Map.of("status", "REJECTED"));
    }
}
