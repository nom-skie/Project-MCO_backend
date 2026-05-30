package com.ws101.E_Proseso.Project.MCO.model;

/**
 * Lifecycle states for a barangay pickup appointment.
 * Maps from {@code APPT_STATUS_LABELS} in app.js:
 * {@code { scheduled, completed, cancelled, no-show }}.
 */
public enum AppointmentStatus {
    SCHEDULED,
    COMPLETED,
    CANCELLED,
    /** Stored as {@code "NO_SHOW"} in the database; displayed as "No-show" in the UI. */
    NO_SHOW
}
