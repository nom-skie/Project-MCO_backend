package com.ws101.E_Proseso.Project.MCO.service;

import com.ws101.E_Proseso.Project.MCO.dto.*;
import com.ws101.E_Proseso.Project.MCO.model.User;
import com.ws101.E_Proseso.Project.MCO.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles resident self-service profile reads and mutations.
 * All methods operate on the currently authenticated user — no admin elevation is required.
 */
@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final UserRepository  userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Fetches and returns the authenticated user's profile.
     * Feeds profile.html via {@code GET /api/users/me}.
     *
     * @param currentUser the authenticated user (injected by Spring Security)
     * @return the user's {@link UserProfile} DTO
     */
    @Transactional(readOnly = true)
    public UserProfile getMyProfile(User currentUser) {
        return mapToProfileDto(currentUser);
    }

    /**
     * Updates the authenticated user's non-sensitive fields.
     * Re-validates email uniqueness when the address is being changed.
     *
     * @param currentUser the authenticated resident
     * @param dto         the new profile values from profile.html fields
     * @return the updated {@link UserProfile} DTO
     * @throws IllegalArgumentException if the new email is already registered by another account
     */
    @Transactional
    public UserProfile updateMyProfile(User currentUser, UserProfileUpdate dto) {
        if (!currentUser.getEmail().equalsIgnoreCase(dto.email())) {
            if (userRepository.existsByEmail(dto.email())) {
                throw new IllegalArgumentException(
                        "The email address '" + dto.email() + "' is already registered.");
            }
        }

        currentUser.setFirstName(dto.firstName().trim());
        currentUser.setLastName(dto.lastName().trim());
        currentUser.setEmail(dto.email().trim().toLowerCase());
        currentUser.setPhone(dto.phone());

        return mapToProfileDto(userRepository.save(currentUser));
    }

    /**
     * Rotates the authenticated user's password.
     * Verifies the current password before applying the new one,
     * and prevents reuse of the existing password.
     *
     * @param currentUser the authenticated resident
     * @param dto         contains {@code currentPassword} (for verification) and {@code newPassword}
     * @throws IllegalArgumentException if the current password is incorrect,
     *                                  or if the new password is the same as the current one
     */
    @Transactional
    public void changePassword(User currentUser, PasswordChange dto) {
        if (!passwordEncoder.matches(dto.currentPassword(), currentUser.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }

        if (passwordEncoder.matches(dto.newPassword(), currentUser.getPassword())) {
            throw new IllegalArgumentException(
                    "New password must differ from the current password.");
        }

        currentUser.setPassword(passwordEncoder.encode(dto.newPassword()));
        userRepository.save(currentUser);
    }

    /**
     * Maps a {@link User} entity to a {@link UserProfile} DTO.
     *
     * @param u the user entity
     * @return the populated {@link UserProfile}
     */
    private UserProfile mapToProfileDto(User u) {
        return new UserProfile(u.getId(), u.getFirstName(), u.getLastName(),
                u.getEmail(), u.getPhone(), u.getRole().name());
    }
}
