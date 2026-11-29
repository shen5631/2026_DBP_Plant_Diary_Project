package com.mirim.backend.DTO;

import java.time.LocalDate;

// 5-2. 질병 기록 등록 요청
public record post_disease_log_DTO(
        Integer diseaseId,
        LocalDate diseaseDate
){}
