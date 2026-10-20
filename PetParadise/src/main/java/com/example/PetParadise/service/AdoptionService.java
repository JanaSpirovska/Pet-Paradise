package com.example.PetParadise.service;

import com.example.PetParadise.entity.Adoption;
import com.example.PetParadise.entity.Animal;
import com.example.PetParadise.entity.Customer;
import com.example.PetParadise.repository.AdoptionRepository;
import com.example.PetParadise.repository.AnimalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdoptionService {

    @Autowired
    private AnimalRepository animalRepository;

    public List<Animal> findMatchesForCustomer(Customer profile) {
        // Fetch only available pets from the database
        List<Animal> availablePets = AnimalRepository.findByStatus("AVAILABLE");

        return availablePets.stream()
                .filter(animal -> animal.getSpecies().equalsIgnoreCase(String.valueOf(profile.getPreferredSpecies())))
                .filter(animal -> !animal.isRequiresYard() || profile.doTheyHaveAYard())
                .filter(animal -> !animal.isGoodWithKids() || profile.doTheyHaveKids())
                .filter(animal -> matchLifestyle(String.valueOf(animal.getEnergyLevel()), String.valueOf(profile.getActivityLevel())))
                .collect(Collectors.toList());
    }

    private boolean matchLifestyle(String energy, String lifestyle) {
        if ("HIGH".equals(energy) && !"ACTIVE".equals(lifestyle)) return false;
        if ("LOW".equals(energy) && !"CALM".equals(lifestyle)) return false;
        return true;
    }
}

