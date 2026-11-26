package com.mirim.backend.DTO;

// 1-2. 식물 상세 응답 (종 정보와 위치 정보를 묶어서 내려준다)
public record PlantDetailResponse_DTO(
        Integer plantId,
        String nickname,
        String area,
        String startDate,
        String memo,
        Species species,
        Location location,
        Integer daysGrown,
        String imgName,
        String imgPath
) {
    public record Species(
            Integer speciesId,
            String plantName,
            String scientific,
            Integer water,
            Integer waterSize,
            String sunlight,
            String source
    ) {}

    public record Location(
            Integer locationId,
            String locationName,
            String lightLocation
    ) {}
}
