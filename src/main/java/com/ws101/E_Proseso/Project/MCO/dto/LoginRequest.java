package com.ws101.E_Proseso.Project.MCO.dto;

import jakarta.validation.constraints.*;

/**
 * Payload for {@code POST /api/auth/login}.
 * Maps from login.html: {@code #login-email} and {@code #login-password}.
 *
 * @param email    the user's registered email address; must be a valid RFC-5322 address
 * @param password the user's password; must not be blank
 */
public record LoginRequest(
        @Email(message = "Please provide a valid email address.")
        @NotBlank(message = "Email is required.")
        String email,

        @NotBlank(message = "Password is required.")
        String password
) {}
