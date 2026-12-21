package com.example.PetParadise.repository;

import com.example.PetParadise.entity.AnimalHealthRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnimalHealthRecordRepository extends JpaRepository<AnimalHealthRecord, Long> {
    List<AnimalHealthRecord> findByAnimal_IdOrderByRecordDateDesc(Long animalId);
}
