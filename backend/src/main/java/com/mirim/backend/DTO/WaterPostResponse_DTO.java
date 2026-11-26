package com.mirim.backend.DTO;

// 4-1. 물주기 기록 응답 (과습 경고가 없으면 warningMessage는 null)
public record WaterPostResponse_DTO(
        Integer logId,
        boolean warning,
        String warningMessage
) {}
