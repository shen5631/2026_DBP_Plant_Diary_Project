package com.mirim.backend.DTO;

// 2-2. AI 식물 정보 조회 응답 (저장 전이라 speciesId가 없다)
public record SpeciesAiResponse_DTO(
        String plantName,
        String scientific,
        Integer water,
        Integer waterSize,
        String sunlight,
        String source
) {}
