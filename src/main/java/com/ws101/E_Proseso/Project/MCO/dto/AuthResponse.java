package com.ws101.E_Proseso.Project.MCO.dto;

/**
 * Response body returned by both {@code /api/auth/register} and {@code /api/auth/login}.
 * The password is never included.
 *
 * @param token     the signed JWT to store in {@code localStorage}
 * @param id        the user's internal primary key
 * @param firstName the user's given name
 * @param lastName  the user's family name
 * @param email     the user's email address
 * @param role      one of {@code "RESIDENT"}, {@code "STAFF"}, {@code "ADMIN"}
 */
public record AuthResponse(
        String token,
        Long   id,
        String firstName,
        String lastName,
        String email,
        String role
) {}
