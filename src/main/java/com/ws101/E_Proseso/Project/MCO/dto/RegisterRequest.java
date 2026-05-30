package com.ws101.E_Proseso.Project.MCO.dto;

import jakarta.validation.constraints.*;

/**
 * Payload for {@code POST /api/auth/register}.
 * Maps from register.html: {@code #fname}, {@code #lname}, {@code #reg-email},
 * {@code #reg-phone}, and {@code #reg-password}.
 *
 * @param firstName given name; must not be blank
 * @param lastName  family name; must not be blank
 * @param email     the desired account email; must be a valid RFC-5322 address
 * @param phone     Philippine mobile number matching the pattern {@code 09XXXXXXXXX}
 * @param password  desired password; must be at least 8 characters
 */
public record RegisterRequest(
        @NotBlank(message = "First name is required.")
        String firstName,

        @NotBlank(message = "Last name is required.")
        String lastName,

        @Email(message = "Please provide a valid email address.")
        @NotBlank(message = "Email is required.")
        String email,

        @Pattern(regexp = "^09\\d{9}$", message = "Phone must be in 09XXXXXXXXX format.")
        String phone,

        @NotBlank(message = "Password is required.")
        @Size(min = 8, message = "Password must be at least 8 characters.")
        String password
) {}
