package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectApplicationRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public ProjectResponse getProjectById(Long id) {
        Project project = findProjectOrThrow(id);
        return toResponse(project);
    }

    @Override
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        return projectRepository.findBySkill(skill).stream().map(this::toResponse).toList();
    }

    @Override
    public List<ProjectResponse> getProjectsByDeveloperId(Long id) {
        if (!developerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Developer not found with id: " + id);
        }
        return projectRepository.findByDeveloperId(id).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        Developer owner = developerRepository.findById(request.getOwnerDeveloperId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer not found with id: " + request.getOwnerDeveloperId()));

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerId(request.getTitle(), owner.getDeveloperId())) {
            throw new ConflictException("A project with this title already exists for owner id: " + owner.getDeveloperId());
        }

        List<String> skillNames = resolveSkillNames(request.getRequiredSkillIds());

        Project project = new Project();
        project.setProjectTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setOwnerId(owner.getDeveloperId());
        project.setGithubUrl(request.getRepositoryUrl());
        project.setMaxTeamSize(request.getMaxTeamSize());
        project.setDeadline(request.getDeadline());
        project.setStatus("OPEN");
        project.setSkills(new ArrayList<>(skillNames));
        project.setMembers(new ArrayList<>(List.of(owner.getDeveloperId())));

        return toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long id, UpdateProjectRequest request) {
        Project project = findProjectOrThrow(id);

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerIdAndProjectIdNot(
                request.getTitle(), project.getOwnerId(), id)) {
            throw new ConflictException("Another project with this title already exists for owner id: " + project.getOwnerId());
        }

        List<String> skillNames = resolveSkillNames(request.getRequiredSkillIds());

        project.setProjectTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setMaxTeamSize(request.getMaxTeamSize());
        project.setDeadline(request.getDeadline());
        project.setGithubUrl(request.getRepositoryUrl());
        project.setStatus(request.getStatus());
        project.setSkills(new ArrayList<>(skillNames));

        return toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponse patchProject(Long id, PatchProjectRequest request) {
        Project project = findProjectOrThrow(id);

        if (request.getTitle() != null) {
            if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerIdAndProjectIdNot(
                    request.getTitle(), project.getOwnerId(), id)) {
                throw new ConflictException("Another project with this title already exists for owner id: " + project.getOwnerId());
            }
            project.setProjectTitle(request.getTitle());
        }
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        if (request.getMaxTeamSize() != null) project.setMaxTeamSize(request.getMaxTeamSize());
        if (request.getDeadline() != null) project.setDeadline(request.getDeadline());
        if (request.getRepositoryUrl() != null) project.setGithubUrl(request.getRepositoryUrl());
        if (request.getStatus() != null) project.setStatus(request.getStatus());
        if (request.getRequiredSkillIds() != null) {
            project.setSkills(new ArrayList<>(resolveSkillNames(request.getRequiredSkillIds())));
        }

        return toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public void deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Project not found with id: " + id);
        }
        projectRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void applyToProject(Long projectId, ProjectApplicationRequest request) {
        Project project = findProjectOrThrow(projectId);
        Developer applicant = developerRepository.findById(request.getApplicantDeveloperId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer not found with id: " + request.getApplicantDeveloperId()));

        if (!"OPEN".equalsIgnoreCase(project.getStatus())) {
            throw new BadRequestException("Project is not open for applications");
        }

        List<Long> members = project.getMembers();
        if (members == null) {
            members = new ArrayList<>();
            project.setMembers(members);
        }

        if (members.contains(applicant.getDeveloperId())) {
            throw new ConflictException("Developer is already a member of this project");
        }

        if (project.getMaxTeamSize() != null && members.size() >= project.getMaxTeamSize()) {
            throw new ConflictException("Project team is already at maximum capacity");
        }

        members.add(applicant.getDeveloperId());
        projectRepository.save(project);
    }

    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
    }

    private List<String> resolveSkillNames(List<Long> skillIds) {
        List<String> names = new ArrayList<>();
        for (Long skillId : skillIds) {
            Skill skill = skillRepository.findById(skillId)
                    .orElseThrow(() -> new ResourceNotFoundException("Skill not found with id: " + skillId));
            if (!names.contains(skill.getName())) {
                names.add(skill.getName());
            }
        }
        return names;
    }

    private ProjectResponse toResponse(Project project) {
        ProjectResponse response = ProjectResponse.from(project);
        developerRepository.findById(project.getOwnerId())
                .ifPresent(owner -> response.setOwner(DeveloperSummaryResponse.from(owner)));
        return response;
    }
}
