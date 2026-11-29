package com.mirim.backend.controller;

import com.mirim.backend.DTO.AiLogResponse_DTO;
import com.mirim.backend.DTO.post_ai_DTO;
import com.mirim.backend.service.ai_service;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/plants/{plantId}/ai-diagnosis")
public class ai_controller {

    private final ai_service ai_service;

    public ai_controller(ai_service ai_service) {
        this.ai_service = ai_service;
    }

    @PostMapping("")
    public ResponseEntity<AiLogResponse_DTO> post_ai_diagnosis(@PathVariable int plantId,
                                                               @RequestBody post_ai_DTO req){
        return ResponseEntity.status(HttpStatus.CREATED).body(ai_service.post_ai_diagnosis(plantId, req));
    }

    @GetMapping("")
    public List<AiLogResponse_DTO> get_ai_diagnosis(@PathVariable int plantId){
        return ai_service.get_ai_log_list(plantId);
    }
}
