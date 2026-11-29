package com.mirim.backend.controller;

import com.mirim.backend.DTO.LocationResponse_DTO;
import com.mirim.backend.service.location_service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
public class location_controller {

    private final location_service location_service;

    public location_controller(location_service location_service) {
        this.location_service = location_service;
    }

    // 3-1. 위치 목록 (위치는 DB에 미리 넣어 둔 기본 장소만 사용한다)
    @GetMapping("")
    public List<LocationResponse_DTO> get_locations(){
        return location_service.get_location_list();
    }
}
