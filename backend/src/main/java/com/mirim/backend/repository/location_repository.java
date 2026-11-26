package com.mirim.backend.repository;

import com.mirim.backend.DTO.LocationRow_DTO;
import com.mirim.backend.DTO.post_location_DTO;
import com.mirim.backend.Entity.location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// 모든 쿼리는 @Query(nativeQuery)로 직접 작성한다 (save, findById 같은 자동 쿼리는 사용하지 않는다)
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

    // 3-2. 위치 등록
    @Modifying
    @Query(value = """
            INSERT INTO location (location_name, light_location)
            VALUES (:#{#req.locationName()}, :#{#req.lightLocation()})
            """, nativeQuery = true)
    void insert_location(@Param("req") post_location_DTO req);

    // 방금 등록한 위치의 ID (location_name은 UNIQUE)
    @Query(value = "SELECT location_id FROM location WHERE location_name = :name", nativeQuery = true)
    Integer select_location_id(@Param("name") String name);

    // 위치 이름 중복 확인
    @Query(value = "SELECT COUNT(*) FROM location WHERE location_name = :name", nativeQuery = true)
    int count_name(@Param("name") String name);

    // 식물 등록 시 위치가 존재하는지 확인
    @Query(value = "SELECT COUNT(*) FROM location WHERE location_id = :locationId", nativeQuery = true)
    int count_by_id(@Param("locationId") int locationId);
}
