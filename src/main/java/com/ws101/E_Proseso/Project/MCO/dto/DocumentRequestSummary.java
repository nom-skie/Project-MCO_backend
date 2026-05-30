package com.ws101.E_Proseso.Project.MCO.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Response record for resident-facing list and detail views.
 * Feeds my-requests.html rows and request-detail.html.
 * Never exposes User entity internals.
 *
 * @param id                  internal primary key
 * @param referenceCode       e.g. {@code "EP-2026-0041"}
 * @param documentType        e.g. {@code "Barangay clearance"}
 * @param requesterFirstName  given name as submitted in the request form
 * @param requesterLastName   family name as submitted in the request form
 * @param address             home address as submitted
 * @param purpose             stated purpose of the request
 * @param notes               optional free-text notes
 * @param processingFee       fee in Philippine Peso
 * @param status              one of {@code "PENDING"}, {@code "APPROVED"}, {@code "REJECTED"}, {@code "READY"}
 * @param paymentStatus       one of {@code "UNPAID"}, {@code "PAID"}, {@code "FREE"}
 * @param officialReceiptNo   populated once payment is settled; null otherwise
 * @param staffNote           optional note added by staff; visible to the resident
 * @param createdAt           submission timestamp
 * @param updatedAt           last-modified timestamp
 */
public record DocumentRequestSummary(
        Long          id,
        String        referenceCode,
        String        documentType,
        String        requesterFirstName,
        String        requesterLastName,
        String        address,
        String        purpose,
        String        notes,
        BigDecimal    processingFee,
        String        status,
        String        paymentStatus,
        String        officialReceiptNo,
        String        staffNote,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
