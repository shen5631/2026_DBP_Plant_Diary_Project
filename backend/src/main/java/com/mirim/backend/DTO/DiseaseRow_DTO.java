package com.mirim.backend.DTO;

// 5-1. 질병 목록 쿼리 결과를 받는 프로젝션 (별칭 = getter 이름)
public interface DiseaseRow_DTO {
    Integer getDiseaseId();
    String getDiseaseName();
    String getDiseaseText();
}
