package com.mirim.backend.DTO;

// 1-5. plant_img 조회 결과를 받는 프로젝션
public interface PlantImgRow_DTO {
    Integer getImgId();
    String getImgName();
    Integer getImgDay();
    String getImgPath();
}
