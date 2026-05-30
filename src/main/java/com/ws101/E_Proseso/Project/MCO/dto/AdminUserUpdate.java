package com.ws101.E_Proseso.Project.MCO.dto;

/**
 * Payload for {@code PATCH /api/admin/users/{id}}.
 * Maps from admin-users.html modal: {@code #user-modal-role} and {@code #user-modal-status}.
 * Both fields are nullable — only present fields are applied.
 *
 * @param role   one of {@code "RESIDENT"}, {@code "STAFF"}, {@code "ADMIN"} — null means no change
 * @param active {@code true} or {@code false} — null means no change
 */
public record AdminUserUpdate(String role, Boolean active) {}
