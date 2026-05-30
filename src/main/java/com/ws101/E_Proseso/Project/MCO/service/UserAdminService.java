package com.ws101.E_Proseso.Project.MCO.service;

import com.ws101.E_Proseso.Project.MCO.exception.ResourceNotFoundException;
import com.ws101.E_Proseso.Project.MCO.dto.*;
import com.ws101.E_Proseso.Project.MCO.model.*;
import com.ws101.E_Proseso.Project.MCO.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles administrative user identity management.
 * Supports listing all users and partially updating a user's role and active status.
 */
@Service
@RequiredArgsConstructor
public class UserAdminService {

    private final UserRepository userRepository;

    /**
     * Returns all registered users.
     * Feeds admin-users.html {@code renderUserList()} via {@code GET /api/admin/users}.
     *
     * @return a list of all {@link AdminUserSummary} records
     */
    @Transactional(readOnly = true)
    public List<AdminUserSummary> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToAdminDto).collect(Collectors.toList());
    }

    /**
     * Applies a partial update to a user's role and/or active status.
     * Null DTO fields are skipped — only present values are applied.
     *
     * <p>Self-modification guard: prevents an admin from deactivating or downgrading
     * their own account, protecting against accidental self-lockout.</p>
     *
     * @param targetUserId   the primary key of the user to modify (URL path variable)
     * @param dto            the partial update payload from the admin-users.html modal
     * @param requestingUser the authenticated admin performing the action
     * @return the updated {@link AdminUserSummary}
     * @throws ResourceNotFoundException if the target user is not found
     * @throws IllegalStateException     if an admin attempts to modify their own account
     * @throws IllegalArgumentException  if the role value is unrecognised
     */
    @Transactional
    public AdminUserSummary updateUser(Long targetUserId,
                                       AdminUserUpdate dto,
                                       User requestingUser) {
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found: id=" + targetUserId));

        if (target.getId().equals(requestingUser.getId())) {
            throw new IllegalStateException(
                    "Administrators cannot modify their own role or account status via this endpoint.");
        }

        if (dto.role()   != null) target.setRole(parseRole(dto.role()));
        if (dto.active() != null) target.setActive(dto.active());

        return mapToAdminDto(userRepository.save(target));
    }

    /**
     * Parses a raw role string to a {@link Role} enum constant.
     *
     * @param raw the string value from the request body
     * @return the matching {@link Role} enum constant
     * @throws IllegalArgumentException if the value is not a valid role
     */
    private Role parseRole(String raw) {
        try {
            return Role.valueOf(raw.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid role value: '" + raw + "'. Expected RESIDENT, STAFF, or ADMIN.");
        }
    }

    /**
     * Maps a {@link User} entity to an {@link AdminUserSummary} DTO.
     *
     * @param u the user entity
     * @return the populated {@link AdminUserSummary}
     */
    private AdminUserSummary mapToAdminDto(User u) {
        return new AdminUserSummary(u.getId(), u.getFirstName(), u.getLastName(),
                u.getEmail(), u.getPhone(), u.getRole().name(),
                u.isActive(), u.getCreatedAt());
    }
}
