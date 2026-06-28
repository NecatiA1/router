package com.route.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * AI API'den gelen tam rotanın DTO'su.
 * @JsonIgnoreProperties(ignoreUnknown = true) -> AI ekstra anahtarlar (ör. "token_usage") eklerse çökmez.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AiRouteResponse(
        String routeTitle,
        String routeTheme,
        List<AiPlaceDto> places
) {}
