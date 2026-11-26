package com.mirim.backend.DTO;

// 1-1. 식물 목록 응답 (프론트가 바로 쓰는 형태)
public record PlantListResponse_DTO(
        Integer plantId,
        String nickname,
        String speciesName,
        String locationName,
        String area,
        Integer daysGrown,
        String imgName,
        String imgPath,
        Integer daysToNextStage,
        String nextWaterDate,
        Integer dDay,
        boolean thirsty
) {}
