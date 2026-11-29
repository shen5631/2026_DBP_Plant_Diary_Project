package com.mirim.backend.DTO;

// 5-3. 질병 이력 응답 (clearDate가 있으면 resolved = true)
public record DiseaseLogResponse_DTO(
        Integer diseaseLogId,
        Integer diseaseId,
        String diseaseName,
        String diseaseDate,
        String clearDate,
        boolean resolved
) {}
