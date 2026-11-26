package com.mirim.backend.controller;

import com.mirim.backend.DTO.SpeciesAiResponse_DTO;
import com.mirim.backend.DTO.SpeciesResponse_DTO;
import com.mirim.backend.DTO.ai_lookup_DTO;
import com.mirim.backend.DTO.post_species_DTO;
import com.mirim.backend.service.species_service;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/species")
public class species_controller {

    private final species_service species_service;

    public species_controller(species_service species_service) {
        this.species_service = species_service;
    }

    // 2-1. 식물 종 검색 (keyword가 없으면 전체 목록)
    @GetMapping("")
    public List<SpeciesResponse_DTO> get_species(@RequestParam(required = false) String keyword){
        return species_service.get_species(keyword);
    }

    // 2-2. AI 식물 정보 조회 (저장 안 함)
    @PostMapping("/ai-lookup")
    public SpeciesAiResponse_DTO post_ai_lookup(@RequestBody ai_lookup_DTO req){
        return species_service.lookup_ai(req);
    }

    // 2-3. 식물 종 저장
    @PostMapping("")
    public ResponseEntity<Map<String,Integer>> post_species(@RequestBody post_species_DTO speciesDto){
        int id = species_service.insert_species(speciesDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("speciesId", id));
    }
}
