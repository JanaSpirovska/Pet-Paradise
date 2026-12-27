package com.example.PetParadise.controller;

import com.example.PetParadise.enums.AnimalStatus;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.example.PetParadise.entity.Animal;
import com.example.PetParadise.service.AnimalService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/animals")
public class AnimalController {

    @Autowired
    private AnimalService animalService;

    @GetMapping("/animals")
    public ResponseEntity<Page<Animal>> getAllAnimals(@PageableDefault(size = 20) Pageable pageable) {

        if (pageable.getPageSize() > 100) {
            pageable = Pageable.ofSize(100).withPage(pageable.getPageNumber());
        }
        return ResponseEntity.ok(animalService.getAllAnimals(pageable));
    }

    @PostMapping("/animals")
    public ResponseEntity<Animal> createAnimal(@Valid @RequestBody Animal animal) {
        return ResponseEntity.ok(animalService.createAnimal(animal));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Animal> getAnimalById(@PathVariable Long id) {
        return  ResponseEntity.ok(animalService.getAnimalById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Animal> updateAnimal(@PathVariable Long id, @RequestBody Animal updatedAnimal,
                                               HttpServletRequest request) {

        if ("STAFF".equals(request.getAttribute("role"))) {
            return ResponseEntity.ok(animalService.updateAnimal(id, updatedAnimal));
        }

        // Adopters may adopt, but not edit the animal's details
        if (updatedAnimal.getStatus() != AnimalStatus.ADOPTED) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Staff role required");
        }

        return ResponseEntity.ok(animalService.markAsAdopted(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnimal(@PathVariable Long id) {

        animalService.deleteAnimal(id);

        return ResponseEntity.noContent().build();
    }
}
