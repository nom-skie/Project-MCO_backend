package com.ws101.E_Proseso.Project.MCO.model;

/**
 * Lifecycle states for a document request.
 * Maps directly from {@code STATUS_LABELS} in app.js: {@code { pending, approved, rejected, ready }}.
 * Stored as a STRING in the database (not ordinal) for readability and safe schema evolution.
 */
public enum RequestStatus {
    PENDING,
    APPROVED,
    REJECTED,
    /** "Ready for pickup" — matches the {@code badge-ready} CSS class in the frontend. */
    READY
}
