package com.mirim.backend.DTO;

public record post_species_DTO (
        String plantName,
        String scientific,
        int water,
        int waterSize,
        String sunlight,
        String source
){}
