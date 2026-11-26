package com.mirim.backend.repository;

import com.mirim.backend.DTO.SpeciesRow_DTO;
import com.mirim.backend.DTO.post_species_DTO;
import com.mirim.backend.Entity.species;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// 모든 쿼리는 @Query(nativeQuery)로 직접 작성한다 (save, findById 같은 자동 쿼리는 사용하지 않는다)
public interface species_repository extends JpaRepository<species,Integer> {

    // 2-1. 식물 종 검색 (keyword가 빈 문자열이면 전체 목록, 종 이름 또는 학명에 포함되면 검색)
    @Query(value = """
            SELECT species_id  AS speciesId,
                   plant_name  AS plantName,
                   scientific  AS scientific,
                   water       AS water,
                   water_size  AS waterSize,
                   sunlight    AS sunlight,
                   source      AS source
            FROM plant_species
            WHERE :keyword = ''
               OR plant_name LIKE CONCAT('%', :keyword, '%') ESCAPE '|'
               OR scientific LIKE CONCAT('%', :keyword, '%') ESCAPE '|'
            ORDER BY plant_name
            """, nativeQuery = true)
    List<SpeciesRow_DTO> select_species(@Param("keyword") String keyword);

    // 2-3. 식물 종 저장
    @Modifying
    @Query(value = """
            INSERT INTO plant_species (plant_name, scientific, water, water_size, sunlight, source)
            VALUES (:#{#req.plantName()}, :#{#req.scientific()}, :#{#req.water()},
                    :#{#req.waterSize()}, :#{#req.sunlight()}, :#{#req.source()})
            """, nativeQuery = true)
    void insert_species(@Param("req") post_species_DTO req);

    // 방금 저장한 종의 ID (plant_name은 UNIQUE)
    @Query(value = "SELECT species_id FROM plant_species WHERE plant_name = :name", nativeQuery = true)
    Integer select_id(@Param("name") String name);

    // 종 이름 중복 확인
    @Query(value = "SELECT COUNT(*) FROM plant_species WHERE plant_name = :name", nativeQuery = true)
    int count_name(@Param("name") String name);

    // 식물 등록 시 종이 존재하는지 확인
    @Query(value = "SELECT COUNT(*) FROM plant_species WHERE species_id = :speciesId", nativeQuery = true)
    int count_by_id(@Param("speciesId") int speciesId);
}
