package com.ws101.E_Proseso.Project.MCO.controller;

import com.ws101.E_Proseso.Project.MCO.dto.*;
import com.ws101.E_Proseso.Project.MCO.model.User;
import com.ws101.E_Proseso.Project.MCO.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST controller for resident appointment scheduling and slot availability queries.
 */
@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AppointmentController {

    private final AppointmentService     appointmentService;
    private final AppointmentSlotService slotService;

    /**
     * Books a new document pickup appointment.
     * Validates that the chosen slot is available and that the date is a weekday.
     *
     * @param dto         the booking payload from appointments.html
     * @param currentUser the authenticated resident
     * @return 201 Created with the new {@link AppointmentSummary}
     */
    @PostMapping
    public ResponseEntity<AppointmentSummary> book(
            @RequestBody AppointmentCreate dto,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(appointmentService.bookAppointment(dto, currentUser.getId()));
    }

    /**
     * Returns the authenticated resident's full appointment history, chronologically ordered.
     *
     * @param currentUser the authenticated resident
     * @return 200 OK with the resident's list of {@link AppointmentSummary} records
     */
    @GetMapping("/me")
    public ResponseEntity<List<AppointmentSummary>> myAppointments(
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(
                appointmentService.getMyAppointments(currentUser.getId()));
    }

    /**
     * Returns the availability of all time slots for the given date.
     * Integrates with {@code selectDate()} in the frontend to disable booked slots.
     *
     * @param date the calendar date from the {@code ?date=YYYY-MM-DD} query parameter
     * @return 200 OK with a list of {@link SlotAvailability} records
     */
    @GetMapping("/slots")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<SlotAvailability>> getAvailableSlots(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(slotService.getAvailability(date));
    }

    /**
     * Diagnostic fallback endpoint that returns raw booked time strings for a given date.
     *
     * @param date the calendar date to query
     * @return 200 OK with a list of booked time strings (e.g. {@code ["09:00", "14:00"]})
     */
    @GetMapping("/booked-raw")
    public ResponseEntity<List<String>> getBookedSlotsRaw(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(appointmentService.getBookedSlotsForDate(date));
    }
}
