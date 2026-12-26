package com.example.PetParadise.service;

import com.example.PetParadise.entity.Adoption;
import com.example.PetParadise.entity.Animal;
import com.example.PetParadise.enums.AdoptionStatus;
import com.example.PetParadise.enums.AnimalStatus;
import com.example.PetParadise.repository.AdoptionRepository;
import com.example.PetParadise.repository.AnimalRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnimalServiceTest {

    @Mock
    private AnimalRepository animalRepository;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private AdoptionRepository adoptionRepository;

    @InjectMocks
    private AnimalService animalService;

    private Animal stored() {
        Animal animal = new Animal();
        when(animalRepository.findById(1L)).thenReturn(Optional.of(animal));
        when(animalRepository.save(animal)).thenReturn(animal);
        return animal;
    }

    @Test
    void adoptingAnAnimalSavesAnAdoptionRecord() {
        Animal animal = stored();
        Animal update = new Animal();
        update.setStatus(AnimalStatus.ADOPTED);

        animalService.updateAnimal(1L, update);

        ArgumentCaptor<Adoption> saved = ArgumentCaptor.forClass(Adoption.class);
        verify(adoptionRepository).save(saved.capture());
        assertSame(animal, saved.getValue().getAnimal());
        assertEquals(AdoptionStatus.ADOPTED, saved.getValue().getAdoptionStatus());
    }

    @Test
    void editingAnAvailableAnimalSavesNoAdoptionRecord() {
        stored();

        animalService.updateAnimal(1L, new Animal());

        verify(adoptionRepository, never()).save(any());
    }
}
