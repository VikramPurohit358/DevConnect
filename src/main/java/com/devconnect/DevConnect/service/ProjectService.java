package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectApplicationRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;

import java.util.List;

public interface ProjectService {
    List<ProjectResponse> getAllProjects();
    ProjectResponse getProjectById(Long id);
    List<ProjectResponse> getProjectsBySkill(String skill);
    List<ProjectResponse> getProjectsByDeveloperId(Long id);
    ProjectResponse createProject(CreateProjectRequest request);
    ProjectResponse updateProject(Long id, UpdateProjectRequest request);
    ProjectResponse patchProject(Long id, PatchProjectRequest request);
    void deleteProject(Long id);
    void applyToProject(Long projectId, ProjectApplicationRequest request);
}
