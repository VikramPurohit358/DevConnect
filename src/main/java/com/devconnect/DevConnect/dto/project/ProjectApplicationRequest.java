package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class ProjectApplicationRequest {
    @NotNull(message = "Applicant developer ID is required")
    @Positive(message = "Applicant developer ID must be a positive number")
    private Long applicantDeveloperId;

    @NotBlank(message = "Application message is required")
    @Size(max = 1000, message = "Application message must not exceed 1000 characters")
    private String applicationMessage;

    public ProjectApplicationRequest() {}

    public Long getApplicantDeveloperId() { return applicantDeveloperId; }
    public void setApplicantDeveloperId(Long applicantDeveloperId) { this.applicantDeveloperId = applicantDeveloperId; }
    public String getApplicationMessage() { return applicationMessage; }
    public void setApplicationMessage(String applicationMessage) { this.applicationMessage = applicationMessage; }
}
