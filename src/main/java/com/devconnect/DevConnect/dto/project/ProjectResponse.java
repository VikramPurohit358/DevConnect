package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.model.Project;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ProjectResponse {
    private Long id;
    private String title;
    private String description;
    private DeveloperSummaryResponse owner;
    private Integer maxTeamSize;
    private int currentMemberCount;
    private LocalDate deadline;
    private String repositoryUrl;
    private String status;
    private List<Long> members;
    private List<String> skills;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ProjectResponse from(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.id = project.getProjectId();
        response.title = project.getProjectTitle();
        response.description = project.getDescription();
        response.maxTeamSize = project.getMaxTeamSize();
        response.deadline = project.getDeadline();
        response.repositoryUrl = project.getGithubUrl();
        response.status = project.getStatus();
        response.members = project.getMembers() == null ? List.of() : List.copyOf(project.getMembers());
        response.currentMemberCount = response.members.size();
        response.skills = project.getSkills() == null ? List.of() : List.copyOf(project.getSkills());
        response.createdAt = project.getCreatedAt();
        response.updatedAt = project.getUpdatedAt();
        return response;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public DeveloperSummaryResponse getOwner() { return owner; }
    public void setOwner(DeveloperSummaryResponse owner) { this.owner = owner; }
    public Integer getMaxTeamSize() { return maxTeamSize; }
    public int getCurrentMemberCount() { return currentMemberCount; }
    public LocalDate getDeadline() { return deadline; }
    public String getRepositoryUrl() { return repositoryUrl; }
    public String getStatus() { return status; }
    public List<Long> getMembers() { return members; }
    public List<String> getSkills() { return skills; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
