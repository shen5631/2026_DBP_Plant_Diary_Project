package com.mirim.backend.service;

import com.mirim.backend.DTO.LocationResponse_DTO;
import com.mirim.backend.repository.location_repository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class location_service {

    private final location_repository location_repository;

    public location_service(location_repository location_repository) {
        this.location_repository = location_repository;
    }

    public List<LocationResponse_DTO> get_location_list(){
        return location_repository.select_location_list().stream()
                .map(r -> new LocationResponse_DTO(r.getLocationId(), r.getLocationName(), r.getLightLocation()))
                .toList();
    }
}
