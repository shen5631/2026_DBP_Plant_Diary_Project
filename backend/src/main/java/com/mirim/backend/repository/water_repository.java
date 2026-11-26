package com.mirim.backend.repository;

import com.mirim.backend.DTO.WaterInfoRow_DTO;
import com.mirim.backend.DTO.WaterRow_DTO;
import com.mirim.backend.DTO.post_water_DTO;
import com.mirim.backend.Entity.water;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// 모든 쿼리는 @Query(nativeQuery)로 직접 작성한다 (save, findById 같은 자동 쿼리는 사용하지 않는다)
public interface water_repository extends JpaRepository<water,Integer> {

    // 식물 + 종 정보 (식물 존재 확인, 시작일, 종의 물 주기·물 양)
    @Query(value = """
            SELECT p.plant_id AS plantId,
                   DATE_FORMAT(p.start_date, '%Y-%m-%d') AS startDate,
                   s.water      AS water,
                   s.water_size AS waterSize
            FROM my_plant p
            JOIN plant_species s ON s.species_id = p.species_id
            WHERE p.plant_id = :plantId
            """, nativeQuery = true)
    Optional<WaterInfoRow_DTO> select_water_info(@Param("plantId") int plantId);

    // 기록하려는 날짜 이전(같은 날 포함)에 마지막으로 물 준 날짜 (없으면 null)
    @Query(value = """
            SELECT DATE_FORMAT(MAX(water_date), '%Y-%m-%d')
            FROM water_log
            WHERE plant_id = :plantId AND water_date <= :waterDate
            """, nativeQuery = true)
    String select_last_water_date(@Param("plantId") int plantId, @Param("waterDate") LocalDate waterDate);

    // 4-1. 물주기 기록
    @Modifying
    @Query(value = """
            INSERT INTO water_log (plant_id, water_date, water_ml)
            VALUES (:plantId, :#{#req.waterDate()}, :#{#req.waterMl()})
            """, nativeQuery = true)
    void insert_water(@Param("plantId") int plantId, @Param("req") post_water_DTO req);

    // 방금 INSERT한 행의 log_id (같은 트랜잭션 = 같은 DB 연결에서만 정확하다)
    @Query(value = "SELECT CAST(LAST_INSERT_ID() AS SIGNED)", nativeQuery = true)
    Integer select_last_insert_id();

    // 4-2. 물주기 이력 (최신 날짜 순, limit만큼만)
    @Query(value = """
            SELECT log_id     AS logId,
                   DATE_FORMAT(water_date, '%Y-%m-%d') AS waterDate,
                   water_ml   AS waterMl
            FROM water_log
            WHERE plant_id = :plantId
            ORDER BY water_date DESC, log_id DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<WaterRow_DTO> select_water_list(@Param("plantId") int plantId, @Param("limit") int limit);
}
