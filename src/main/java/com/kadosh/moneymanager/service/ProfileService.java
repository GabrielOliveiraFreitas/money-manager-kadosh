package com.kadosh.moneymanager.service;

import com.kadosh.moneymanager.dto.AuthDTO;
import com.kadosh.moneymanager.dto.ProfileDTO;
import com.kadosh.moneymanager.entity.ProfileEntity;
import com.kadosh.moneymanager.repository.ProfileRepository;
import com.kadosh.moneymanager.util.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;

@Service
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Value("${app.activation.url}")
    private String activationUrl;

    public ProfileService(ProfileRepository profileRepository, EmailService emailService, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.profileRepository = profileRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    public ProfileDTO registerProfile(ProfileDTO profileDTO) {
        var newProfile = toEntity(profileDTO);

        newProfile.setActivationToken(UUID.randomUUID().toString());
        newProfile = profileRepository.save(newProfile);

        String activationLink = activationUrl + "/api/v1.0/activate?token=" + newProfile.getActivationToken();
        String subject = "Activate your Money Manager account.";
        String body = "Click on the following link to activate your account: " + activationLink;

        emailService.sendEmail(newProfile.getEmail(), subject, body);

        return toDTO(newProfile);
    }

    public ProfileEntity toEntity(ProfileDTO profileDTO) {
        ProfileEntity profileEntity = new ProfileEntity();

        profileEntity.setId(profileEntity.getId());
        profileEntity.setFullName(profileDTO.getFullName());
        profileEntity.setEmail(profileDTO.getEmail());
        profileEntity.setPassword(passwordEncoder.encode(profileDTO.getPassword()));
        profileEntity.setProfileImageUrl(profileDTO.getProfileImageUrl());
        profileEntity.setCreateAt(profileDTO.getCreateAt());
        profileEntity.setUpdatedAt(profileDTO.getUpdatedAt());

        return profileEntity;
    }

    public ProfileDTO toDTO(ProfileEntity profileEntity) {
        ProfileDTO profileDTO = new ProfileDTO();

        profileDTO.setId(profileEntity.getId());
        profileDTO.setFullName(profileEntity.getFullName());
        profileDTO.setEmail(profileEntity.getEmail());
        profileDTO.setProfileImageUrl(profileEntity.getProfileImageUrl());
        profileDTO.setCreateAt(profileEntity.getCreateAt());
        profileDTO.setUpdatedAt(profileEntity.getUpdatedAt());

        return profileDTO;
    }

    public boolean activateProfile(String activationToken) {
        return profileRepository
                .findByActivationToken(activationToken)
                .map(profile -> {
                    profile.setIsActive(true);
                    profileRepository.save(profile);
                    return true;
                }).orElse(false);
    }

    public boolean isAccountActive(String email) {
        return profileRepository
                .findByEmail(email)
                .map(ProfileEntity::getIsActive)
                .orElse(false);
    }

    public ProfileEntity getCurrentProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return profileRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Profile not found with email: " + authentication.getName()));
    }

    public ProfileDTO getPublicProfile(String email) {
        ProfileEntity currentUser = null;

        if(email == null)
            currentUser = getCurrentProfile();
        else
            currentUser = profileRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Profile not found with email: " + email));

        assert currentUser != null;
        return new ProfileDTO(
                currentUser.getId(),
                currentUser.getFullName(),
                currentUser.getEmail(),
                currentUser.getProfileImageUrl(),
                currentUser.getCreateAt(),
                currentUser.getUpdatedAt()
        );
    }

    public Map<String, Object> authenticateAndGenerateToken(AuthDTO authDTO) {

        try {
            if(authDTO == null) throw new RuntimeException("AuthDTO is null");

            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    authDTO.getEmail(),
                    authDTO.getPassword()
            ));

            // Generated Jwt Token
            String token = jwtUtil.generateToken(authDTO.getEmail());

            return Map.of(
                    "token", token,
                    "user", getPublicProfile(authDTO.getEmail())
            );

        } catch (Exception e) {
            throw new RuntimeException("Invalid email or password." + e.getMessage());
        }

    }
}