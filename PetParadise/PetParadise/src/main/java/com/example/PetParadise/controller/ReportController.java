package com.example.PetParadise.controller;

import com.example.PetParadise.dto.AdoptionsByBreedDTO;
import com.example.PetParadise.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/report")
public class ReportController {
    @Autowired
    private ReportService reportService;

    @GetMapping("/adoptions-by-breed")
    public ResponseEntity<Page<AdoptionsByBreedDTO>> getAdoptionsByBreedReport(
            @PageableDefault(size = 20) Pageable pageable) {

        if (pageable.getPageSize() > 100) {
            pageable = PageRequest.of(pageable.getPageNumber(), 100, pageable.getSort());
        }

        return ResponseEntity.ok(reportService.getAdoptionsByBreedReport(pageable));
    }
}
