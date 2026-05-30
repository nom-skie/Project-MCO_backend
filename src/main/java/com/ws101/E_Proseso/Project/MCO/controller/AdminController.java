package com.ws101.E_Proseso.Project.MCO.controller;

import com.ws101.E_Proseso.Project.MCO.dto.*;
import com.ws101.E_Proseso.Project.MCO.model.User;
import com.ws101.E_Proseso.Project.MCO.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Handles all administrative operations for the E-Proseso barangay system.
 * All endpoints require ADMIN or STAFF role unless otherwise specified,
 * enforced by the JWT security filter chain and {@code @PreAuthorize}.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminController {

    private final DocumentRequestService documentRequestService;
    private final AppointmentService     appointmentService;
    private final AdminPaymentService    adminPaymentService;
    private final UserAdminService       userAdminService;

    // ── Document Requests ─────────────────────────────────────────────────────

    /**
     * Returns all document requests submitted by any resident.
     * Feeds admin-requests.html.
     *
     * @return 200 OK with a list of all {@link DocumentRequestSummary} records
     */
    @GetMapping("/requests")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<List<DocumentRequestSummary>> getAllRequests() {
        return ResponseEntity.ok(documentRequestService.getAllRequests());
    }

    /**
     * Partially updates the status and optional staff note of a document request.
     *
     * @param id  the document request primary key from the URL path
     * @param dto the update payload from the admin-requests.html modal
     * @return 200 OK with the updated {@link DocumentRequestSummary}
     */
    @PatchMapping("/requests/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<DocumentRequestSummary> updateRequest(
            @PathVariable Long id,
            @Valid @RequestBody AdminRequestUpdate dto) {
        return ResponseEntity.ok(documentRequestService.adminUpdateRequest(id, dto));
    }

    // ── Payment Settlement ────────────────────────────────────────────────────

    /**
     * Settles or reverses the payment status of a document request.
     * Requires an official receipt number when transitioning to PAID.
     *
     * @param id  the document request primary key from the URL path
     * @param dto the payment update payload from the admin-payments.html modal
     * @return 200 OK with the updated {@link DocumentRequestSummary}
     */
    @PatchMapping("/requests/{id}/payment")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<DocumentRequestSummary> settlePayment(
            @PathVariable Long id,
            @Valid @RequestBody AdminPaymentUpdate dto) {
        return ResponseEntity.ok(adminPaymentService.settlePayment(id, dto));
    }

    // ── Appointments ──────────────────────────────────────────────────────────

    /**
     * Returns all appointments across all residents.
     * Feeds admin-appointments.html.
     *
     * @return 200 OK with a list of all {@link AppointmentSummary} records
     */
    @GetMapping("/appointments")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<List<AppointmentSummary>> getAllAppointments() {
        return ResponseEntity.ok(appointmentService.adminGetAll());
    }

    /**
     * Updates the status and optional note of a single appointment.
     *
     * @param id  the appointment primary key from the URL path
     * @param dto the update payload from the admin-appointments.html modal
     * @return 200 OK with the updated {@link AppointmentSummary}
     */
    @PatchMapping("/appointments/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<AppointmentSummary> updateAppointment(
            @PathVariable Long id,
            @Valid @RequestBody AdminAppointmentUpdate dto) {
        return ResponseEntity.ok(appointmentService.adminUpdateAppointment(id, dto));
    }

    // ── User Administration ───────────────────────────────────────────────────

    /**
     * Returns all registered user accounts.
     * Restricted to the ADMIN role only; STAFF cannot access this endpoint.
     *
     * @return 200 OK with a list of all {@link AdminUserSummary} records
     */
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AdminUserSummary>> getAllUsers() {
        return ResponseEntity.ok(userAdminService.getAllUsers());
    }

    /**
     * Partially updates a user's role and/or active status.
     * Restricted to ADMIN only. An admin cannot modify their own account via this endpoint.
     *
     * @param id           the target user's primary key from the URL path
     * @param dto          the update payload from the admin-users.html modal
     * @param currentAdmin the authenticated admin performing the action
     * @return 200 OK with the updated {@link AdminUserSummary}
     */
    @PatchMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AdminUserSummary> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody AdminUserUpdate dto,
            @AuthenticationPrincipal User currentAdmin) {
        return ResponseEntity.ok(userAdminService.updateUser(id, dto, currentAdmin));
    }
}
