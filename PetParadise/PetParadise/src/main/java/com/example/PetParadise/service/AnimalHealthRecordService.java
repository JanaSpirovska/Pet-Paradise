package com.example.PetParadise.service;

import com.example.PetParadise.dto.AnimalHealthRecordRequest;
import com.example.PetParadise.entity.Animal;
import com.example.PetParadise.entity.AnimalHealthRecord;
import com.example.PetParadise.enums.AnimalStatus;
import com.example.PetParadise.exception.ConflictException;
import com.example.PetParadise.exception.ResourceNotFoundException;
import com.example.PetParadise.repository.AnimalHealthRecordRepository;
import com.example.PetParadise.repository.AnimalRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AnimalHealthRecordService {
    @Autowired
    private AnimalHealthRecordRepository healthRecordRepository;

    @Autowired
    private AnimalRepository animalRepository;

    @Autowired
    private AuditLogService auditLogService;

    public List<AnimalHealthRecord> getRecords(Long animalId) {
        if (!animalRepository.existsById(animalId)) {
            throw new ResourceNotFoundException("Animal not found!");
        }
        return healthRecordRepository.findByAnimal_IdOrderByRecordDateDesc(animalId);
    }

    @Transactional
    public AnimalHealthRecord createRecord(Long animalId, AnimalHealthRecordRequest request) {
        Animal animal = animalRepository.findById(animalId)
                .orElseThrow(() -> new ResourceNotFoundException("Animal not found!"));
        if (animal.getStatus() == AnimalStatus.DELETED) {
            throw new ConflictException("Cannot add a health record to a deleted animal.");
        }
        if (request.nextDueDate() != null && request.nextDueDate().isBefore(request.recordDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "The next due date cannot be before the record date."
            );
        }

        AnimalHealthRecord record = new AnimalHealthRecord();
        record.setAnimal(animal);
        record.setRecordType(request.recordType());
        record.setRecordDate(request.recordDate());
        record.setDescription(request.description().trim());
        record.setNextDueDate(request.nextDueDate());

        AnimalHealthRecord saved = healthRecordRepository.save(record);
        auditLogService.log("CREATE", "ANIMAL_HEALTH_RECORD", saved.getId());
        return saved;
    }
}
