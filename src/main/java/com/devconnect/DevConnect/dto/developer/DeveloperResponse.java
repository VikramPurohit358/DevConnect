package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;

import java.time.LocalDateTime;
import java.util.List;

public class DeveloperResponse {
    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private Integer yearsOfExperience;
    private String githubUsername;
    private String linkedinUrl;
    private List<String> skills;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static DeveloperResponse from(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.id = developer.getDeveloperId();
        response.name = developer.getName();
        response.email = developer.getEmail();
        response.phoneNumber = developer.getPhoneNumber();
        response.bio = developer.getBio();
        response.yearsOfExperience = developer.getYearsOfExperience();
        response.githubUsername = developer.getGitHubURL();
        response.linkedinUrl = developer.getLinkedInURL();
        response.skills = developer.getSkills() == null ? List.of() : List.copyOf(developer.getSkills());
        response.createdAt = developer.getCreatedAt();
        response.updatedAt = developer.getUpdatedAt();
        return response;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getBio() { return bio; }
    public Integer getYearsOfExperience() { return yearsOfExperience; }
    public String getGithubUsername() { return githubUsername; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public List<String> getSkills() { return skills; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
