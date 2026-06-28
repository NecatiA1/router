package com.route.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * AI API'den gelen cevap için Place DTO'su.
 * @JsonIgnoreProperties(ignoreUnknown = true) -> AI fazladan key dönerse çökmeyi önler.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AiPlaceDto(
        String name,
        String description,
        String reason,
        Double latitude,
        Double longitude,
        String category
) {}
