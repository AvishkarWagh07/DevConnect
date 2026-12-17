package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        List<Developer> allDevelopers = developerRepository.findAll();

        List<DeveloperResponseDTO> result = new ArrayList<>();
        for(Developer developer : allDevelopers) {
            result.add(DeveloperResponseDTO.from(developer));
        }

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));

        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        List<Developer> found = developerRepository.getDeveloperBySkill(skill);

        List<DeveloperResponseDTO> result = new ArrayList<>();
        for(Developer developer : found) {
            result.add(DeveloperResponseDTO.from(developer));
        }

        return result;
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO createDeveloperRequestDTO) {

        // an email or phone can only belong to one developer
        if(developerRepository.existsByEmailOrPhoneNumber(
                createDeveloperRequestDTO.getEmail(),
                createDeveloperRequestDTO.getPhoneNumber())) {
            throw new DuplicateResourceException(
                    "Developer", "email or phone", createDeveloperRequestDTO.getEmail());
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(createDeveloperRequestDTO.getName());
        newDeveloper.setEmail(createDeveloperRequestDTO.getEmail());
        newDeveloper.setPhoneNumber(createDeveloperRequestDTO.getPhoneNumber());
        newDeveloper.setBio(createDeveloperRequestDTO.getBio());
        newDeveloper.setGitHubURL(createDeveloperRequestDTO.getGithubUrl());
        newDeveloper.setLinkedInURL(createDeveloperRequestDTO.getLinkedInUrl());
        newDeveloper.setYearsOfExperience(createDeveloperRequestDTO.getYearsOfExperience());
        newDeveloper.addSkills(resolveSkills(createDeveloperRequestDTO.getSkills()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);

        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId,
                                                 CreateDeveloperRequestDTO createDeveloperRequestDTO) {

        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));

        // full update, so the new email/phone can't belong to someone else
        if(developerRepository.existsByEmailAndDeveloperIdNot(
                createDeveloperRequestDTO.getEmail(), developerId)) {
            throw new DuplicateResourceException(
                    "Developer", "email", createDeveloperRequestDTO.getEmail());
        }
        if(developerRepository.existsByPhoneNumberAndDeveloperIdNot(
                createDeveloperRequestDTO.getPhoneNumber(), developerId)) {
            throw new DuplicateResourceException(
                    "Developer", "phone", createDeveloperRequestDTO.getPhoneNumber());
        }

        developer.setName(createDeveloperRequestDTO.getName());
        developer.setEmail(createDeveloperRequestDTO.getEmail());
        developer.setPhoneNumber(createDeveloperRequestDTO.getPhoneNumber());
        developer.setBio(createDeveloperRequestDTO.getBio());
        developer.setGitHubURL(createDeveloperRequestDTO.getGithubUrl());
        developer.setLinkedInURL(createDeveloperRequestDTO.getLinkedInUrl());
        developer.setYearsOfExperience(createDeveloperRequestDTO.getYearsOfExperience());
        replaceSkills(developer, resolveSkills(createDeveloperRequestDTO.getSkills()));

        Developer savedDeveloper = developerRepository.save(developer);

        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO patchDeveloper(Long developerId,
                                               PatchDeveloperRequestDTO patchDeveloperRequestDTO) {

        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));

        // a null field just means it wasn't sent, so skip it
        if(patchDeveloperRequestDTO.getName() != null) {
            developer.setName(patchDeveloperRequestDTO.getName());
        }
        if(patchDeveloperRequestDTO.getBio() != null) {
            developer.setBio(patchDeveloperRequestDTO.getBio());
        }
        if(patchDeveloperRequestDTO.getGithubUrl() != null) {
            developer.setGitHubURL(patchDeveloperRequestDTO.getGithubUrl());
        }
        if(patchDeveloperRequestDTO.getLinkedInUrl() != null) {
            developer.setLinkedInURL(patchDeveloperRequestDTO.getLinkedInUrl());
        }
        if(patchDeveloperRequestDTO.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(patchDeveloperRequestDTO.getYearsOfExperience());
        }

        // only check email/phone when they are actually being changed
        if(patchDeveloperRequestDTO.getEmail() != null
                && !patchDeveloperRequestDTO.getEmail().equals(developer.getEmail())) {
            if(developerRepository.existsByEmailAndDeveloperIdNot(
                    patchDeveloperRequestDTO.getEmail(), developerId)) {
                throw new DuplicateResourceException(
                        "Developer", "email", patchDeveloperRequestDTO.getEmail());
            }
            developer.setEmail(patchDeveloperRequestDTO.getEmail());
        }
        if(patchDeveloperRequestDTO.getPhoneNumber() != null
                && !patchDeveloperRequestDTO.getPhoneNumber().equals(developer.getPhoneNumber())) {
            if(developerRepository.existsByPhoneNumberAndDeveloperIdNot(
                    patchDeveloperRequestDTO.getPhoneNumber(), developerId)) {
                throw new DuplicateResourceException(
                        "Developer", "phone", patchDeveloperRequestDTO.getPhoneNumber());
            }
            developer.setPhoneNumber(patchDeveloperRequestDTO.getPhoneNumber());
        }

        // only a sent skills list replaces the old one
        if(patchDeveloperRequestDTO.getSkills() != null) {
            replaceSkills(developer, resolveSkills(patchDeveloperRequestDTO.getSkills()));
        }

        Developer savedDeveloper = developerRepository.save(developer);

        return DeveloperResponseDTO.from(savedDeveloper);
    }

    // turn the incoming skill names into Skill rows, reusing one if it already exists
    private List<Skill> resolveSkills(List<String> skillNames) {
        List<Skill> skills = new ArrayList<>();

        if(skillNames == null) {
            return skills;
        }

        for(String name : skillNames) {
            if(name == null || name.trim().isEmpty()) {
                continue;
            }

            String cleanName = name.trim();
            Optional<Skill> existing = skillRepository.findByNameIgnoreCase(cleanName);

            if(existing.isPresent()) {
                skills.add(existing.get());
            } else {
                // new skill, no category in the request so we tag it general
                skills.add(skillRepository.save(new Skill(cleanName, "General")));
            }
        }

        return skills;
    }

    // entity has no setSkills, so clear the list and add the new ones
    private void replaceSkills(Developer developer, List<Skill> skills) {
        if(developer.getSkills() == null) {
            developer.addSkills(skills);
        } else {
            developer.getSkills().clear();
            developer.getSkills().addAll(skills);
        }
    }

}
