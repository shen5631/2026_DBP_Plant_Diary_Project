package com.mirim.backend.controller;

import com.mirim.backend.DTO.post_species_DTO;
import com.mirim.backend.Entity.species;
import com.mirim.backend.repository.species_repository;
import com.mirim.backend.service.species_service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/species")
public class species_controller {

    private final species_service species_service;

    public species_controller(species_service species_service) {
        this.species_service = species_service;
    }

    //2-3
    @PostMapping("")
    public Map<String,Integer> post_species(@RequestBody post_species_DTO speciesDto){
        int id= species_service.insert_species(speciesDto);
        return Map.of("speciesId",id);
    }
}
