package com.mirim.backend.repository;

import com.mirim.backend.DTO.DiseaseRow_DTO;
import com.mirim.backend.Entity.disease;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

// 모든 쿼리는 @Query(nativeQuery)로 직접 작성한다 (save, findById 같은 자동 쿼리는 사용하지 않는다)
public interface disease_repository extends JpaRepository<disease, Integer> {

    // 5-1. 질병 목록 (질병 선택 화면에 이름과 증상 설명을 보여준다)
    @Query(value = """
            SELECT disease_id   AS diseaseId,
                   disease_name AS diseaseName,
                   disease_text AS diseaseText
            FROM disease
            ORDER BY disease_id
            """, nativeQuery = true)
    List<DiseaseRow_DTO> select_disease_list();
}
