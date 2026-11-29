package com.mirim.backend.repository;

import com.mirim.backend.DTO.PlantDetailRow_DTO;
import com.mirim.backend.DTO.PlantListRow_DTO;
import com.mirim.backend.DTO.post_plant_DTO;
import com.mirim.backend.Entity.plant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


public interface plant_repository extends JpaRepository<plant,Integer> {

    // 1-1. 식물 목록 (종, 위치, 현재 성장 이미지, 다음 단계, 다음 물주기)
    @Query(value = """
            SELECT x.plantId         AS plantId,
                   x.nickname        AS nickname,
                   x.speciesName     AS speciesName,
                   x.locationName    AS locationName,
                   x.area            AS area,
                   x.daysGrown       AS daysGrown,
                   x.imgName         AS imgName,
                   x.imgPath         AS imgPath,
                   x.daysToNextStage AS daysToNextStage,
                   DATE_FORMAT(x.nextWaterDate, '%Y-%m-%d') AS nextWaterDate,
                   DATEDIFF(x.nextWaterDate, CURDATE())     AS dday
            FROM (
                SELECT p.plant_id      AS plantId,
                       p.nickname      AS nickname,
                       s.plant_name    AS speciesName,
                       l.location_name AS locationName,
                       p.area          AS area,
                       DATEDIFF(CURDATE(), p.start_date) + 1 AS daysGrown,
                       i.img_name      AS imgName,
                       i.img_path      AS imgPath,
                       (SELECT MIN(n.img_day) FROM plant_img n
                         WHERE n.img_day > DATEDIFF(CURDATE(), p.start_date) + 1)
                       - (DATEDIFF(CURDATE(), p.start_date) + 1) AS daysToNextStage,
                       DATE_ADD(COALESCE((SELECT MAX(w.water_date) FROM water_log w
                                           WHERE w.plant_id = p.plant_id), p.start_date),
                                INTERVAL s.water DAY) AS nextWaterDate
                FROM my_plant p
                JOIN plant_species s ON s.species_id = p.species_id
                JOIN location l      ON l.location_id = p.location_id
                LEFT JOIN plant_img i ON i.img_day = (SELECT MAX(img_day) FROM plant_img
                                                       WHERE img_day <= DATEDIFF(CURDATE(), p.start_date) + 1)
            ) x
            ORDER BY x.plantId
            """, nativeQuery = true)
    List<PlantListRow_DTO> select_plant();

    // 1-2. 식물 상세 (식물 + 종 + 위치 + 현재 성장 이미지)
    @Query(value = """
            SELECT p.plant_id      AS plantId,
                   p.nickname      AS nickname,
                   p.area          AS area,
                   DATE_FORMAT(p.start_date, '%Y-%m-%d') AS startDate,
                   p.memo          AS memo,
                   s.species_id    AS speciesId,
                   s.plant_name    AS plantName,
                   s.scientific    AS scientific,
                   s.water         AS water,
                   s.water_size    AS waterSize,
                   s.sunlight      AS sunlight,
                   s.source        AS source,
                   l.location_id   AS locationId,
                   l.location_name AS locationName,
                   l.light_location AS lightLocation,
                   DATEDIFF(CURDATE(), p.start_date) + 1 AS daysGrown,
                   i.img_name      AS imgName,
                   i.img_path      AS imgPath
            FROM my_plant p
            JOIN plant_species s ON s.species_id = p.species_id
            JOIN location l      ON l.location_id = p.location_id
            LEFT JOIN plant_img i ON i.img_day = (SELECT MAX(img_day) FROM plant_img
                                                   WHERE img_day <= DATEDIFF(CURDATE(), p.start_date) + 1)
            WHERE p.plant_id = :plantId
            """, nativeQuery = true)
    Optional<PlantDetailRow_DTO> select_plant_detail(@Param("plantId") int plantId);

    // 1-3. 식물 등록
    @Modifying
    @Query(value = """
            INSERT INTO my_plant (species_id, location_id, area, nickname, start_date, memo)
            VALUES (:#{#req.speciesId()}, :#{#req.locationId()}, :#{#req.area()},
                    :#{#req.nickname()}, :#{#req.startDate()}, :#{#req.memo()})
            """, nativeQuery = true)
    void insert_plant(@Param("req") post_plant_DTO req);

    // 방금 INSERT한 행의 ID (같은 트랜잭션 = 같은 DB 연결에서만 정확하다)
    @Query(value = "SELECT CAST(LAST_INSERT_ID() AS SIGNED)", nativeQuery = true)
    Integer select_last_insert_id();

    // 1-4. 식물 삭제 (water_log, disease_log, ai_log는 DB의 ON DELETE CASCADE로 함께 삭제)
    @Modifying
    @Query(value = "DELETE FROM my_plant WHERE plant_id = :plantId", nativeQuery = true)
    int delete_plant(@Param("plantId") int plantId);
}
