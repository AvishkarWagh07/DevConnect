package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponseDTO> getAllDevelopers();

    DeveloperResponseDTO getDeveloperById(Long developerId);

    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO createDeveloperRequestDTO);

    // full update, every field in the body overwrites what is stored
    DeveloperResponseDTO replaceDeveloper(Long developerId, CreateDeveloperRequestDTO createDeveloperRequestDTO);

    // partial update, only the fields present in the body get touched
    DeveloperResponseDTO patchDeveloper(Long developerId, PatchDeveloperRequestDTO patchDeveloperRequestDTO);

}
