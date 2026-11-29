package com.mirim.backend.DTO;

// 5-4. 질병 해결 처리 응답
public record DiseaseClearResponse_DTO(
        Integer diseaseLogId,
        String clearDate
) {}
