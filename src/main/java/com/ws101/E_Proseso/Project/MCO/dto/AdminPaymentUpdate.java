package com.ws101.E_Proseso.Project.MCO.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Payload for {@code PATCH /api/admin/requests/{id}/payment}.
 * Maps from admin-payments.html modal fields:
 * {@code #pay-modal-status} and {@code #pay-modal-or}.
 *
 * <p>{@code officialReceiptNo} is required when {@code paymentStatus} is {@code "PAID"}
 * and is cleared when {@code paymentStatus} is {@code "UNPAID"}.</p>
 *
 * @param paymentStatus    one of {@code "PAID"} or {@code "UNPAID"}; must not be blank
 * @param officialReceiptNo e.g. {@code "OR-2026-00123"} — optional for UNPAID
 */
public record AdminPaymentUpdate(
        @NotBlank String paymentStatus,
        String officialReceiptNo
) {}
