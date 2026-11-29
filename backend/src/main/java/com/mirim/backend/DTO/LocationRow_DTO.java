package com.mirim.backend.DTO;

// 3-1. 위치 목록 쿼리 결과를 받는 프로젝션 (별칭 = getter 이름)
public interface LocationRow_DTO {
    Integer getLocationId();
    String getLocationName();
    String getLightLocation();
}
