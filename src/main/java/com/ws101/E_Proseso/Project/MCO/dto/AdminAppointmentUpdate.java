package com.ws101.E_Proseso.Project.MCO.dto;

/**
 * Payload for {@code PATCH /api/admin/appointments/{id}}.
 * Maps from the admin-appointments.html modal fields:
 * {@code #appt-modal-status} and {@code #appt-modal-note}.
 *
 * @param status one of {@code "SCHEDULED"}, {@code "COMPLETED"}, {@code "CANCELLED"}, {@code "NO_SHOW"}
 * @param note   optional staff note about the appointment outcome
 */
public record AdminAppointmentUpdate(String status, String note) {}
