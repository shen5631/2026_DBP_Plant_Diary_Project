package com.mirim.backend.repository;

import com.mirim.backend.DTO.AiLogRow_DTO;
import com.mirim.backend.DTO.AiPlantRow_DTO;
import com.mirim.backend.Entity.ai;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// 모든 쿼리는 @Query(nativeQuery)로 직접 작성한다 (save, findById 같은 자동 쿼리는 사용하지 않는다)
public interface ai_repository extends JpaRepository<ai, Integer> {

    // 식물이 존재하는지 확인
    @Query(value = "SELECT COUNT(*) FROM my_plant WHERE plant_id = :plantId", nativeQuery = true)
    int count_plant(@Param("plantId") int plantId);

    // 6-1. AI에게 보낼 식물 정보 (식물 + 종 + 위치), 식물이 없으면 비어 있음
    @Query(value = """
            SELECT p.plant_id      AS plantId,
                   p.nickname      AS nickname,
                   p.area          AS area,
                   DATE_FORMAT(p.start_date, '%Y-%m-%d') AS startDate,
                   DATEDIFF(CURDATE(), p.start_date) + 1 AS daysGrown,
                   p.memo          AS memo,
                   s.plant_name    AS plantName,
                   s.scientific    AS scientific,
                   s.water         AS water,
                   s.water_size    AS waterSize,
                   s.sunlight      AS sunlight,
                   l.location_name AS locationName,
                   l.light_location AS lightLocation
            FROM my_plant p
            JOIN plant_species s ON s.species_id = p.species_id
            JOIN location l      ON l.location_id = p.location_id
            WHERE p.plant_id = :plantId
            """, nativeQuery = true)
    Optional<AiPlantRow_DTO> select_ai_plant(@Param("plantId") int plantId);

    // 6-1. AI 진단 결과 저장
    @Modifying
    @Query(value = """
            INSERT INTO ai_log (plant_id, ai_log_date, user_text, ai_text)
            VALUES (:plantId, :aiLogDate, :userText, :aiText)
            """, nativeQuery = true)
    void insert_ai_log(@Param("plantId") int plantId,
                       @Param("aiLogDate") LocalDate aiLogDate,
                       @Param("userText") String userText,
                       @Param("aiText") String aiText);

    // 방금 INSERT한 행의 ai_log_id (같은 트랜잭션 = 같은 DB 연결에서만 정확하다)
    @Query(value = "SELECT CAST(LAST_INSERT_ID() AS SIGNED)", nativeQuery = true)
    Integer select_last_insert_id();

    // 6-2. AI 진단 이력 (최신 날짜 순)
    @Query(value = """
            SELECT ai_log_id AS aiLogId,
                   DATE_FORMAT(ai_log_date, '%Y-%m-%d') AS aiLogDate,
                   user_text AS userText,
                   ai_text   AS aiText
            FROM ai_log
            WHERE plant_id = :plantId
            ORDER BY ai_log_date DESC, ai_log_id DESC
            """, nativeQuery = true)
    List<AiLogRow_DTO> select_ai_log_list(@Param("plantId") int plantId);
}
