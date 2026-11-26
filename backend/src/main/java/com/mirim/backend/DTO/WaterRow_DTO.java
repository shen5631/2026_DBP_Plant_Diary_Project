package com.mirim.backend.DTO;

// 4-2. 물주기 이력 쿼리 결과를 받는 프로젝션 (별칭 = getter 이름)
public interface WaterRow_DTO {
    Integer getLogId();
    String getWaterDate();
    Integer getWaterMl();
}
