package com.example.PetParadise.repository;

import com.example.PetParadise.dto.AdoptionsByBreedDTO;
import com.example.PetParadise.entity.Adoption;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdoptionRepository extends JpaRepository<Adoption,Long> {
    @Query("SELECT new com.example.PetParadise.dto.AdoptionsByBreedDTO(a.breed, COUNT(ad)) " +
            "FROM Adoption ad JOIN ad.animal a GROUP BY a.breed")
    Page<AdoptionsByBreedDTO> getAdoptionsByBreedReport(Pageable pageable);



}
