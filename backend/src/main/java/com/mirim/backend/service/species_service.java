package com.mirim.backend.service;

import com.mirim.backend.DTO.post_species_DTO;
import com.mirim.backend.Entity.species;
import com.mirim.backend.repository.species_repository;
import org.springframework.stereotype.Service;

@Service
public class species_service {

    private final species_repository species_repository;

    public species_service(species_repository species_repository) {
        this.species_repository = species_repository;
    }

    public int insert_species(post_species_DTO speciesDto){
        species species = new species();

        species.setPlantName(speciesDto.plantName());
        species.setScientific(speciesDto.scientific());
        species.setWater(speciesDto.water());
        species.setWaterSize(speciesDto.waterSize());
        species.setSunlight(speciesDto.sunlight());
        species.setSource(speciesDto.source());
        species_repository.insert_species(species);

        return species_repository.select_id(speciesDto.plantName());
    }
}
