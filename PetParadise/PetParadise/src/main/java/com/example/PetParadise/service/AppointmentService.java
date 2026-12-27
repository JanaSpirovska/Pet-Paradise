package com.example.PetParadise.service;

import com.example.PetParadise.entity.Appointment;
import com.example.PetParadise.entity.Animal;
import com.example.PetParadise.enums.AnimalStatus;
import com.example.PetParadise.enums.AppointmentType;
import com.example.PetParadise.exception.ConflictException;
import com.example.PetParadise.exception.ResourceNotFoundException;
import com.example.PetParadise.repository.AnimalRepository;
import com.example.PetParadise.repository.AppointmentRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class AppointmentService {

    private static final LocalTime OPENING_TIME = LocalTime.of(9, 0);
    private static final LocalTime CLOSING_TIME = LocalTime.of(17, 0);

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private AnimalRepository animalRepository;

    @Autowired
    private AuditLogService auditLogService;

    public Page<Appointment> getAllAppointments(Pageable pageable) {
        return appointmentRepository.findByDeletedAtIsNull(pageable);
    }

    public List<Appointment> getAppointmentsForCustomer(Long customerId) {
        return appointmentRepository.findByCustomer_IdAndDeletedAtIsNull(customerId);
    }

    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found!"));
    }

    public Appointment createAppointment(Appointment appointment, Long requesterId, String role) {
        if (appointment.getTimeOfAppointment() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Appointment time is required.");
        }
        if (appointment.getAppointmentType() == AppointmentType.MEET_AND_GREET) {
            if (!"ADOPTER".equals(role)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Meet-and-greet bookings are for adopters.");
            }
            if (appointment.getAnimalId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An animal is required for a meet-and-greet.");
            }
            Animal animal = animalRepository.findById(appointment.getAnimalId())
                    .orElseThrow(() -> new ResourceNotFoundException("Animal not found!"));
            if (animal.getStatus() != AnimalStatus.AVAILABLE) {
                throw new ConflictException("Only available animals can be booked for a meet-and-greet.");
            }
            appointment.setAnimal(animal);
            appointment.setCustomerId(requesterId);
        } else if (!"STAFF".equals(role) || appointment.getCustomerId() == null) {
            appointment.setCustomerId(requesterId);
        }

        validateBookableTime(appointment.getTimeOfAppointment(), appointment.getAppointmentType());
        validateNoOverlap(appointment.getTimeOfAppointment(), appointment.getAppointmentType(), null);
        Appointment saved = appointmentRepository.save(appointment);
        auditLogService.log("CREATE", "APPOINTMENT", saved.getId());
        return saved;
    }

    public Appointment updateAppointment(Long id, Appointment updatedAppointment, Long requesterId, String role) {
        Appointment appointment = getAppointmentById(id);

        if (appointment.getDeletedAt() != null) {
            throw new ConflictException("Cannot edit a deleted appointment!");
        }

        if (!"STAFF".equals(role) && (appointment.getCustomerId() == null || !appointment.getCustomerId().equals(requesterId))) {
            throw new ConflictException("You can only reschedule your own appointments!");
        }

        LocalDateTime newStart = updatedAppointment.getTimeOfAppointment() != null
                ? updatedAppointment.getTimeOfAppointment()
                : appointment.getTimeOfAppointment();
        AppointmentType newType = updatedAppointment.getAppointmentType() != null
                ? updatedAppointment.getAppointmentType()
                : appointment.getAppointmentType();

        if (newType == AppointmentType.MEET_AND_GREET && appointment.getAnimal() == null) {
            throw new ConflictException("A meet-and-greet appointment must be linked to an animal.");
        }

        // An appointment that keeps its time and type can still be edited after it has started
        if (!newStart.equals(appointment.getTimeOfAppointment()) || newType != appointment.getAppointmentType()) {
            validateBookableTime(newStart, newType);
        }
        validateNoOverlap(newStart, newType, id);

        appointment.setTimeOfAppointment(newStart);
        appointment.setAppointmentType(newType);
        if ("STAFF".equals(role) && updatedAppointment.getCustomerId() != null) {
            appointment.setCustomerId(updatedAppointment.getCustomerId());
        }

        Appointment saved = appointmentRepository.save(appointment);
        auditLogService.log("UPDATE", "APPOINTMENT", saved.getId());
        return saved;
    }

    private void validateBookableTime(LocalDateTime start, AppointmentType type) {
        if (!start.isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Appointments must be in the future.");
        }
        LocalDate day = start.toLocalDate();
        LocalDateTime end = start.plusMinutes(getDurationMinutes(type));
        if (start.isBefore(day.atTime(OPENING_TIME)) || end.isAfter(day.atTime(CLOSING_TIME))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Appointments must fit between 9:00 and 17:00.");
        }
    }

    private void validateNoOverlap(LocalDateTime proposedStart, AppointmentType type, Long excludeId) {
        int durationMinutes = getDurationMinutes(type);
        LocalDateTime proposedEnd = proposedStart.plusMinutes(durationMinutes);

        List<Appointment> activeAppointments = appointmentRepository.findByDeletedAtIsNull(Pageable.unpaged()).getContent();

        for (Appointment existing : activeAppointments) {
            if (excludeId != null && existing.getId().equals(excludeId)) {
                continue;
            }
            int existingDuration = getDurationMinutes(existing.getAppointmentType());
            LocalDateTime existingStart = existing.getTimeOfAppointment();
            LocalDateTime existingEnd = existingStart.plusMinutes(existingDuration);

            if (proposedStart.isBefore(existingEnd) && proposedEnd.isAfter(existingStart)) {
                throw new ConflictException("Time slot conflicts with an existing appointment!");
            }
        }
    }

    private int getDurationMinutes(AppointmentType type) {
        return switch (type) {
            case GROOMING -> 90;
            case MEET_AND_GREET -> 30;
            case VET -> 45;
        };
    }

    @Transactional
    public void deleteAppointment(Long id) {
        Appointment appointment = getAppointmentById(id);
        if (appointment.getDeletedAt() != null) {
            throw new ConflictException("Cannot delete a deleted appointment!");
        }
        appointment.setDeletedAt(LocalDateTime.now());
        appointmentRepository.save(appointment);
        auditLogService.log("DELETE", "APPOINTMENT", appointment.getId());
    }
}
