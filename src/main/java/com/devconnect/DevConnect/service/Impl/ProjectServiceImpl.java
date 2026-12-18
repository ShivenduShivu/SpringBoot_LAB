package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
        return projectRepository.findAll().stream().map(ProjectMapper::toResponse).toList();
    }

    @Override
    public ProjectResponse getProjectById(Long id) {
        return ProjectMapper.toResponse(findProject(id));
    }

    @Override
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        return projectRepository.findBySkillName(skill).stream().map(ProjectMapper::toResponse).toList();
    }

    @Override
    public List<ProjectResponse> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer " + developerId + " not found");
        }
        return projectRepository.findByDeveloperId(developerId).stream().map(ProjectMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequestDTO request) {
        if (request.ownerId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }
        Developer owner = developerRepository.findById(request.ownerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Owner developer " + request.ownerId() + " not found"));

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperId(request.projectTitle(), owner.getDeveloperId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Owner already has a project with this title");
        }

        Project project = new Project();
        project.setProjectTitle(request.projectTitle());
        project.setDescription(request.description());
        project.setGithubUrl(request.githubUrl());
        project.setOwner(owner);
        project.setTechStack(resolveSkills(request.techStackSkillIds()));

        return ProjectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long id, UpdateProjectRequestDTO request) {
        Project project = findProject(id);
        checkDuplicateTitle(project, request.projectTitle());

        project.setProjectTitle(request.projectTitle());
        project.setDescription(request.description());
        project.setGithubUrl(request.githubUrl());
        project.setTechStack(resolveSkills(request.techStackSkillIds()));

        return ProjectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long id, PatchProjectRequestDTO request) {
        Project project = findProject(id);

        if (request.projectTitle() != null) {
            checkDuplicateTitle(project, request.projectTitle());
            project.setProjectTitle(request.projectTitle());
        }
        if (request.description() != null) project.setDescription(request.description());
        if (request.githubUrl() != null) project.setGithubUrl(request.githubUrl());
        if (request.techStackSkillIds() != null) project.setTechStack(resolveSkills(request.techStackSkillIds()));

        return ProjectMapper.toResponse(projectRepository.save(project));
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project " + id + " not found"));
    }

    private void checkDuplicateTitle(Project project, String title) {
        if (title != null && projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                title, project.getOwner().getDeveloperId(), project.getProjectId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Owner already has a project with this title");
        }
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return List.of();
        }
        List<Skill> skills = skillRepository.findAllById(skillIds);
        if (skills.size() != skillIds.stream().distinct().count()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more skill IDs not found");
        }
        return skills;
    }
}
