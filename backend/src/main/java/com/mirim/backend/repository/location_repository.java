package com.mirim.backend.repository;

import com.mirim.backend.DTO.LocationRow_DTO;
import com.mirim.backend.Entity.location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;


public interface location_repository extends JpaRepository<location,Integer> {

    // 3-1. 위치 목록 (식물 등록 화면의 장소 선택)
    @Query(value = """
            SELECT location_id    AS locationId,
                   location_name  AS locationName,
                   light_location AS lightLocation
            FROM location
            ORDER BY location_id
            """, nativeQuery = true)
    List<LocationRow_DTO> select_location_list();
}
