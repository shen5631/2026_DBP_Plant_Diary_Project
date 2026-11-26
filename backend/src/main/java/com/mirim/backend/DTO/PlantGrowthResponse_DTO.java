package com.mirim.backend.DTO;

import java.util.List;

// 1-5. 성장 앨범 응답
public record PlantGrowthResponse_DTO(
        Integer daysGrown,
        Stage current,
        Integer daysToNextStage,
        List<Stage> stages
) {
    public record Stage(
            Integer imgId,
            String imgName,
            Integer imgDay,
            String imgPath,
            boolean reached
    ) {}
}
