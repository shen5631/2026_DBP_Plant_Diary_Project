package com.mirim.backend.repository;

import com.mirim.backend.DTO.AiLogRow_DTO;
import com.mirim.backend.Entity.ai;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ai_repository extends JpaRepository<ai, Integer> {

    // 식물이 존재하는지 확인
    @Query(value = "SELECT COUNT(*) FROM my_plant WHERE plant_id = :plantId", nativeQuery = true)
    int count_plant(@Param("plantId") int plantId);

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
