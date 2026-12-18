package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream().map(DeveloperMapper::toResponse).toList();
    }

    @Override
    public DeveloperResponse getDeveloperById(Long developerId) {
        return DeveloperMapper.toResponse(findDeveloper(developerId));
    }

    @Override
    public List<DeveloperResponse> getDevelopersBySkill(String skill) {
        return developerRepository.findBySkillName(skill).stream().map(DeveloperMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequestDTO request) {
        if (developerRepository.existsByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or phone number already in use");
        }

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolveSkills(request.getSkillIds()));

        return DeveloperMapper.toResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);
        checkDuplicates(developerId, request.email(), request.phoneNumber());

        developer.setName(request.name());
        developer.setEmail(request.email());
        developer.setPhoneNumber(request.phoneNumber());
        developer.setBio(request.bio());
        developer.setGitHubURL(request.githubUrl());
        developer.setLinkedInURL(request.linkedInUrl());
        developer.setYearsOfExperience(request.yearsOfExperience());
        developer.setSkills(resolveSkills(request.skillIds()));

        return DeveloperMapper.toResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);
        checkDuplicates(developerId, request.email(), request.phoneNumber());

        if (request.name() != null) developer.setName(request.name());
        if (request.email() != null) developer.setEmail(request.email());
        if (request.phoneNumber() != null) developer.setPhoneNumber(request.phoneNumber());
        if (request.bio() != null) developer.setBio(request.bio());
        if (request.githubUrl() != null) developer.setGitHubURL(request.githubUrl());
        if (request.linkedInUrl() != null) developer.setLinkedInURL(request.linkedInUrl());
        if (request.yearsOfExperience() != null) developer.setYearsOfExperience(request.yearsOfExperience());
        if (request.skillIds() != null) developer.setSkills(resolveSkills(request.skillIds()));

        return DeveloperMapper.toResponse(developerRepository.save(developer));
    }

    private Developer findDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Developer " + developerId + " not found"));
    }

    private void checkDuplicates(Long developerId, String email, String phoneNumber) {
        if (email != null && developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
        }
        if (phoneNumber != null && developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already in use");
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
