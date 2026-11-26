package com.mirim.backend.DTO;

// 2-1. 식물 종 목록 응답
public record SpeciesResponse_DTO(
        Integer speciesId,
        String plantName,
        String scientific,
        Integer water,
        Integer waterSize,
        String sunlight,
        String source
) {}
