package com.mirim.backend.DTO;

// 1-2. 식물 상세 쿼리 결과를 받는 프로젝션 (별칭 = getter 이름)
public interface PlantDetailRow_DTO {
    Integer getPlantId();
    String getNickname();
    String getArea();
    String getStartDate();
    String getMemo();

    Integer getSpeciesId();
    String getPlantName();
    String getScientific();
    Integer getWater();
    Integer getWaterSize();
    String getSunlight();
    String getSource();

    Integer getLocationId();
    String getLocationName();
    String getLightLocation();

    Integer getDaysGrown();
    String getImgName();
    String getImgPath();
}
