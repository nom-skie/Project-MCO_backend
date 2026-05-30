package com.ws101.E_Proseso.Project.MCO.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Response record for resident and admin appointment list views.
 *
 * @param id              internal appointment primary key
 * @param referenceCode   e.g. {@code "EP-2026-0041"}
 * @param documentType    e.g. {@code "Barangay clearance"}
 * @param residentName    full name of the booking resident
 * @param appointmentDate the scheduled pickup date
 * @param appointmentTime the scheduled pickup time slot
 * @param pickupWindow    e.g. {@code "Window 1"}
 * @param status          maps to {@code APPT_STATUS_LABELS} in app.js
 * @param note            optional staff note
 * @param createdAt       booking creation timestamp
 */
public record AppointmentSummary(
        Long              id,
        String            referenceCode,
        String            documentType,
        String            residentName,
        LocalDate         appointmentDate,
        LocalTime         appointmentTime,
        String            pickupWindow,
        String            status,
        String            note,
        LocalDateTime     createdAt
) {}
