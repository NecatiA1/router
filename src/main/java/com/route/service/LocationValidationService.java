package com.route.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;
import java.util.logging.Logger;

/**
 * AI'ın ürettiği mekanları OpenStreetMap (Nominatim API) ile doğrulayan servis.
 * 
 * Neden Doğrulama Gerekiyor?
 * AI (GPT-4 vb.) bazen gerçekte olmayan mekanlar uydurabilir (hallucination) veya
 * koordinatlarını (lat/lon) tamamen yanlış sallayabilir.
 * 
 * Neden Nominatim?
 * Google Places API ücretlidir. Nominatim tamamen açık kaynak ve ücretsizdir.
 * DİKKAT: Nominatim Usage Policy gereği saniyede en fazla 1 istek atılmalı 
 * ve geçerli bir User-Agent (örn: email/proje adı) belirtilmelidir.
 */
@Service
public class LocationValidationService {

    private static final Logger log = Logger.getLogger(LocationValidationService.class.getName());
    private static final String NOMINATIM_URL = "https://nominatim.openstreetmap.org/search?q={query}&format=json&limit=1";
    
    // Nominatim policy gereği tanımlı User-Agent
    private static final String USER_AGENT = "RouteGamifiedApp/1.0 (test@route.com)";
    
    private final RestTemplate restTemplate;

    public LocationValidationService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public LocationValidationService() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * Nominatim'den dönen cevabı karşılamak için iç DTO.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record NominatimResponse(
            String lat,
            String lon,
            String display_name
    ) {}

    /**
     * AI'ın verdiği ismi şehre göre aratır.
     * Bulursa gerçek lat/lon döner. Bulamazsa empty döner.
     */
    public Optional<ValidatedLocation> validateLocation(String placeName, String city) {
        try {
            // Rate limit policy'sine saygı göstermek için ufak bir bekleme (Thread.sleep) eklenebilir, 
            // ancak genelde senkron akışlarda ardışık 3-4 çağrı tolere edilir.
            // Gerçek üretim ortamında WebClient ile rate-limiter kuyruğu yapılmalıdır.
            Thread.sleep(1000); 

            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", USER_AGENT);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            String query = placeName + " " + city;
            
            ResponseEntity<NominatimResponse[]> response = restTemplate.exchange(
                    NOMINATIM_URL,
                    HttpMethod.GET,
                    entity,
                    NominatimResponse[].class,
                    query
            );

            NominatimResponse[] body = response.getBody();
            if (body != null && body.length > 0) {
                NominatimResponse firstResult = body[0];
                log.info("Doğrulandı: " + placeName + " -> " + firstResult.display_name());
                
                return Optional.of(new ValidatedLocation(
                        Double.parseDouble(firstResult.lat()),
                        Double.parseDouble(firstResult.lon())
                ));
            }
            
            log.warning("Doğrulanamadı (AI uydurması olabilir): " + placeName);
            return Optional.empty();
            
        } catch (Exception e) {
            log.severe("Nominatim API çağrısında hata: " + e.getMessage());
            return Optional.empty(); // Hata anında da fail-safe olarak boş dön
        }
    }

    public record ValidatedLocation(double latitude, double longitude) {}
}
