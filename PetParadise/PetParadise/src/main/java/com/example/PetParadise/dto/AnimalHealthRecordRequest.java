package com.example.PetParadise.dto;

import com.example.PetParadise.enums.HealthRecordType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AnimalHealthRecordRequest(
        @NotNull HealthRecordType recordType,
        @NotNull @PastOrPresent LocalDate recordDate,
        @NotBlank @Size(max = 2000) String description,
        LocalDate nextDueDate
) {
}
