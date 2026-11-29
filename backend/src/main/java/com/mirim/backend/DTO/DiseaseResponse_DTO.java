package com.mirim.backend.DTO;

// 5-1. 질병 목록 응답
public record DiseaseResponse_DTO(
        Integer diseaseId,
        String diseaseName,
        String diseaseText
) {}
