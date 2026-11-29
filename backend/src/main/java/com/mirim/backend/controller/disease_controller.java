package com.mirim.backend.controller;

import com.mirim.backend.DTO.DiseaseClearResponse_DTO;
import com.mirim.backend.DTO.DiseaseLogResponse_DTO;
import com.mirim.backend.DTO.DiseaseResponse_DTO;
import com.mirim.backend.DTO.patch_clear_DTO;
import com.mirim.backend.DTO.post_disease_log_DTO;
import com.mirim.backend.service.disease_service;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class disease_controller {

    private final disease_service disease_service;

    public disease_controller(disease_service disease_service) {
        this.disease_service = disease_service;
    }

    @GetMapping("/diseases")
    public List<DiseaseResponse_DTO> get_diseases(){
        return disease_service.get_disease_list();
    }

    @PostMapping("/plants/{plantId}/diseases")
    public ResponseEntity<Map<String,Integer>> post_disease_log(@PathVariable int plantId,
                                                                @RequestBody post_disease_log_DTO req){
        int id = disease_service.post_disease_log(plantId, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("diseaseLogId", id));
    }

    @GetMapping("/plants/{plantId}/diseases")
    public List<DiseaseLogResponse_DTO> get_disease_logs(@PathVariable int plantId){
        return disease_service.get_disease_log_list(plantId);
    }

    @PatchMapping("/disease-logs/{diseaseLogId}/clear")
    public DiseaseClearResponse_DTO patch_clear(@PathVariable int diseaseLogId,
                                                @RequestBody patch_clear_DTO req){
        return disease_service.clear_disease(diseaseLogId, req);
    }
}
