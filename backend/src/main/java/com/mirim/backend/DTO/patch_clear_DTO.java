package com.mirim.backend.DTO;

import java.time.LocalDate;

// 5-4. 질병 해결 처리 요청
public record patch_clear_DTO(
        LocalDate clearDate
){}
