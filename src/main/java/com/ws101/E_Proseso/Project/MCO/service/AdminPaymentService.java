package com.ws101.E_Proseso.Project.MCO.service;

import com.ws101.E_Proseso.Project.MCO.exception.ResourceNotFoundException;
import com.ws101.E_Proseso.Project.MCO.dto.*;
import com.ws101.E_Proseso.Project.MCO.model.*;
import com.ws101.E_Proseso.Project.MCO.repository.DocumentRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Handles admin payment settlement for document requests.
 * Transitions {@link PaymentStatus} between UNPAID and PAID and records official receipt numbers.
 */
@Service
@RequiredArgsConstructor
public class AdminPaymentService {

    private final DocumentRequestRepository requestRepository;

    /**
     * Settles or reverses payment on a {@link DocumentRequest}.
     *
     * <p>Business rules:</p>
     * <ul>
     *   <li>Requests with {@link PaymentStatus#FREE} are immutable — their payment status cannot be changed.</li>
     *   <li>When marking PAID: {@code officialReceiptNo} must be present and non-blank.</li>
     *   <li>When marking UNPAID: clears {@code officialReceiptNo} regardless of input.</li>
     * </ul>
     *
     * @param requestId the {@link DocumentRequest} primary key from the URL path variable
     * @param dto       the payment update payload from the admin-payments.html modal
     * @return the updated {@link DocumentRequestSummary} reflecting the new payment state
     * @throws ResourceNotFoundException if no request exists with the given ID
     * @throws IllegalStateException     if the request is FREE and cannot be mutated
     * @throws IllegalArgumentException  if marking PAID without an official receipt number,
     *                                   or if the paymentStatus value is unrecognised
     */
    @Transactional
    public DocumentRequestSummary settlePayment(Long requestId, AdminPaymentUpdate dto) {
        DocumentRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Document request not found: id=" + requestId));

        if (request.getPaymentStatus() == PaymentStatus.FREE) {
            throw new IllegalStateException(
                    "Payment status cannot be changed for free documents (Ref: "
                            + request.getReferenceCode() + ").");
        }

        PaymentStatus incoming = parsePaymentStatus(dto.paymentStatus());

        if (incoming == PaymentStatus.PAID) {
            if (dto.officialReceiptNo() == null || dto.officialReceiptNo().isBlank()) {
                throw new IllegalArgumentException(
                        "Official receipt number is required when marking a request as PAID.");
            }
            request.setPaymentStatus(PaymentStatus.PAID);
            request.setOfficialReceiptNo(dto.officialReceiptNo().trim());
        } else {
            request.setPaymentStatus(PaymentStatus.UNPAID);
            request.setOfficialReceiptNo(null);
        }

        return mapToSummaryDto(requestRepository.save(request));
    }

    /**
     * Parses a raw payment status string to its {@link PaymentStatus} enum constant.
     *
     * @param raw the string value from the request body
     * @return the matching {@link PaymentStatus} enum constant
     * @throws IllegalArgumentException if the value is not {@code "PAID"} or {@code "UNPAID"}
     */
    private PaymentStatus parsePaymentStatus(String raw) {
        try {
            return PaymentStatus.valueOf(raw.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid paymentStatus value: '" + raw + "'. Expected PAID or UNPAID.");
        }
    }

    /**
     * Maps a {@link DocumentRequest} entity to a {@link DocumentRequestSummary} DTO.
     *
     * @param r the document request entity
     * @return the populated summary DTO
     */
    private DocumentRequestSummary mapToSummaryDto(DocumentRequest r) {
        return new DocumentRequestSummary(
                r.getId(), r.getReferenceCode(), r.getDocumentType(),
                r.getRequesterFirstName(), r.getRequesterLastName(),
                r.getAddress(), r.getPurpose(), r.getNotes(),
                r.getProcessingFee(), r.getStatus().name(),
                r.getPaymentStatus().name(), r.getOfficialReceiptNo(),
                r.getStaffNote(), r.getCreatedAt(), r.getUpdatedAt());
    }
}
