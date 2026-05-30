package com.ws101.E_Proseso.Project.MCO.dto;

/**
 * Payload for {@code PATCH /api/admin/requests/{id}}.
 * Maps from admin-requests.html modal fields: {@code #modal-status} and {@code #modal-note}.
 * All fields are nullable — only present fields are applied (partial update).
 *
 * @param status    one of {@code "PENDING"}, {@code "APPROVED"}, {@code "REJECTED"}, {@code "READY"}
 * @param staffNote optional message visible to the resident on request-detail.html
 */
public record AdminRequestUpdate(String status, String staffNote) {}
