package com.mirim.backend.DTO;

// 4-2. 물주기 이력 응답
public record WaterResponse_DTO(
        Integer logId,
        String waterDate,
        Integer waterMl
) {}
