package com.route.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@DisplayName("LocationValidationService Unit Testleri")
class LocationValidationServiceTest {

    private RestTemplate restTemplate;
    private MockRestServiceServer mockServer;
    private LocationValidationService validationService;

    @BeforeEach
    void setUp() {
        restTemplate = new RestTemplate();
        mockServer = MockRestServiceServer.createServer(restTemplate);
        validationService = new LocationValidationService(restTemplate);
    }

    @Test
    @DisplayName("API sonuç dönerse Optional(Location) dönmeli")
    void validateLocation_withValidResult_returnsLocation() throws Exception {
        String mockJsonResponse = "[{\"lat\": \"41.015\", \"lon\": \"28.979\", \"display_name\": \"İstanbul Sanat Galerisi\"}]";
        
        mockServer.expect(requestTo(new URI("https://nominatim.openstreetmap.org/search?q=Sanat%20Galerisi%20%C4%B0stanbul&format=json&limit=1")))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(mockJsonResponse, MediaType.APPLICATION_JSON));

        Optional<LocationValidationService.ValidatedLocation> result = validationService.validateLocation("Sanat Galerisi", "İstanbul");

        assertThat(result).isPresent();
        assertThat(result.get().latitude()).isEqualTo(41.015);
        assertThat(result.get().longitude()).isEqualTo(28.979);
        mockServer.verify();
    }

    @Test
    @DisplayName("API boş sonuç dönerse Optional.empty() dönmeli")
    void validateLocation_withEmptyResult_returnsEmpty() throws Exception {
        String mockJsonResponse = "[]";
        
        mockServer.expect(requestTo(new URI("https://nominatim.openstreetmap.org/search?q=Var%20Olmayan%20Yer%20%C4%B0stanbul&format=json&limit=1")))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(mockJsonResponse, MediaType.APPLICATION_JSON));

        Optional<LocationValidationService.ValidatedLocation> result = validationService.validateLocation("Var Olmayan Yer", "İstanbul");

        assertThat(result).isEmpty();
        mockServer.verify();
    }
}
