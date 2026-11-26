package com.mirim.backend.DTO;

import java.time.LocalDate;

// 4-1. 물주기 기록 요청
public record post_water_DTO(
        LocalDate waterDate,
        Integer waterMl
){}
