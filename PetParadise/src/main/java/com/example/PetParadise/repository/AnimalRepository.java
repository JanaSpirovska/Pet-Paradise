package com.example.PetParadise.repository;

import com.example.PetParadise.entity.Animal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnimalRepository extends JpaRepository<Animal, Long> {

    static List<Animal> findByStatus(String available) {
        return AnimalRepository.findByStatus("AVAILABLE");
    }
}
