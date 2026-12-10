package com.example.PetParadise.controller;

import com.example.PetParadise.entity.Animal;
import com.example.PetParadise.entity.Customer;
import com.example.PetParadise.service.AdoptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/adoptions")
public class AdoptionController {

    @Autowired
    private AdoptionService matchingService;

    @PostMapping("/matches")
    @Operation(
            summary = "Find compatible pets",
            description = "Passes a customer preference profile and returns a list of matching pets"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved matches"),
            @ApiResponse(responseCode = "400", description = "Invalid customer profile data supplied")
    })
    public ResponseEntity<List<Animal>> getMatches(
            @RequestBody @Schema(description = "The customer's housing and lifestyle profile")
            Customer profile
    ) {
                List<Animal> matches = matchingService.findMatchesForCustomer(profile);
                return ResponseEntity.ok(matches);
    }



}
