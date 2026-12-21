package com.example.PetParadise.entity;

import com.example.PetParadise.enums.AppointmentType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
public class Appointment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "The time of the appointment must not be null!")
    private LocalDateTime timeOfAppointment;

    @NotNull(message = "The appointment type must not be null!")
    @Enumerated(EnumType.STRING)
    private AppointmentType appointmentType = AppointmentType.VET;

    @ManyToOne
    @JoinColumn(name = "customerId")
    private Customer customer;

<<<<<<< HEAD
=======
    @ManyToOne
    @JoinColumn(name = "animal_id")
    private Animal animal;

>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)
    private LocalDateTime deletedAt;

    public Appointment() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getTimeOfAppointment() {
        return timeOfAppointment;
    }

    public void setTimeOfAppointment(LocalDateTime timeOfAppointment) {
        this.timeOfAppointment = timeOfAppointment;
    }

    public AppointmentType getAppointmentType() {
        return appointmentType;
    }

    public void setAppointmentType(AppointmentType appointmentType) {
        this.appointmentType = appointmentType;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public Long getCustomerId() {
        return this.customer != null ? this.customer.getId() : null;
    }

    public void setCustomerId(Long customerId) {
        if (customerId == null) {
            this.customer = null;
        } else {
            if (this.customer == null) {
                this.customer = new Customer();
            }
            this.customer.setId(customerId);
        }
    }
<<<<<<< HEAD
=======

    public Animal getAnimal() {
        return animal;
    }

    public void setAnimal(Animal animal) {
        this.animal = animal;
    }

    public Long getAnimalId() {
        return animal != null ? animal.getId() : null;
    }

    public void setAnimalId(Long animalId) {
        if (animalId == null) {
            this.animal = null;
        } else {
            this.animal = new Animal();
            this.animal.setId(animalId);
        }
    }
>>>>>>> f2a993b (Added health report feature as well as new species and meet and greet bookings)
}
