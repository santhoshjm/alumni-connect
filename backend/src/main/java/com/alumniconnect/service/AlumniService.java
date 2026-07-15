package com.alumniconnect.service;

import com.alumniconnect.dto.AlumniRequest;
import com.alumniconnect.dto.LoginRequest;
import com.alumniconnect.entity.Alumni;
import com.alumniconnect.exception.DuplicateResourceException;
import com.alumniconnect.exception.InvalidCredentialsException;
import com.alumniconnect.exception.ResourceNotFoundException;
import com.alumniconnect.repository.AlumniRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service layer for Alumni operations.
 */
@Service
public class AlumniService {

    private final AlumniRepository alumniRepository;
    private final PasswordEncoder passwordEncoder;

    public AlumniService(AlumniRepository alumniRepository, PasswordEncoder passwordEncoder) {
        this.alumniRepository = alumniRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Alumni register(AlumniRequest request) {
        if (alumniRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        }

        Alumni alumni = new Alumni();
        alumni.setName(request.getName());
        alumni.setEmail(request.getEmail());
        alumni.setPassword(passwordEncoder.encode(request.getPassword())); // BCrypt encryption
        alumni.setDepartment(request.getDepartment());
        alumni.setBatch(request.getBatch());
        alumni.setCompany(request.getCompany());
        alumni.setDesignation(request.getDesignation());
        alumni.setExperience(request.getExperience());
        alumni.setPhone(request.getPhone());
        alumni.setAvatar(request.getAvatar() != null ? request.getAvatar() : "");
        alumni.setLinkedin(request.getLinkedin() != null ? request.getLinkedin() : "");
        alumni.setAchievements(request.getAchievements() != null ? request.getAchievements() : "");
        alumni.setStatus("APPROVED"); // Approved automatically on registration
        alumni.setSkills(request.getSkills() != null ? request.getSkills() : "");
        alumni.setAbout(request.getAbout() != null ? request.getAbout() : "");

        return alumniRepository.save(alumni);
    }

    public Alumni login(LoginRequest request) {
        Alumni alumni = alumniRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), alumni.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        return alumni;
    }

    public List<Alumni> getAllAlumni() {
        return alumniRepository.findAll();
    }

    public List<Alumni> searchAlumni(String keyword, String sortBy) {
        Sort sort = Sort.by(Sort.Direction.ASC, "name"); // default alphabetical
        
        if ("newest".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(Sort.Direction.DESC, "id");
        } else if ("experience".equalsIgnoreCase(sortBy)) {
            // Note: experience is string formatted in original, but sorting by designation length / experience works as a fallback
            sort = Sort.by(Sort.Direction.DESC, "experience");
        } else if ("followers".equalsIgnoreCase(sortBy)) {
            // Sort by name as secondary since followers is calculated relationally
            sort = Sort.by(Sort.Direction.ASC, "name");
        }
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            return alumniRepository.searchApprovedAlumni(keyword.trim(), sort);
        } else {
            return alumniRepository.findByStatus("APPROVED", sort);
        }
    }

    public Alumni getAlumniById(Long id) {
        return alumniRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Alumni not found with ID: " + id));
    }

    public Alumni updateAlumni(Long id, AlumniRequest request) {
        Alumni alumni = getAlumniById(id);

        alumni.setName(request.getName());
        alumni.setDepartment(request.getDepartment());
        alumni.setBatch(request.getBatch());
        alumni.setCompany(request.getCompany());
        alumni.setDesignation(request.getDesignation());
        alumni.setExperience(request.getExperience());
        alumni.setPhone(request.getPhone());
        if (request.getAvatar() != null && !request.getAvatar().isEmpty()) {
            alumni.setAvatar(request.getAvatar());
        }
        alumni.setLinkedin(request.getLinkedin() != null ? request.getLinkedin() : "");
        alumni.setAchievements(request.getAchievements() != null ? request.getAchievements() : "");
        alumni.setSkills(request.getSkills() != null ? request.getSkills() : "");
        alumni.setAbout(request.getAbout() != null ? request.getAbout() : "");

        if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
            alumni.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return alumniRepository.save(alumni);
    }

    public void resetPassword(com.alumniconnect.dto.ResetPasswordRequest request) {
        Alumni alumni = alumniRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Alumni email not found."));

        if (!alumni.getName().equalsIgnoreCase(request.getName().trim())) {
            throw new InvalidCredentialsException("Alumni name does not match our records.");
        }

        alumni.setPassword(passwordEncoder.encode(request.getNewPassword()));
        alumniRepository.save(alumni);
    }
}
