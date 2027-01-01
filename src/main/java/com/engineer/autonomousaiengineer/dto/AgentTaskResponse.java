package com.engineer.autonomousaiengineer.dto;
import com.engineer.autonomousaiengineer.tools.WorkspaceTools;
import java.util.List;
public record AgentTaskResponse(String status, String response, List<WorkspaceTools.FileChangeProposal> proposals) { }
