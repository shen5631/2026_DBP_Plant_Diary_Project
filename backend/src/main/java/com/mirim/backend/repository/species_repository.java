package com.mirim.backend.repository;

import com.mirim.backend.DTO.post_species_DTO;
import com.mirim.backend.Entity.species;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface species_repository extends JpaRepository<species,Integer> {
    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO plant_species (plant_name, scientific, water, water_size, sunlight, source)
            VALUES (:#{#req.getPlantName()},:#{#req.getScientific()},:#{#req.getWater()}, :#{#req.getWaterSize()}, :#{#req.getSunlight()}, :#{#req.getSource()})
""",nativeQuery = true)
    void insert_species(@Param("req") species speciesDto);

    @Query(value = "SELECT species_id FROM plant_species WHERE plant_name = :name", nativeQuery = true)
    Integer select_id(@Param("name") String name);
}


