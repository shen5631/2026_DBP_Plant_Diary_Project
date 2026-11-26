package com.mirim.backend.controller;

import com.mirim.backend.DTO.WaterPostResponse_DTO;
import com.mirim.backend.DTO.WaterResponse_DTO;
import com.mirim.backend.DTO.post_water_DTO;
import com.mirim.backend.service.water_service;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/plants/{plantId}/waters")
public class water_controller {

    private final water_service water_service;

    public water_controller(water_service water_service) {
        this.water_service = water_service;
    }

    // 4-1. 물주기 기록
    @PostMapping("")
    public ResponseEntity<WaterPostResponse_DTO> post_water(@PathVariable int plantId,
                                                            @RequestBody post_water_DTO req){
        return ResponseEntity.status(HttpStatus.CREATED).body(water_service.post_water(plantId, req));
    }

    // 4-2. 물주기 이력 (최신순, ?limit=3 처럼 개수를 줄일 수 있다)
    @GetMapping("")
    public List<WaterResponse_DTO> get_waters(@PathVariable int plantId,
                                              @RequestParam(required = false) Integer limit){
        return water_service.get_water_list(plantId, limit);
    }
}
