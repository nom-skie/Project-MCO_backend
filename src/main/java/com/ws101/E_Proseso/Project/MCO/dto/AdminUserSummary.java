package com.ws101.E_Proseso.Project.MCO.dto;

import java.time.LocalDateTime;

/**
 * Response record for {@code GET /api/admin/users}.
 * Feeds admin-users.html {@code renderUserList()}.
 * The password hash is never included.
 *
 * @param id        internal user primary key
 * @param firstName given name
 * @param lastName  family name
 * @param email     registered email address
 * @param phone     Philippine mobile number
 * @param role      one of {@code "RESIDENT"}, {@code "STAFF"}, {@code "ADMIN"}
 * @param active    {@code false} indicates the account is deactivated
 * @param createdAt registration timestamp
 */
public record AdminUserSummary(
        Long          id,
        String        firstName,
        String        lastName,
        String        email,
        String        phone,
        String        role,
        boolean       active,
        LocalDateTime createdAt
) {}

