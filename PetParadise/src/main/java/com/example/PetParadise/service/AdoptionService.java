package com.example.PetParadise.service;

import com.example.PetParadise.entity.Animal;
import com.example.PetParadise.entity.Customer;
import com.example.PetParadise.enums.ActivityLevel;
import com.example.PetParadise.enums.AnimalStatus;
import com.example.PetParadise.enums.EnergyLevel;
import com.example.PetParadise.repository.AnimalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdoptionService {

    @Autowired
    private AnimalRepository animalRepository;

    public List<Animal> findMatchesForCustomer(Customer profile) {
        List<Animal> availablePets = animalRepository.findByAnimalStatus(AnimalStatus.AVAILABLE);

        return availablePets.stream()
                .filter(animal -> profile.getPreferredSpecies() == null
                        || animal.getSpecies().equalsIgnoreCase(profile.getPreferredSpecies().name()))
                .filter(animal -> !animal.isRequiresYard() || profile.doTheyHaveAYard())
                .filter(animal -> !profile.doTheyHaveKids() || animal.isGoodWithKids())
                .filter(animal -> matchLifestyle(animal.getEnergyLevel(), profile.getActivityLevel()))
                .collect(Collectors.toList());
    }

    private boolean matchLifestyle(EnergyLevel energy, ActivityLevel lifestyle) {
        if (energy == null || lifestyle == null) return true;
        if (energy == EnergyLevel.HIGH && lifestyle != ActivityLevel.HIGH) return false;
        if (energy == EnergyLevel.LOW && lifestyle != ActivityLevel.LOW) return false;
        return true;
    }
}


