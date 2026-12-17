package com.devconnect.DevConnect.dto.skill;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateSkillRequest {
    @NotBlank(message = "Skill name is required")
    private String name;

    @NotBlank(message = "Skill category is required")
    private String category;

    @Size(max = 500, message = "Skill description must not exceed 500 characters")
    private String description;

    public CreateSkillRequest() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
