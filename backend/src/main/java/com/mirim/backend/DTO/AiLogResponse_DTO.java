package com.mirim.backend.DTO;

// 6-1, 6-2. AI 진단 응답
public record AiLogResponse_DTO(
        Integer aiLogId,
        String aiLogDate,
        String userText,
        String aiText
) {}
