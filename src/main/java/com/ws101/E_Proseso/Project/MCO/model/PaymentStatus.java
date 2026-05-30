package com.ws101.E_Proseso.Project.MCO.model;

/**
 * Payment state for a document request.
 * Maps from {@code PAY_STATUS_LABELS} in app.js: {@code { unpaid, paid, free }}.
 * {@code FREE} is applied automatically at {@code @PrePersist} when {@code processingFee == 0}.
 */
public enum PaymentStatus {
    UNPAID,
    PAID,
    FREE
}
