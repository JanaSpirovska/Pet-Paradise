package com.example.PetParadise.service;

import com.example.PetParadise.dto.AdoptionsByBreedDTO;
import com.example.PetParadise.repository.AdoptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    @Autowired
    private AdoptionRepository adoptionRepository;

    public Page<AdoptionsByBreedDTO> getAdoptionsByBreedReport(Pageable pageable) {
        return adoptionRepository.getAdoptionsByBreedReport(pageable);
    }

}
