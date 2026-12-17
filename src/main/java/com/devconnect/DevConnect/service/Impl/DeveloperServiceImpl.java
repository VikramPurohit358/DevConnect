package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream().map(DeveloperResponse::from).toList();
    }

    @Override
    public DeveloperResponse getDeveloperById(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return DeveloperResponse.from(developer);
    }

    @Override
    public List<DeveloperResponse> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream().map(DeveloperResponse::from).toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        if (developerRepository.existsByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber())) {
            throw new ConflictException("A developer with email or phone number already exists");
        }

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio() != null ? request.getBio() : "");
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGitHubURL(request.getGithubUsername());
        developer.setLinkedInURL(request.getLinkedinUrl());
        if (request.getSkills() != null) {
            for (String skill : request.getSkills()) developer.addSkill(skill);
        }

        return DeveloperResponse.from(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, UpdateDeveloperRequest request) {
        Developer developer = findDeveloperOrThrow(id);

        if (isBlank(request.getName()) || isBlank(request.getEmail()) || isBlank(request.getPhoneNumber())) {
            throw new BadRequestException("Name, email, and phoneNumber are required for a full update");
        }
        checkDuplicateContact(id, request.getEmail(), request.getPhoneNumber());

        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio() != null ? request.getBio() : "");
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGitHubURL(request.getGithubUsername());
        developer.setLinkedInURL(request.getLinkedinUrl());
        replaceSkills(developer, request.getSkills() != null ? request.getSkills() : List.of());

        return DeveloperResponse.from(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse patchDeveloper(Long id, UpdateDeveloperRequest request) {
        Developer developer = findDeveloperOrThrow(id);
        checkDuplicateContact(id, request.getEmail(), request.getPhoneNumber());

        if (request.getName() != null) developer.setName(request.getName());
        if (request.getEmail() != null) developer.setEmail(request.getEmail());
        if (request.getPhoneNumber() != null) developer.setPhoneNumber(request.getPhoneNumber());
        if (request.getBio() != null) developer.setBio(request.getBio());
        if (request.getYearsOfExperience() != null) developer.setYearsOfExperience(request.getYearsOfExperience());
        if (request.getGithubUsername() != null) developer.setGitHubURL(request.getGithubUsername());
        if (request.getLinkedinUrl() != null) developer.setLinkedInURL(request.getLinkedinUrl());
        if (request.getSkills() != null) {
            replaceSkills(developer, request.getSkills());
        }

        return DeveloperResponse.from(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public void deleteDeveloper(Long id) {
        if (!developerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Developer not found with id: " + id);
        }
        developerRepository.deleteById(id);
    }

    private Developer findDeveloperOrThrow(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer not found with id: " + id));
    }

    private void checkDuplicateContact(Long id, String email, String phoneNumber) {
        if (email != null && developerRepository.existsByEmailAndDeveloperIdNot(email, id)) {
            throw new ConflictException("A developer with email already exists: " + email);
        }
        if (phoneNumber != null && developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, id)) {
            throw new ConflictException("A developer with phone number already exists: " + phoneNumber);
        }
    }

    private void replaceSkills(Developer developer, List<String> skills) {
        if (developer.getSkills() != null) {
            developer.getSkills().clear();
        }
        developer.addSkills(new ArrayList<>(skills));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
