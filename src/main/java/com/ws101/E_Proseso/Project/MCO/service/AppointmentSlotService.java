package com.ws101.E_Proseso.Project.MCO.service;

import com.ws101.E_Proseso.Project.MCO.dto.SlotAvailability;
import com.ws101.E_Proseso.Project.MCO.model.AppointmentStatus;
import com.ws101.E_Proseso.Project.MCO.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Calculates available booking slots for a given calendar date.
 * Replaces the hardcoded {@code BOOKED} array in app.js's {@code renderTimeSlots()}.
 *
 * <p>Rules:</p>
 * <ul>
 *   <li>Barangay hall operates Monday–Friday only.</li>
 *   <li>Operating hours: 08:00–16:00 hourly; 12:00 (lunch break) is excluded.</li>
 *   <li>A slot is "taken" if at least one SCHEDULED appointment exists for it on that date.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class AppointmentSlotService {

    private final AppointmentRepository appointmentRepository;

    /** All time slots offered by the barangay hall on working days. */
    private static final List<LocalTime> ALL_SLOTS = List.of(
            LocalTime.of(8,  0),
            LocalTime.of(9,  0),
            LocalTime.of(10, 0),
            LocalTime.of(11, 0),
            // 12:00 excluded — lunch break
            LocalTime.of(13, 0),
            LocalTime.of(14, 0),
            LocalTime.of(15, 0),
            LocalTime.of(16, 0)
    );

    /**
     * Returns the availability of all time slots for the requested date.
     * Weekend dates return all slots as unavailable.
     *
     * @param date the calendar date from the {@code ?date=YYYY-MM-DD} query parameter
     * @return a list of {@link SlotAvailability} records, one per slot
     */
    @Transactional(readOnly = true)
    public List<SlotAvailability> getAvailability(LocalDate date) {
        if (isWeekend(date)) {
            return ALL_SLOTS.stream()
                    .map(t -> new SlotAvailability(t.toString(), false))
                    .collect(Collectors.toList());
        }

        Set<LocalTime> booked = appointmentRepository
                .findByAppointmentDateAndStatus(date, AppointmentStatus.SCHEDULED)
                .stream()
                .map(a -> a.getAppointmentTime())
                .collect(Collectors.toSet());

        return ALL_SLOTS.stream()
                .map(slot -> new SlotAvailability(slot.toString(), !booked.contains(slot)))
                .collect(Collectors.toList());
    }

    /**
     * Determines whether a given date falls on a weekend.
     *
     * @param d the date to check
     * @return {@code true} if Saturday or Sunday
     */
    private boolean isWeekend(LocalDate d) {
        return d.getDayOfWeek().getValue() >= 6;
    }
}
