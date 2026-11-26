package com.mirim.backend.DTO;

// 2-3. 식물 종 저장 요청
public record post_species_DTO (
        String plantName,
        String scientific,
        Integer water,
        Integer waterSize,
        String sunlight,
        String source
){}
