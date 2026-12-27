package com.example.PetParadise.service;

import com.example.PetParadise.entity.Adoption;
import com.example.PetParadise.enums.AdoptionStatus;
import com.example.PetParadise.repository.AdoptionRepository;
import java.time.LocalDateTime;
import com.example.PetParadise.entity.Animal;
import com.example.PetParadise.enums.AnimalStatus;
import com.example.PetParadise.exception.ConflictException;
import com.example.PetParadise.exception.ResourceNotFoundException;
import com.example.PetParadise.repository.AnimalRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AnimalService {

    @Autowired
    private AnimalRepository animalRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private AdoptionRepository adoptionRepository;

    public Page<Animal> getAllAnimals(Pageable pageable) {
        return animalRepository.findAll(pageable);
    }

    public Animal getAnimalById(Long id) {
        return animalRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Animal not found!"));
    }

    public Animal createAnimal(Animal animal) {
        Animal saved = animalRepository.save(animal);

        auditLogService.log(
                "CREATE",
                "ANIMAL",
                saved.getId()
        );

        return saved;
    }

    @Transactional
    public Animal updateAnimal(Long id, Animal updatedAnimal) {

        Animal animal = animalRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Animal not found!"));

        if (animal.getStatus() != AnimalStatus.AVAILABLE) {
            throw new ConflictException("Cannot edit the animal information as the animal has already been adopted");
        }

        boolean hasAdoptionRecord = animal.getAdoption() != null;

        if (updatedAnimal.getAge() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The age of the animal must not be negative!");
        }

        animal.setAnimalName(updatedAnimal.getAnimalName());
        animal.setAge(updatedAnimal.getAge());
        animal.setGender(updatedAnimal.getGender());
        animal.setBreed(updatedAnimal.getBreed());
        animal.setSpecies(updatedAnimal.getSpecies());
        animal.setAdoption(updatedAnimal.getAdoption());
        animal.setCuddly(updatedAnimal.isCuddly());
        animal.setEnergyLevel(updatedAnimal.getEnergyLevel());
        animal.setFriendly(updatedAnimal.isFriendly());
        animal.setGoodWithKids(updatedAnimal.isGoodWithKids());
        animal.setRequiresYard(updatedAnimal.isRequiresYard());

        if (updatedAnimal.getStatus() != null) {
            animal.setStatus(updatedAnimal.getStatus());
        }


        Animal saved = animalRepository.save(animal);

        // The adoptions-by-breed report counts these records
        if (saved.getStatus() == AnimalStatus.ADOPTED && !hasAdoptionRecord) {
            recordAdoption(saved);
        }

    auditLogService.log(
            "UPDATE",
            "ANIMAL",
            saved.getId()
    );

        return saved;
    }

    private void recordAdoption(Animal animal) {
        Adoption adoption = new Adoption();
        adoption.setAnimal(animal);
        adoption.setAdoptionDate(LocalDateTime.now());
        adoption.setAdoptionStatus(AdoptionStatus.ADOPTED);
        adoptionRepository.save(adoption);
    }

    /** The only change an adopter may make to an animal. */
    @Transactional
    public Animal markAsAdopted(Long id) {
        Animal animal = animalRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Animal not found!"));

        if (animal.getStatus() != AnimalStatus.AVAILABLE) {
            throw new ConflictException("This animal is no longer available for adoption");
        }

        boolean hasAdoptionRecord = animal.getAdoption() != null;
        animal.setStatus(AnimalStatus.ADOPTED);
        Animal saved = animalRepository.save(animal);

        if (!hasAdoptionRecord) {
            recordAdoption(saved);
        }

        auditLogService.log("UPDATE", "ANIMAL", saved.getId());

        return saved;
    }

@Transactional
public void deleteAnimal(Long id) {

        Animal animal = animalRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Animal not found!"));

        if (animal.getStatus() == AnimalStatus.ADOPTED) {
            throw new ConflictException("Cannot delete an adopted animal");
        }

        animal.setStatus(AnimalStatus.DELETED);
        animalRepository.save(animal);

        auditLogService.log(
                "DELETE",
                "ANIMAL",
                animal.getId()
        );
    }
}