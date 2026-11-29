package com.mirim.backend.DTO;

// 5-3, 5-4. 질병 기록 쿼리 결과를 받는 프로젝션 (별칭 = getter 이름)
public interface DiseaseLogRow_DTO {
    Integer getDiseaseLogId();
    Integer getDiseaseId();
    String getDiseaseName();
    String getDiseaseDate();
    String getClearDate();
}
