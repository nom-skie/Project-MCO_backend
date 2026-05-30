package com.ws101.E_Proseso.Project.MCO.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.*;

/**
 * JPA Entity for a document pickup appointment booked by a resident.
 *
 * <p>One {@link DocumentRequest} can have at most one active Appointment in practice.
 * The relationship is modelled as Many-to-One (rather than strict One-to-One) to allow
 * rescheduling history if that requirement is added in the future.</p>
 *
 * <p>The booking UI is in appointments.html — residents select a date from the
 * calendar and a time slot, then POST to {@code /api/appointments}.</p>
 */
@Entity
@Table(name = "appointments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The resident who booked this appointment.
     * LAZY fetch — the full User graph is not needed when listing appointments.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User bookedBy;

    /**
     * The document request this appointment is associated with.
     * Linked by foreign key to the {@link DocumentRequest} primary key internally;
     * referenced by reference code (e.g. EP-2026-0041) in the UI.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_request_id", nullable = false)
    private DocumentRequest documentRequest;

    /**
     * Pickup date — maps from {@code selectedDate} in app.js.
     * Stored as {@link java.time.LocalDate} (no time component).
     * Weekends and past dates are rejected at the service layer,
     * mirroring the disabled-day logic in {@code renderCalendar()} in app.js.
     */
    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;

    /**
     * Time slot — maps from the {@code TIMES} array in app.js.
     * Stored as {@link java.time.LocalTime} for proper comparison and sorting.
     * A uniqueness constraint on (date + time) prevents double-booking.
     */
    @Column(name = "appointment_time", nullable = false)
    private LocalTime appointmentTime;

    /**
     * Barangay hall window/station assigned for this pickup.
     * Defaults to {@code "Window 1"} unless explicitly set by staff.
     */
    @Column(name = "pickup_window", length = 30)
    @Builder.Default
    private String pickupWindow = "Window 1";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AppointmentStatus status = AppointmentStatus.SCHEDULED;

    /**
     * Optional staff note about this appointment.
     * Maps from admin-appointments.html {@code #appt-modal-note}.
     */
    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    private void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
