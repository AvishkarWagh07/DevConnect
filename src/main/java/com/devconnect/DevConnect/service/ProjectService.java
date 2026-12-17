package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;

import java.util.List;

public interface ProjectService {

    List<ProjectResponseDTO> getAllProjects();

    ProjectResponseDTO getProjectById(Long projectId);

    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);

    ProjectResponseDTO createProject(CreateProjectRequestDTO createProjectRequestDTO);

    // full update, every field in the body overwrites what is stored
    ProjectResponseDTO replaceProject(Long projectId, CreateProjectRequestDTO createProjectRequestDTO);

    // partial update, only the fields present in the body get touched
    ProjectResponseDTO patchProject(Long projectId, PatchProjectRequestDTO patchProjectRequestDTO);

}
