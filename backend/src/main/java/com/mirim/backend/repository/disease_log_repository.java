package com.mirim.backend.repository;

import com.mirim.backend.DTO.DiseaseLogRow_DTO;
import com.mirim.backend.DTO.post_disease_log_DTO;
import com.mirim.backend.Entity.disease_log;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// 모든 쿼리는 @Query(nativeQuery)로 직접 작성한다 (save, findById 같은 자동 쿼리는 사용하지 않는다)
public interface disease_log_repository extends JpaRepository<disease_log, Integer> {

    // 식물의 키우기 시작일 (식물이 없으면 null)
    @Query(value = "SELECT DATE_FORMAT(start_date, '%Y-%m-%d') FROM my_plant WHERE plant_id = :plantId", nativeQuery = true)
    String select_plant_start_date(@Param("plantId") int plantId);

    // 질병이 존재하는지 확인
    @Query(value = "SELECT COUNT(*) FROM disease WHERE disease_id = :diseaseId", nativeQuery = true)
    int count_disease(@Param("diseaseId") int diseaseId);

    // 같은 식물에 같은 질병이 아직 해결되지 않은 채로 있는지 확인 (중복 등록 방지)
    @Query(value = """
            SELECT COUNT(*) FROM disease_log
            WHERE plant_id = :plantId AND disease_id = :diseaseId AND clear_date IS NULL
            """, nativeQuery = true)
    int count_unresolved(@Param("plantId") int plantId, @Param("diseaseId") int diseaseId);

    // 5-2. 질병 기록 등록 (해결일은 NULL = 진행 중)
    @Modifying
    @Query(value = """
            INSERT INTO disease_log (plant_id, disease_id, disease_date)
            VALUES (:plantId, :#{#req.diseaseId()}, :#{#req.diseaseDate()})
            """, nativeQuery = true)
    void insert_disease_log(@Param("plantId") int plantId, @Param("req") post_disease_log_DTO req);

    // 방금 INSERT한 행의 disease_log_id (같은 트랜잭션 = 같은 DB 연결에서만 정확하다)
    @Query(value = "SELECT CAST(LAST_INSERT_ID() AS SIGNED)", nativeQuery = true)
    Integer select_last_insert_id();

    // 5-3. 질병 이력 (진행 중인 질병이 먼저, 그 안에서는 최신 발생일 순)
    @Query(value = """
            SELECT l.disease_log_id AS diseaseLogId,
                   l.disease_id     AS diseaseId,
                   d.disease_name   AS diseaseName,
                   DATE_FORMAT(l.disease_date, '%Y-%m-%d') AS diseaseDate,
                   DATE_FORMAT(l.clear_date,   '%Y-%m-%d') AS clearDate
            FROM disease_log l
            JOIN disease d ON d.disease_id = l.disease_id
            WHERE l.plant_id = :plantId
            ORDER BY (l.clear_date IS NOT NULL), l.disease_date DESC, l.disease_log_id DESC
            """, nativeQuery = true)
    List<DiseaseLogRow_DTO> select_disease_log_list(@Param("plantId") int plantId);

    // 5-4. 해결 처리할 기록 한 건 (없으면 비어 있음)
    @Query(value = """
            SELECT l.disease_log_id AS diseaseLogId,
                   l.disease_id     AS diseaseId,
                   d.disease_name   AS diseaseName,
                   DATE_FORMAT(l.disease_date, '%Y-%m-%d') AS diseaseDate,
                   DATE_FORMAT(l.clear_date,   '%Y-%m-%d') AS clearDate
            FROM disease_log l
            JOIN disease d ON d.disease_id = l.disease_id
            WHERE l.disease_log_id = :diseaseLogId
            """, nativeQuery = true)
    Optional<DiseaseLogRow_DTO> select_disease_log(@Param("diseaseLogId") int diseaseLogId);

    // 5-4. 질병 해결 처리 (해결일 입력)
    @Modifying
    @Query(value = "UPDATE disease_log SET clear_date = :clearDate WHERE disease_log_id = :diseaseLogId", nativeQuery = true)
    int update_clear_date(@Param("diseaseLogId") int diseaseLogId, @Param("clearDate") LocalDate clearDate);
}
