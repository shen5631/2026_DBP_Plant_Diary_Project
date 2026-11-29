package com.mirim.backend.DTO;

// 3-1. 위치 목록 응답
public record LocationResponse_DTO(
        Integer locationId,
        String locationName,
        String lightLocation
) {}
