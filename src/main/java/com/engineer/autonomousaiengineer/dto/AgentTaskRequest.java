package com.engineer.autonomousaiengineer.dto;
import jakarta.validation.constraints.NotBlank;
public class AgentTaskRequest {
    @NotBlank(message = "Requirement cannot be empty")
    private String requirement;
    public String getRequirement() { return requirement; }
    public void setRequirement(String requirement) { this.requirement = requirement; }
}
