package com.example.PetParadise.service;

import com.example.PetParadise.entity.Appointment;
<<<<<<< HEAD
import com.example.PetParadise.enums.AppointmentType;
import com.example.PetParadise.exception.ConflictException;
import com.example.PetParadise.exception.ResourceNotFoundException;
=======
import com.example.PetParadise.entity.Animal;
import com.example.PetParadise.enums.AnimalStatus;
import com.example.PetParadise.enums.AppointmentType;
import com.example.PetParadise.exception.ConflictException;
import com.example.PetParadise.exception.ResourceNotFoundException;
import com.example.PetParadise.repository.AnimalRepository;
>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)
import com.example.PetParadise.repository.AppointmentRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
<<<<<<< HEAD
import org.springframework.stereotype.Service;
=======
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
<<<<<<< HEAD
=======
    private AnimalRepository animalRepository;

    @Autowired
>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)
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

<<<<<<< HEAD
    public Appointment createAppointment(Appointment appointment) {
=======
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
            if (!appointment.getTimeOfAppointment().isAfter(LocalDateTime.now())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Meet-and-greet bookings must be in the future.");
            }
            int hour = appointment.getTimeOfAppointment().getHour();
            if (hour < 9 || hour > 16) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Meet-and-greet bookings must start between 9:00 and 16:00."
                );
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

>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)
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

<<<<<<< HEAD
=======
        if (newType == AppointmentType.MEET_AND_GREET && appointment.getAnimal() == null) {
            throw new ConflictException("A meet-and-greet appointment must be linked to an animal.");
        }

>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)
        validateNoOverlap(newStart, newType, id);

        appointment.setTimeOfAppointment(newStart);
        appointment.setAppointmentType(newType);
        if (updatedAppointment.getCustomerId() != null) {
            appointment.setCustomerId(updatedAppointment.getCustomerId());
        }

        Appointment saved = appointmentRepository.save(appointment);
        auditLogService.log("UPDATE", "APPOINTMENT", saved.getId());
        return saved;
    }

    private void validateNoOverlap(LocalDateTime proposedStart, AppointmentType type, Long excludeId) {
<<<<<<< HEAD
        int durationMinutes = (type == AppointmentType.GROOMING) ? 90 : 45;
=======
        int durationMinutes = getDurationMinutes(type);
>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)
        LocalDateTime proposedEnd = proposedStart.plusMinutes(durationMinutes);

        List<Appointment> activeAppointments = appointmentRepository.findByDeletedAtIsNull(Pageable.unpaged()).getContent();

        for (Appointment existing : activeAppointments) {
            if (excludeId != null && existing.getId().equals(excludeId)) {
                continue;
            }
<<<<<<< HEAD
            int existingDuration = (existing.getAppointmentType() == AppointmentType.GROOMING) ? 90 : 45;
=======
            int existingDuration = getDurationMinutes(existing.getAppointmentType());
>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)
            LocalDateTime existingStart = existing.getTimeOfAppointment();
            LocalDateTime existingEnd = existingStart.plusMinutes(existingDuration);

            if (proposedStart.isBefore(existingEnd) && proposedEnd.isAfter(existingStart)) {
                throw new ConflictException("Time slot conflicts with an existing appointment!");
            }
        }
    }

<<<<<<< HEAD
=======
    private int getDurationMinutes(AppointmentType type) {
        return switch (type) {
            case GROOMING -> 90;
            case MEET_AND_GREET -> 30;
            case VET -> 45;
        };
    }

>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)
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
