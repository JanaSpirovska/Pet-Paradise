package com.example.PetParadise.repository;

import com.example.PetParadise.entity.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    Page<Appointment> findByDeletedAtIsNull(Pageable pageable);
    List<Appointment> findByCustomer_IdAndDeletedAtIsNull(Long customerId);
}
