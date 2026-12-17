package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.validation.NoHtmlContent;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public class PatchProjectRequest {
    @Size(min = 3, max = 200, message = "Project title must be between 3 and 200 characters")
    private String title;

    @Size(min = 20, max = 5000, message = "Description must be between 20 and 5000 characters")
    @NoHtmlContent(message = "Project description must not contain HTML tags")
    private String description;

    @Positive(message = "Max team size must be a positive number")
    private Integer maxTeamSize;

    @Future(message = "Project deadline must be a future date")
    private LocalDate deadline;

    @Size(max = 500, message = "Repository URL must not exceed 500 characters")
    private String repositoryUrl;

    private String status;

    private List<@NotNull @Positive Long> requiredSkillIds;

    public PatchProjectRequest() {}

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getMaxTeamSize() { return maxTeamSize; }
    public void setMaxTeamSize(Integer maxTeamSize) { this.maxTeamSize = maxTeamSize; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public String getRepositoryUrl() { return repositoryUrl; }
    public void setRepositoryUrl(String repositoryUrl) { this.repositoryUrl = repositoryUrl; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<Long> getRequiredSkillIds() { return requiredSkillIds; }
    public void setRequiredSkillIds(List<Long> requiredSkillIds) { this.requiredSkillIds = requiredSkillIds; }
}
