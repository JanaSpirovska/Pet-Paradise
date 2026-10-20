package com.example.PetParadise.dto;


public class AdoptionsByBreedDTO {

    private String breed;
    private Long count;

    public AdoptionsByBreedDTO(String breed, Long count) {
        this.breed = breed;
        this.count = count;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}
