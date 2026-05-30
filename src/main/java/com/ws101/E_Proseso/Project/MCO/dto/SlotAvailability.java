package com.ws101.E_Proseso.Project.MCO.dto;

/**
 * Response item for {@code GET /api/appointments/slots?date=YYYY-MM-DD}.
 * Replaces the hardcoded {@code BOOKED_SLOTS} array in app.js's {@code renderTimeSlots()}.
 *
 * @param time      24-hour time string (e.g. {@code "08:00"}, {@code "14:00"})
 * @param available {@code false} when this slot already has a SCHEDULED appointment
 */
public record SlotAvailability(String time, boolean available) {}
