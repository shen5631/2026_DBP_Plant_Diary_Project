package com.mirim.backend.repository;

import com.mirim.backend.Entity.location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface location_repository extends JpaRepository<location,Integer> {


    @Query(value = "SELECT COUNT(*) FROM location WHERE location_id = :locationId", nativeQuery = true)
    int count_by_id(@Param("locationId") int locationId);
}
