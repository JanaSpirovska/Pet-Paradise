package com.example.PetParadise.service;

import com.example.PetParadise.entity.Appointment;
import com.example.PetParadise.enums.AppointmentType;
import com.example.PetParadise.exception.ConflictException;
import com.example.PetParadise.exception.ResourceNotFoundException;
import com.example.PetParadise.repository.AppointmentRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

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

    public Appointment createAppointment(Appointment appointment) {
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
        int durationMinutes = (type == AppointmentType.GROOMING) ? 90 : 45;
        LocalDateTime proposedEnd = proposedStart.plusMinutes(durationMinutes);

        List<Appointment> activeAppointments = appointmentRepository.findByDeletedAtIsNull(Pageable.unpaged()).getContent();

        for (Appointment existing : activeAppointments) {
            if (excludeId != null && existing.getId().equals(excludeId)) {
                continue;
            }
            int existingDuration = (existing.getAppointmentType() == AppointmentType.GROOMING) ? 90 : 45;
            LocalDateTime existingStart = existing.getTimeOfAppointment();
            LocalDateTime existingEnd = existingStart.plusMinutes(existingDuration);

            if (proposedStart.isBefore(existingEnd) && proposedEnd.isAfter(existingStart)) {
                throw new ConflictException("Time slot conflicts with an existing appointment!");
            }
        }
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
