package com.ws101.E_Proseso.Project.MCO.service;

import com.ws101.E_Proseso.Project.MCO.exception.ResourceNotFoundException;
import com.ws101.E_Proseso.Project.MCO.dto.*;
import com.ws101.E_Proseso.Project.MCO.model.*;
import com.ws101.E_Proseso.Project.MCO.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic for appointment booking and lifecycle management.
 */
@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository     appointmentRepository;
    private final DocumentRequestRepository requestRepository;
    private final UserRepository            userRepository;
    private final NotificationService       notificationService;

    /**
     * Books a new appointment for a document pickup.
     *
     * <p>Enforces:</p>
     * <ul>
     *   <li>No weekend bookings (mirrors the disabled-day logic in {@code renderCalendar()} in app.js).</li>
     *   <li>No double-booking of the same date and time slot.</li>
     * </ul>
     * <p>Fires an "Appointment confirmed" notification to the resident on success.</p>
     *
     * @param dto    the booking payload from appointments.html
     * @param userId the authenticated resident's primary key
     * @return the new {@link AppointmentSummary}
     * @throws IllegalArgumentException  if the selected date is a weekend
     * @throws IllegalStateException     if the time slot is already booked
     * @throws ResourceNotFoundException if the user or document request is not found
     */
    @Transactional
    public AppointmentSummary bookAppointment(AppointmentCreate dto, Long userId) {
        int dow = dto.appointmentDate().getDayOfWeek().getValue();
        if (dow == 6 || dow == 7) {
            throw new IllegalArgumentException("Appointments are not available on weekends.");
        }

        if (appointmentRepository.existsByAppointmentDateAndAppointmentTime(
                dto.appointmentDate(), dto.appointmentTime())) {
            throw new IllegalStateException("This time slot is already booked.");
        }

        User resident = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with ID: " + userId));
        DocumentRequest request = requestRepository.findById(dto.documentRequestId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Document request not found with ID: " + dto.documentRequestId()));

        Appointment appointment = Appointment.builder()
                .bookedBy(resident)
                .documentRequest(request)
                .appointmentDate(dto.appointmentDate())
                .appointmentTime(dto.appointmentTime())
                .build();

        Appointment saved = appointmentRepository.save(appointment);

        notificationService.createNotification(
                resident, "📅", "Appointment confirmed",
                "Your pickup appointment on " + dto.appointmentDate()
                        + " at " + dto.appointmentTime() + " has been confirmed.",
                "appointments.html"
        );

        return toDto(saved);
    }

    /**
     * Returns all appointments for the logged-in resident, ordered chronologically.
     *
     * @param userId the authenticated resident's primary key
     * @return a list of the resident's {@link AppointmentSummary} records
     */
    @Transactional(readOnly = true)
    public List<AppointmentSummary> getMyAppointments(Long userId) {
        return appointmentRepository
                .findByBookedByIdOrderByAppointmentDateAscAppointmentTimeAsc(userId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    /**
     * Returns all appointments across all residents, ordered chronologically.
     * Feeds the admin appointments view.
     *
     * @return a list of all {@link AppointmentSummary} records
     */
    @Transactional(readOnly = true)
    public List<AppointmentSummary> adminGetAll() {
        return appointmentRepository
                .findAllByOrderByAppointmentDateAscAppointmentTimeAsc()
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    /**
     * Admin partial update — applies status and note changes to an appointment.
     * Used by {@code PATCH /api/admin/appointments/{id}}.
     *
     * @param id  the appointment primary key
     * @param dto the update payload from the admin-appointments.html modal
     * @return the updated {@link AppointmentSummary}
     * @throws ResourceNotFoundException if no appointment exists with the given ID
     */
    @Transactional
    public AppointmentSummary adminUpdateAppointment(Long id, AdminAppointmentUpdate dto) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Appointment not found with ID: " + id));

        if (dto.status() != null) {
            appointment.setStatus(
                    AppointmentStatus.valueOf(dto.status().toUpperCase().replace("-", "_")));
        }
        if (dto.note() != null) {
            appointment.setNote(dto.note());
        }

        return toDto(appointmentRepository.save(appointment));
    }

    /**
     * Returns all booked time strings for a given date.
     * Cancelled appointments are excluded so freed slots are shown as available.
     * Feeds {@code GET /api/appointments/booked-raw} for diagnostic use.
     *
     * @param date the date to query
     * @return a list of booked time strings (e.g. {@code ["09:00", "14:00"]})
     */
    @Transactional(readOnly = true)
    public List<String> getBookedSlotsForDate(java.time.LocalDate date) {
        return appointmentRepository.findByAppointmentDate(date)
                .stream()
                .filter(appt -> appt.getStatus() != AppointmentStatus.CANCELLED)
                .map(appt -> appt.getAppointmentTime().toString())
                .collect(Collectors.toList());
    }

    /**
     * Maps an {@link Appointment} entity to its summary DTO.
     *
     * @param a the appointment entity
     * @return the populated {@link AppointmentSummary}
     */
    private AppointmentSummary toDto(Appointment a) {
        DocumentRequest req = a.getDocumentRequest();
        return new AppointmentSummary(
                a.getId(), req.getReferenceCode(), req.getDocumentType(),
                a.getBookedBy().getFirstName() + " " + a.getBookedBy().getLastName(),
                a.getAppointmentDate(), a.getAppointmentTime(),
                a.getPickupWindow(), a.getStatus().name(),
                a.getNote(), a.getCreatedAt());
    }
}
