package com.mirim.backend.DTO;

// 1-1. 식물 목록 쿼리 결과를 받는 프로젝션 (별칭 = getter 이름)
public interface PlantListRow_DTO {
    Integer getPlantId();
    String getNickname();
    String getSpeciesName();
    String getLocationName();
    String getArea();
    Integer getDaysGrown();
    String getImgName();
    String getImgPath();
    Integer getDaysToNextStage();
    String getNextWaterDate();
    Integer getDday();
}
