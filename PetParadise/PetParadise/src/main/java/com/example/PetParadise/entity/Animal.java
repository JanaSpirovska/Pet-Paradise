package com.example.PetParadise.entity;

import com.example.PetParadise.enums.AnimalStatus;
import com.example.PetParadise.enums.EnergyLevel;
import com.example.PetParadise.enums.Gender;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Entity
public class Animal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "The animal species must not be blank!")
    private String species;

    @NotBlank(message = "The animal breed must not be blank!")
    private String breed;

    @NotBlank(message = "The animal name must not be blank!")
    private String animalName;

    @NotNull(message = "The age of the animal must not be null!")
    @PositiveOrZero(message = "The age of the animal must not be negative!")
    private int age;

    @NotNull(message = "The animal gender must not be null!")
    @Enumerated(EnumType.STRING)
    private Gender gender = Gender.MALE;

    @NotNull(message = "This pet trait must not be null!")
    private boolean IsGoodWithKids;

    @NotNull(message = "This pet trait must not be null!")
    @Enumerated(EnumType.STRING)
    private EnergyLevel energyLevel = EnergyLevel.MEDIUM;

    @NotNull(message = "This pet trait must not be null!")
    private boolean cuddly;

    @NotNull(message = "This pet trait must not be null!")
    private boolean friendly;

    @NotNull(message = "This pet trait must not be null!")
    private boolean requiresYard;

    @NotNull(message = "The pet's animalStatus cannot be null!")
    @Enumerated(EnumType.STRING)
    private AnimalStatus animalStatus = AnimalStatus.AVAILABLE;

    @JsonIgnore
    @OneToOne(mappedBy = "animal")
        private Adoption adoption;

    public Animal() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public String getAnimalName() {
        return animalName;
    }

    public void setAnimalName(String animalName) {
        this.animalName = animalName;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public boolean isGoodWithKids() {
        return IsGoodWithKids;
    }

    public void setGoodWithKids(boolean goodWithKids) {
        IsGoodWithKids = goodWithKids;
    }

    public EnergyLevel getEnergyLevel() {
        return energyLevel;
    }

    public void setEnergyLevel(EnergyLevel energyLevel) {
        this.energyLevel = energyLevel;
    }

    public boolean isCuddly() {
        return cuddly;
    }

    public void setCuddly(boolean cuddly) {
        this.cuddly = cuddly;
    }

    public boolean isFriendly() {
        return friendly;
    }

    public void setFriendly(boolean friendly) {
        this.friendly = friendly;
    }

    public boolean isRequiresYard() {
        return requiresYard;
    }

    public void setRequiresYard(boolean requiresYard) {
        this.requiresYard = requiresYard;
    }

    public AnimalStatus getStatus() {
        return animalStatus;
    }

    public void setStatus(AnimalStatus animalStatus) {
        this.animalStatus = animalStatus;
    }

    public Adoption getAdoption() {
        return adoption;
    }

    public void setAdoption(Adoption adoption) {
        this.adoption = adoption;
    }
}
