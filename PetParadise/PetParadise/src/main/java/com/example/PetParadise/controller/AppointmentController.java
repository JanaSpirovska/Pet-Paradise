package com.example.PetParadise.controller;

import com.example.PetParadise.entity.Appointment;
import com.example.PetParadise.service.AppointmentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @GetMapping("/appointments")
    public ResponseEntity<Page<Appointment>> getAllAppointments(@PageableDefault(size = 20) Pageable pageable) {
        if (pageable.getPageSize() > 100) {
            pageable = Pageable.ofSize(100).withPage(pageable.getPageNumber());
        }
        return ResponseEntity.ok(appointmentService.getAllAppointments(pageable));
    }

    @GetMapping("/my")
    public ResponseEntity<List<Appointment>> getMyAppointments(HttpServletRequest request) {
        Long customerId = (Long) request.getAttribute("customerId");
        return ResponseEntity.ok(appointmentService.getAppointmentsForCustomer(customerId));
    }

    @PostMapping("/appointments")
    public ResponseEntity<Appointment> createAppointment(
            @RequestBody Appointment appointment,
            HttpServletRequest request) {
<<<<<<< HEAD
        if (appointment.getCustomerId() == null) {
            Long customerId = (Long) request.getAttribute("customerId");
            appointment.setCustomerId(customerId);
        }
        return ResponseEntity.ok(appointmentService.createAppointment(appointment));
=======
        Long customerId = (Long) request.getAttribute("customerId");
        String role = (String) request.getAttribute("role");
        return ResponseEntity.ok(appointmentService.createAppointment(appointment, customerId, role));
>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)
    }

    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getAppointmentById(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.getAppointmentById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Appointment> editAppointment(
            @PathVariable Long id,
            @RequestBody Appointment updatedAppointment,
            HttpServletRequest request) {
        Long requesterId = (Long) request.getAttribute("customerId");
        String role = (String) request.getAttribute("role");
        return ResponseEntity.ok(appointmentService.updateAppointment(id, updatedAppointment, requesterId, role));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Appointment> deleteAppointment(@PathVariable Long id) {
        appointmentService.deleteAppointment(id);
        return ResponseEntity.noContent().build();
    }
}
