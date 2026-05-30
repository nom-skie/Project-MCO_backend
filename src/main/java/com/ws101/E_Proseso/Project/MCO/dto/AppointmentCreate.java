package com.ws101.E_Proseso.Project.MCO.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Payload for {@code POST /api/appointments}.
 * Maps from appointments.html: {@code #appt-request}, {@code selectedDate}, {@code selectedTime}.
 *
 * @param documentRequestId the numeric ID of the approved document request; must not be null
 * @param appointmentDate   the selected pickup date; must not be null
 * @param appointmentTime   the selected pickup time slot; must not be null
 */
public record AppointmentCreate(
        @NotNull Long      documentRequestId,
        @NotNull LocalDate appointmentDate,
        @NotNull LocalTime appointmentTime
) {}
