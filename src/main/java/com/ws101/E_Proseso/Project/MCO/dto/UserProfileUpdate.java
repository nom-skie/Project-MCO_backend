package com.ws101.E_Proseso.Project.MCO.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Payload for {@code PUT /api/users/me}.
 * Maps from profile.html {@code saveProfile()}: {@code #p-fname}, {@code #p-lname},
 * {@code #p-email}, {@code #p-phone}.
 *
 * @param firstName given name; must not be blank
 * @param lastName  family name; must not be blank
 * @param email     updated email address; must be a valid RFC-5322 address
 * @param phone     updated Philippine mobile number matching {@code 09XXXXXXXXX}
 */
public record UserProfileUpdate(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @Email @NotBlank String email,
        @Pattern(regexp = "^09\\d{9}$", message = "Phone must be a valid PH mobile number") String phone
) {}
