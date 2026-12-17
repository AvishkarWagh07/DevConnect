package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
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
import java.util.Optional;

@Service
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
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        List<Project> allProjects = projectRepository.findAll();

        List<ProjectResponseDTO> result = new ArrayList<>();
        for(Project project : allProjects) {
            result.add(ProjectResponseDTO.from(project));
        }

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));

        return ProjectResponseDTO.from(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        List<Project> found = projectRepository.getProjectsBySkill(skill);

        List<ProjectResponseDTO> result = new ArrayList<>();
        for(Project project : found) {
            result.add(ProjectResponseDTO.from(project));
        }

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {

        // 404 when the developer itself doesn't exist, instead of a silent empty list
        if(!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }

        List<Project> owned = projectRepository.findByOwnerDeveloperId(developerId);

        List<ProjectResponseDTO> result = new ArrayList<>();
        for(Project project : owned) {
            result.add(ProjectResponseDTO.from(project));
        }

        return result;
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO createProjectRequestDTO) {

        // the owner has to be a real developer row
        Developer owner = developerRepository.findById(createProjectRequestDTO.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer", "id", createProjectRequestDTO.getOwnerId()));

        // one developer can't own two projects with the same title
        if(projectRepository.existsByProjectTitleAndOwnerDeveloperId(
                createProjectRequestDTO.getProjectTitle(), owner.getDeveloperId())) {
            throw new DuplicateResourceException(
                    "Project", "title", createProjectRequestDTO.getProjectTitle());
        }

        Project project = new Project();
        project.setProjectTitle(createProjectRequestDTO.getProjectTitle());
        project.setDescription(createProjectRequestDTO.getDescription());
        project.setGithubUrl(createProjectRequestDTO.getGithubUrl());
        project.setOwner(owner);
        project.setTechStack(resolveStack(createProjectRequestDTO.getTechStack()));

        Project savedProject = projectRepository.save(project);

        return ProjectResponseDTO.from(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, CreateProjectRequestDTO createProjectRequestDTO) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));

        Developer owner = developerRepository.findById(createProjectRequestDTO.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer", "id", createProjectRequestDTO.getOwnerId()));

        // title clash against the same owner, but not against this project's own row
        if(projectRepository.existsByProjectTitleAndOwnerDeveloperIdAndProjectIdNot(
                createProjectRequestDTO.getProjectTitle(), owner.getDeveloperId(), projectId)) {
            throw new DuplicateResourceException(
                    "Project", "title", createProjectRequestDTO.getProjectTitle());
        }

        project.setProjectTitle(createProjectRequestDTO.getProjectTitle());
        project.setDescription(createProjectRequestDTO.getDescription());
        project.setGithubUrl(createProjectRequestDTO.getGithubUrl());
        project.setOwner(owner);
        replaceStack(project, resolveStack(createProjectRequestDTO.getTechStack()));

        Project savedProject = projectRepository.save(project);

        return ProjectResponseDTO.from(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO patchProject(Long projectId, PatchProjectRequestDTO patchProjectRequestDTO) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));

        // owner isn't part of the patch body, it keeps its existing developer
        if(patchProjectRequestDTO.getProjectTitle() != null) {
            String newTitle = patchProjectRequestDTO.getProjectTitle();

            // only re-check the title when it is actually being changed
            if(!newTitle.equals(project.getProjectTitle())) {
                if(projectRepository.existsByProjectTitleAndOwnerDeveloperIdAndProjectIdNot(
                        newTitle, project.getOwner().getDeveloperId(), projectId)) {
                    throw new DuplicateResourceException("Project", "title", newTitle);
                }
            }
            project.setProjectTitle(newTitle);
        }
        if(patchProjectRequestDTO.getDescription() != null) {
            project.setDescription(patchProjectRequestDTO.getDescription());
        }
        if(patchProjectRequestDTO.getGithubUrl() != null) {
            project.setGithubUrl(patchProjectRequestDTO.getGithubUrl());
        }
        if(patchProjectRequestDTO.getTechStack() != null) {
            replaceStack(project, resolveStack(patchProjectRequestDTO.getTechStack()));
        }

        Project savedProject = projectRepository.save(project);

        return ProjectResponseDTO.from(savedProject);
    }

    // turn skill names into Skill rows, reuse one if it already exists
    private List<Skill> resolveStack(List<String> skillNames) {
        List<Skill> stack = new ArrayList<>();

        if(skillNames == null) {
            return stack;
        }

        for(String name : skillNames) {
            if(name == null || name.trim().isEmpty()) {
                continue;
            }

            String cleanName = name.trim();
            Optional<Skill> existing = skillRepository.findByNameIgnoreCase(cleanName);

            if(existing.isPresent()) {
                stack.add(existing.get());
            } else {
                stack.add(skillRepository.save(new Skill(cleanName, "General")));
            }
        }

        return stack;
    }

    // Project.setTechStack appends, so clear the old list before putting the new one in
    private void replaceStack(Project project, List<Skill> stack) {
        if(project.getTechStack() == null) {
            project.setTechStack(stack);
        } else {
            project.getTechStack().clear();
            project.getTechStack().addAll(stack);
        }
    }

}
