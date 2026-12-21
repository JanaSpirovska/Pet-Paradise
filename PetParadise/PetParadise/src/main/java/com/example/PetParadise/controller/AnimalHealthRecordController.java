package com.example.PetParadise.controller;

import com.example.PetParadise.dto.AnimalHealthRecordRequest;
import com.example.PetParadise.entity.AnimalHealthRecord;
import com.example.PetParadise.service.AnimalHealthRecordService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/animals/{animalId}/health-records")
public class AnimalHealthRecordController {
    @Autowired
    private AnimalHealthRecordService healthRecordService;

    @GetMapping
    public ResponseEntity<List<AnimalHealthRecord>> getRecords(@PathVariable Long animalId) {
        return ResponseEntity.ok(healthRecordService.getRecords(animalId));
    }

    @PostMapping
    public ResponseEntity<AnimalHealthRecord> createRecord(
            @PathVariable Long animalId,
            @Valid @RequestBody AnimalHealthRecordRequest request,
            HttpServletRequest httpRequest) {
        if (!"STAFF".equals(httpRequest.getAttribute("role"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(healthRecordService.createRecord(animalId, request));
    }
}
