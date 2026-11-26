package com.mirim.backend.DTO;

// 물주기 처리에 필요한 식물 정보 (시작일 + 종의 물 주기·물 양) 프로젝션
public interface WaterInfoRow_DTO {
    Integer getPlantId();
    String getStartDate();
    Integer getWater();
    Integer getWaterSize();
}
