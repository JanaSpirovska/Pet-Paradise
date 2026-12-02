package com.example.PetParadise.service;

import com.example.PetParadise.entity.Appointment;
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

    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Appointment not found!"));
    }

    public Appointment createAppointment(Appointment appointment) {
        Appointment saved = appointmentRepository.save(appointment);

        auditLogService.log(
                "CREATE",
                "APPOINTMENT",
                saved.getId()
        );

        return saved;
    }

    public Appointment updateAppointment(Long id, Appointment updatedAppointment) {

        Appointment appointment = appointmentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Appointment not found!"));

        if (appointment.getDeletedAt() != null) {
            throw new ConflictException("Cannot edit a deleted appointment!");
        }

        appointment.setCustomer(updatedAppointment.getCustomer());
        appointment.setAppointmentType(updatedAppointment.getAppointmentType());
        appointment.setCustomerId(updatedAppointment.getCustomerId());

        Appointment saved = appointmentRepository.save(appointment);

        auditLogService.log(
                "UPDATE",
                "APPOINTMENT",
                saved.getId()
        );

        return saved;
    }

    @Transactional
    public void deleteAppointment(Long id) {

        Appointment appointment = appointmentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Appointment not found!"));

        if (appointment.getDeletedAt() != null) {
            throw new ConflictException("Cannot delete a deleted appointment!");
        }

        appointment.setDeletedAt(LocalDateTime.now());
        appointmentRepository.save(appointment);

        auditLogService.log(
                "DELETE",
                "APPOINTMENT",
                appointment.getId()
        );
    }

    public List<Appointment> getAppointmentsForCustomer(Long customerId) {

    }
}
