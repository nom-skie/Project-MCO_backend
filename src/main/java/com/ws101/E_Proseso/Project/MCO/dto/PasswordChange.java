package com.ws101.E_Proseso.Project.MCO.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Payload for {@code PUT /api/users/me/password}.
 * Maps from profile.html {@code changePassword()}: {@code #p-current} and {@code #p-new}.
 *
 * @param currentPassword the resident's existing password for verification
 * @param newPassword     the desired new password; must be at least 8 characters
 */
public record PasswordChange(
        @NotBlank String currentPassword,
        @NotBlank @Size(min = 8, message = "New password must be at least 8 characters") String newPassword
) {}
