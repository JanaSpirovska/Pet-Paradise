package com.example.PetParadise.entity;

import com.example.PetParadise.enums.ActivityLevel;
import com.example.PetParadise.enums.PreferredSpecies;
import com.example.PetParadise.enums.Role;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

@Entity
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "The customer name must not be blank!")
    private String name;

    @NotBlank(message = "The customer email must not be blank!")
    @Email(message = "Please enter a valid email address for the customer!")
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role = Role.ADOPTER;

    @NotNull(message = "This customer information must not be null!")
    private boolean hasYard;

    @NotNull(message = "This customer information must not be null!")
    @Enumerated(EnumType.STRING)
    private ActivityLevel activityLevel = ActivityLevel.MEDIUM;

    @NotNull(message = "This customer information must not be null!")
    private boolean hasKids;

    @NotNull(message = "This customer information cannot be null!")
    @Enumerated(EnumType.STRING)
    private PreferredSpecies preferredSpecies;

    private LocalDateTime deletedAt;

    @JsonIgnore
    @OneToMany(mappedBy = "customer")
    private List<Appointment> appointments;

    @JsonIgnore
    @OneToMany(mappedBy = "customer")
    private List<Order> orders;

    public Customer() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean doTheyHaveAYard() {
        return hasYard;
    }

    public void setHasYard(boolean hasYard) {
        this.hasYard = hasYard;
    }

    public ActivityLevel getActivityLevel() {
        return activityLevel;
    }

    public void setActivityLevel(ActivityLevel activityLevel) {
        this.activityLevel = activityLevel;
    }

    public boolean doTheyHaveKids() {
        return hasKids;
    }

    public void setHasKids(boolean hasKids) {
        this.hasKids = hasKids;
    }

    public PreferredSpecies getPreferredSpecies() {
        return preferredSpecies;
    }

    public void setPreferredSpecies(PreferredSpecies preferredSpecies) {
        this.preferredSpecies = preferredSpecies;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    public void setAppointments(List<Appointment> appointments) {
        this.appointments = appointments;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }
}
