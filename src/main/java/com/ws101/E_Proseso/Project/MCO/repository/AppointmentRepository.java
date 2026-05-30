package com.ws101.E_Proseso.Project.MCO.repository;

import com.ws101.E_Proseso.Project.MCO.model.*;
import com.ws101.E_Proseso.Project.MCO.service.AppointmentSlotService;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.*;
import java.util.List;

/**
 * Spring Data JPA repository for {@link Appointment} entities.
 */
@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    /**
     * Returns all appointments for a resident, ordered by date then time ascending.
     * Feeds the "My upcoming appointments" list on appointments.html.
     *
     * @param userId the resident's primary key
     * @return a chronologically ordered list of the resident's appointments
     */
    List<Appointment> findByBookedByIdOrderByAppointmentDateAscAppointmentTimeAsc(Long userId);

    /**
     * Returns all appointments across all residents, ordered by date then time ascending.
     * Feeds the admin appointments view.
     *
     * @return a chronologically ordered list of all appointments
     */
    List<Appointment> findAllByOrderByAppointmentDateAscAppointmentTimeAsc();

    /**
     * Returns all appointments for a resident, ordered by creation date descending.
     *
     * @param userId the resident's primary key
     * @return a list of the resident's appointments, newest first
     */
    List<Appointment> findByBookedByIdOrderByCreatedAtDesc(Long userId);

    /**
     * Returns all appointments on a given date with a specific status.
     * Used by {@link AppointmentSlotService} to identify booked slots —
     * only SCHEDULED appointments block a slot (CANCELLED and NO_SHOW free it up).
     *
     * @param date   the date to query
     * @param status the appointment status to filter by
     * @return a list of appointments matching the date and status
     */
    List<Appointment> findByAppointmentDateAndStatus(LocalDate date, AppointmentStatus status);

    /**
     * Returns all appointments ordered by creation date descending.
     *
     * @return all appointments, newest first
     */
    List<Appointment> findAllByOrderByCreatedAtDesc();

    /**
     * Returns all appointments on a given date regardless of status.
     *
     * @param appointmentDate the date to query
     * @return a list of all appointments on that date
     */
    List<Appointment> findByAppointmentDate(LocalDate appointmentDate);

    /**
     * Collision check — determines whether a time slot on a given date is already booked.
     * Used before saving a new appointment to prevent double-booking.
     *
     * @param date the appointment date
     * @param time the appointment time slot
     * @return {@code true} if a record already exists for this date and time
     */
    boolean existsByAppointmentDateAndAppointmentTime(LocalDate date, LocalTime time);

    /**
     * Returns the booked time slots for a given date.
     * Only SCHEDULED appointments are included; cancelled/no-show slots are treated as available.
     *
     * @param date the date to query
     * @return a list of booked {@link LocalTime} values
     */
    @Query("SELECT a.appointmentTime FROM Appointment a " +
            "WHERE a.appointmentDate = :date AND a.status = 'SCHEDULED'")
    List<LocalTime> findBookedTimesForDate(@Param("date") LocalDate date);
}
