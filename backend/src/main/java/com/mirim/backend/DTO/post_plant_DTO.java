package com.mirim.backend.DTO;

import java.time.LocalDate;

// 1-3. 식물 등록 요청
public record post_plant_DTO(
    Integer speciesId,
    Integer locationId,
    String area,
    String nickname,
    LocalDate startDate,
    String memo
    ){}
