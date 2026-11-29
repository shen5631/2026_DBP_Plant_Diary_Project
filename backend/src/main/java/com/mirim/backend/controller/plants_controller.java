package com.mirim.backend.controller;

import com.mirim.backend.DTO.PlantDetailResponse_DTO;
import com.mirim.backend.DTO.PlantGrowthResponse_DTO;
import com.mirim.backend.DTO.PlantListResponse_DTO;
import com.mirim.backend.DTO.post_plant_DTO;
import com.mirim.backend.service.plants_service;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/plants")
public class plants_controller {

    private final plants_service plants_service;

    public plants_controller(plants_service plants_service) {
        this.plants_service = plants_service;
    }

    @GetMapping("")
    public List<PlantListResponse_DTO> get_plants(){
        return plants_service.get_plant();
    }

    @GetMapping("/{plantId}")
    public PlantDetailResponse_DTO get_plant_detail(@PathVariable int plantId){
        return plants_service.get_plant_detail(plantId);
    }

    @PostMapping("")
    public ResponseEntity<Map<String,Integer>> post_plants(@RequestBody post_plant_DTO plantDto){
        int plantId = plants_service.post_plant(plantDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("plantId", plantId));
    }

    @DeleteMapping("/{plantId}")
    public ResponseEntity<Void> delete_plants(@PathVariable int plantId){
        plants_service.delete_plant(plantId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{plantId}/growth")
    public PlantGrowthResponse_DTO get_plant_growth(@PathVariable int plantId){
        return plants_service.get_plant_growth(plantId);
    }
}
