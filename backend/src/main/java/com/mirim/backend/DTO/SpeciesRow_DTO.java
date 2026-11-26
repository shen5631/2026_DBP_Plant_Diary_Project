package com.mirim.backend.DTO;

// 2-1. 식물 종 목록 쿼리 결과를 받는 프로젝션 (별칭 = getter 이름)
public interface SpeciesRow_DTO {
    Integer getSpeciesId();
    String getPlantName();
    String getScientific();
    Integer getWater();
    Integer getWaterSize();
    String getSunlight();
    String getSource();
}
