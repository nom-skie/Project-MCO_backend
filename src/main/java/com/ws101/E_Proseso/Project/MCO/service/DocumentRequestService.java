package com.ws101.E_Proseso.Project.MCO.service;

import com.ws101.E_Proseso.Project.MCO.exception.ResourceNotFoundException;
import com.ws101.E_Proseso.Project.MCO.dto.*;
import com.ws101.E_Proseso.Project.MCO.model.*;
import com.ws101.E_Proseso.Project.MCO.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Year;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic for the document request lifecycle.
 * Coordinates between {@link DocumentRequestRepository} and the {@link NotificationService}.
 */
@Service
@RequiredArgsConstructor
public class DocumentRequestService {

    private final DocumentRequestRepository requestRepository;
    private final UserRepository            userRepository;
    private final NotificationService       notificationService;

    /**
     * Creates a new document request from the multi-step wizard in request.html.
     * Generates a unique reference code in the {@code EP-YYYY-XXXX} format.
     * The {@code paymentStatus} is auto-set to FREE at {@code @PrePersist} when {@code processingFee == 0}.
     *
     * @param dto    the validated wizard payload from {@link DocumentRequestCreate}
     * @param userId the authenticated resident's ID, resolved from the JWT
     * @return the summary DTO displayed on the success screen's {@code #ref-display} badge
     * @throws ResourceNotFoundException if the user is not found
     */
    @Transactional
    public DocumentRequestSummary createRequest(DocumentRequestCreate dto, Long userId) {
        User resident = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: id=" + userId));

        DocumentRequest request = DocumentRequest.builder()
                .referenceCode(generateReferenceCode())
                .requestedBy(resident)
                .documentType(dto.documentType())
                .requesterFirstName(dto.requesterFirstName())
                .requesterLastName(dto.requesterLastName())
                .address(dto.address())
                .purpose(dto.purpose())
                .notes(dto.notes())
                .processingFee(dto.processingFee())
                .build();

        DocumentRequest saved = requestRepository.save(request);

        notificationService.createNotification(
                resident, "📝", "Request received",
                "We received your request for " + dto.documentType()
                        + " (" + saved.getReferenceCode() + "). We'll review it shortly.",
                "request-detail.html?ref=" + saved.getReferenceCode()
        );

        return toSummaryDto(saved);
    }

    /**
     * Returns all requests for the logged-in resident, newest first.
     * Feeds the list in my-requests.html and the filter tab logic in app.js.
     *
     * @param userId the authenticated resident's primary key
     * @return a list of the resident's {@link DocumentRequestSummary} records
     */
    @Transactional(readOnly = true)
    public List<DocumentRequestSummary> getMyRequests(Long userId) {
        return requestRepository
                .findByRequestedByIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toSummaryDto).collect(Collectors.toList());
    }

    /**
     * Returns a single request by reference code.
     * Used by {@code request-detail.html?ref=EP-2026-XXXX}.
     * Enforces ownership — a resident cannot view another resident's request.
     *
     * @param ref                 the reference code from the query parameter
     * @param requestingUserId    the authenticated user's primary key
     * @param requestingUserRole  the authenticated user's role string
     * @return the matching {@link DocumentRequestSummary}
     * @throws ResourceNotFoundException if no request exists with the given reference code
     * @throws AccessDeniedException     if a non-admin resident attempts to view another's request
     */
    @Transactional(readOnly = true)
    public DocumentRequestSummary getByReferenceCode(String ref,
                                                     Long requestingUserId,
                                                     String requestingUserRole) {
        DocumentRequest request = requestRepository.findByReferenceCode(ref)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found: " + ref));

        boolean isOwner = request.getRequestedBy().getId().equals(requestingUserId);
        boolean isAdmin = requestingUserRole.equals("STAFF") || requestingUserRole.equals("ADMIN");

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You do not have access to this request.");
        }

        return toSummaryDto(request);
    }

    /**
     * Returns all document requests across all residents, newest first.
     * Used by {@code GET /api/admin/requests} to feed admin-requests.html
     * and the admin-dashboard.html recent list.
     *
     * @return a list of all {@link DocumentRequestSummary} records
     */
    @Transactional(readOnly = true)
    public List<DocumentRequestSummary> getAllRequests() {
        return requestRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(this::toSummaryDto).collect(Collectors.toList());
    }

    /**
     * Admin partial update — applies a new status and/or staff note to a request.
     * Fires a resident-facing notification on meaningful status transitions
     * (APPROVED, READY, REJECTED) so the unread dot appears in notifications.html.
     *
     * @param id  the document request primary key
     * @param dto contains an optional status and optional staffNote
     * @return the updated {@link DocumentRequestSummary}
     * @throws ResourceNotFoundException if no request exists with the given ID
     */
    @Transactional
    public DocumentRequestSummary adminUpdateRequest(Long id, AdminRequestUpdate dto) {
        DocumentRequest request = requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Document request not found: id=" + id));

        if (dto.status() != null)    request.setStatus(parseRequestStatus(dto.status()));
        if (dto.staffNote() != null) request.setStaffNote(dto.staffNote());

        DocumentRequest saved = requestRepository.save(request);
        notifyResidentOfStatusChange(saved);

        return toSummaryDto(saved);
    }

    /**
     * Returns all requests optionally filtered by status.
     * Used by admin-requests.html filter tabs.
     *
     * @param status the filter value, or {@code null} / {@code "all"} to return everything
     * @return a filtered list of {@link DocumentRequestSummary} records
     */
    @Transactional(readOnly = true)
    public List<DocumentRequestSummary> adminGetAllRequests(String status) {
        List<DocumentRequest> results =
                (status == null || status.equalsIgnoreCase("all"))
                        ? requestRepository.findAll()
                        : requestRepository.findByStatusOrderByCreatedAtAsc(
                        parseRequestStatus(status));
        return results.stream().map(this::toSummaryDto).collect(Collectors.toList());
    }

    /**
     * Generates a unique, year-scoped reference code.
     * Format: {@code EP-{YEAR}-{4-digit zero-padded sequence}} e.g. {@code EP-2026-0041}.
     *
     * @return a unique reference code string
     */
    private String generateReferenceCode() {
        int  year  = Year.now().getValue();
        long count = requestRepository.countRequestsForYear(year);
        return String.format("EP-%d-%04d", year, count + 1);
    }

    /**
     * Parses a raw status string to a {@link RequestStatus} enum constant.
     *
     * @param raw the string value from the request body or query parameter
     * @return the matching {@link RequestStatus} enum constant
     * @throws IllegalArgumentException if the value is not a valid status
     */
    private RequestStatus parseRequestStatus(String raw) {
        try {
            return RequestStatus.valueOf(raw.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid status value: '" + raw
                            + "'. Expected PENDING, APPROVED, READY, or REJECTED.");
        }
    }

    /**
     * Fires a resident-facing notification when a request reaches an actionable status.
     * PENDING transitions produce no notification.
     *
     * @param request the saved {@link DocumentRequest} with its updated status
     */
    private void notifyResidentOfStatusChange(DocumentRequest request) {
        String ref      = request.getReferenceCode();
        String type     = request.getDocumentType();
        User   resident = request.getRequestedBy();

        switch (request.getStatus()) {
            case APPROVED -> notificationService.createNotification(
                    resident, "✅", "Request approved",
                    "Your " + type + " (" + ref + ") has been approved by the barangay staff.",
                    "request-detail.html?ref=" + ref);
            case READY -> notificationService.createNotification(
                    resident, "📦", "Document ready for pickup",
                    "Your " + type + " (" + ref + ") is ready. Please pick it up at the barangay hall.",
                    "request-detail.html?ref=" + ref);
            case REJECTED -> notificationService.createNotification(
                    resident, "❌", "Request rejected",
                    "Your request for " + type + " (" + ref
                            + ") was not approved. Check the staff note for details.",
                    "request-detail.html?ref=" + ref);
            default -> { /* PENDING — no notification needed */ }
        }
    }

    /**
     * Maps a {@link DocumentRequest} entity to its summary DTO.
     * Single mapping method used across all service operations.
     *
     * @param r the document request entity
     * @return the populated {@link DocumentRequestSummary} DTO
     */
    private DocumentRequestSummary toSummaryDto(DocumentRequest r) {
        return new DocumentRequestSummary(
                r.getId(), r.getReferenceCode(), r.getDocumentType(),
                r.getRequesterFirstName(), r.getRequesterLastName(),
                r.getAddress(), r.getPurpose(), r.getNotes(),
                r.getProcessingFee(), r.getStatus().name(),
                r.getPaymentStatus().name(), r.getOfficialReceiptNo(),
                r.getStaffNote(), r.getCreatedAt(), r.getUpdatedAt());
    }
}
