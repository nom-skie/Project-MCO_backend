package com.ws101.E_Proseso.Project.MCO.controller;

import com.ws101.E_Proseso.Project.MCO.dto.*;
import com.ws101.E_Proseso.Project.MCO.model.User;
import com.ws101.E_Proseso.Project.MCO.service.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Resident self-service profile endpoints.
 * All routes require an authenticated JWT regardless of role (RESIDENT, STAFF, ADMIN).
 * Route prefix: {@code /api/users}.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserProfileService userProfileService;

    /**
     * Returns the authenticated user's profile data.
     * Frontend: profile.html → {@code loadProfile()} in app.js.
     *
     * @param currentUser the authenticated user
     * @return 200 OK with a {@link UserProfile} DTO
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfile> getMyProfile(
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(userProfileService.getMyProfile(currentUser));
    }

    /**
     * Updates the authenticated user's personal information (name, email, phone).
     * Frontend: profile.html → {@code saveProfile()} in app.js.
     *
     * @param dto         the update payload from profile.html fields
     * @param currentUser the authenticated user
     * @return 200 OK with the updated {@link UserProfile}
     */
    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserProfile> updateMyProfile(
            @Valid @RequestBody UserProfileUpdate dto,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(userProfileService.updateMyProfile(currentUser, dto));
    }

    /**
     * Rotates the authenticated user's password after verifying the current one.
     * Frontend: profile.html → {@code changePassword()} in app.js.
     *
     * @param dto         contains {@code currentPassword} (for verification) and {@code newPassword}
     * @param currentUser the authenticated user
     * @return 204 No Content on success
     */
    @PutMapping("/me/password")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody PasswordChange dto,
            @AuthenticationPrincipal User currentUser) {
        userProfileService.changePassword(currentUser, dto);
        return ResponseEntity.noContent().build();
    }
}
