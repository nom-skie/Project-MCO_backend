package com.ws101.E_Proseso.Project.MCO.controller;

import com.ws101.E_Proseso.Project.MCO.dto.*;
import com.ws101.E_Proseso.Project.MCO.model.User;
import com.ws101.E_Proseso.Project.MCO.service.DocumentRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST endpoints for document request operations.
 *
 * <p>Resident routes (authenticated):</p>
 * <ul>
 *   <li>{@code POST  /api/requests}       → {@code submitRequest()} in request.html</li>
 *   <li>{@code GET   /api/requests/me}    → {@code filterRequests()} in my-requests.html</li>
 *   <li>{@code GET   /api/requests/{ref}} → request-detail.html?ref=EP-2026-XXXX</li>
 * </ul>
 */
@RestController
@RequiredArgsConstructor
public class DocumentRequestController {

    private final DocumentRequestService requestService;

    /**
     * Submits the multi-step wizard payload from request.html.
     * Returns the reference code displayed in the success screen's {@code #ref-display} badge.
     *
     * @param dto         the validated request payload
     * @param currentUser the authenticated resident submitting the request
     * @return 201 Created with the new {@link DocumentRequestSummary}
     */
    @PostMapping("/api/requests")
    public ResponseEntity<DocumentRequestSummary> createRequest(
            @Valid @RequestBody DocumentRequestCreate dto,
            @AuthenticationPrincipal User currentUser) {
        DocumentRequestSummary result =
                requestService.createRequest(dto, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    /**
     * Returns the logged-in resident's request history, newest first.
     * Feeds the list in my-requests.html. The frontend filter tabs call
     * this endpoint once and filter the results client-side.
     *
     * @param currentUser the authenticated resident
     * @return 200 OK with the resident's list of {@link DocumentRequestSummary} records
     */
    @GetMapping("/api/requests/me")
    public ResponseEntity<List<DocumentRequestSummary>> getMyRequests(
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(requestService.getMyRequests(currentUser.getId()));
    }

    /**
     * Returns a single request by reference code for request-detail.html.
     * Enforces ownership — a resident cannot view another resident's request.
     *
     * @param ref         the reference code from the {@code ?ref=EP-2026-XXXX} query param
     * @param currentUser the authenticated user performing the lookup
     * @return 200 OK with the matching {@link DocumentRequestSummary}
     */
    @GetMapping("/api/requests/{ref}")
    public ResponseEntity<DocumentRequestSummary> getRequestByRef(
            @PathVariable String ref,
            @AuthenticationPrincipal User currentUser) {
        DocumentRequestSummary dto = requestService.getByReferenceCode(
                ref,
                currentUser.getId(),
                currentUser.getRole().name()
        );
        return ResponseEntity.ok(dto);
    }
}
