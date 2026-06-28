package com.route.service;

import com.route.dto.AiPlaceDto;
import com.route.dto.AiRouteResponse;
import com.route.entity.Place;
import com.route.entity.Route;
import com.route.entity.RoutePlace;
import com.route.entity.User;
import com.route.repository.PlaceRepository;
import com.route.repository.RouteRepository;
import com.route.repository.RoutePlaceRepository;
import com.route.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.*;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * AI Rota üretim servisi.
 *
 * Hangi kütüphane ile API çağrısı yapıyoruz?
 * Raw RestTemplate + Jackson: OpenAI veya Gemini API'sini config ile değiştirebiliriz.
 * spring-ai henüz production için yeterince olgun değil; bu yaklaşım tam kontrol sağlar.
 */
@Service
public class AiRouteService {

    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";

    private final UserRepository userRepository;
    private final PlaceRepository placeRepository;
    private final RouteRepository routeRepository;
    private final RoutePlaceRepository routePlaceRepository;
    private final ObjectMapper objectMapper;
    private final GeometryFactory geometryFactory;
    private final LocationValidationService validationService;

    @Value("${app.gemini.api-key:}")
    private String geminiApiKey;

    private static final String SYSTEM_PROMPT_TEMPLATE = """
        Sen yalnızca 'Yerel ve Gizli' (Hidden Gems) mekanları bilen usta bir rehbersin.
        Kullanıcı asla standart, turistik ve kalabalık yerleri görmek istemiyor.
        
        Kullanıcı Profili (Avatar İstatistikleri):
        - Yürüme Kapasitesi (Stamina): %d / 100. (Hesaplanan Maksimum Yarıçap: %.1f km)
        - Tempo (Pace): %s
        - İlgilendiği Konseptler (Traits): %s
        - Odak (Kullanıcının seçtiği buton): %s
        - Hedef Şehir: %s
        
        Kurallar:
        1. Asla herkesin bildiği turistik yerleri önerme (Kolezyum, Eyfel Kulesi gibi).
        2. Mekanlar birbirine yürüyüş mesafesinde olmalı. İki mekan arası mesafe ASLA verilen Maksimum Yarıçapı geçmemelidir.
        3. Stamina düşükse mekanları çok yakın tut (max 1-2 km).
        4. Çıktıyı SADECE aşağıdaki JSON formatında ver.
        
        {"routeTitle":"...","routeTheme":"...","places":[{"name":"...","description":"...","reason":"...","latitude":0.0,"longitude":0.0,"category":"..."}]}
        """;

    public AiRouteService(UserRepository userRepository,
                          PlaceRepository placeRepository,
                          RouteRepository routeRepository,
                          RoutePlaceRepository routePlaceRepository,
                          ObjectMapper objectMapper,
                          LocationValidationService validationService) {
        this.userRepository = userRepository;
        this.placeRepository = placeRepository;
        this.routeRepository = routeRepository;
        this.routePlaceRepository = routePlaceRepository;
        this.objectMapper = objectMapper;
        this.validationService = validationService;
        this.geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);
    }

    /**
     * AI'dan rota üretir ve veritabanına persist eder.
     * @Cacheable: Aynı parametre kombinasyonunda Redis'ten döner, API'ye gitmez.
     */
    @Cacheable(value = "ai_routes", key = "#city + '-' + #focus + '-' + #userId")
    @Transactional
    public AiRouteResponse generateAndSaveRoute(Long userId, String city, String focus) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("Kullanıcı bulunamadı."));

        User.AvatarStats stats = user.getAvatarStats();
        if (stats == null) {
            throw new IllegalStateException("Avatar istatistikleri henüz ayarlanmamış.");
        }

        AiRouteResponse aiResponse = callGemini(stats, city, focus);
        if (aiResponse == null) {
            throw new RuntimeException("AI'dan geçerli yanıt alınamadı.");
        }

        // Rota kaydı
        Route route = new Route();
        route.setRouteName(aiResponse.routeTitle());
        route.setTheme(aiResponse.routeTheme());
        route.setFocus(focus);
        route.setCity(city);
        route.setUser(user);
        routeRepository.save(route);

        // Mekanları kaydet ve rotaya bağla
        int order = 1;
        for (AiPlaceDto aiPlace : aiResponse.places()) {
            
            // ─── OSM Nominatim Doğrulaması ───
            // AI koordinat uydurmuş olabilir. İsme göre OSM'den aratıyoruz.
            double finalLat = aiPlace.latitude() != null ? aiPlace.latitude() : 0.0;
            double finalLon = aiPlace.longitude() != null ? aiPlace.longitude() : 0.0;
            
            var validatedOpt = validationService.validateLocation(aiPlace.name(), city);
            if (validatedOpt.isPresent()) {
                finalLat = validatedOpt.get().latitude();
                finalLon = validatedOpt.get().longitude();
            } else {
                // Eğer OSM'de mekan yoksa, güvenilmez olduğu için bu mekanı atlayabiliriz
                // Ama şimdilik AI'ın koordinatını kullanarak ekliyoruz (gizemli mekan)
                System.out.println("UYARI: OSM'de bulunamadı, AI koordinatı kullanılıyor: " + aiPlace.name());
            }

            Place place = new Place();
            place.setName(aiPlace.name());
            place.setDescription(aiPlace.description());
            place.setCategory(aiPlace.category());
            place.setCity(city);
            place.setCountry("");
            place.setLocation(geometryFactory.createPoint(
                    new Coordinate(finalLon, finalLat)));
            placeRepository.save(place);

            RoutePlace rp = new RoutePlace();
            rp.setRoute(route);
            rp.setPlace(place);
            rp.setVisitOrder(order++);
            routePlaceRepository.save(rp);
        }

        // Oyunlaştırma: Rota üretme sayacını artır
        stats.incrementRoutesGenerated();
        userRepository.save(user);

        return aiResponse;
    }

    private AiRouteResponse callGemini(User.AvatarStats stats, String city, String focus) {
        if (geminiApiKey == null || geminiApiKey.isBlank()) {
            return buildMockResponse(city, focus);
        }

        // Stamina'ya göre maksimum yarıçap km hesaplaması:
        // Stamina 100 => 5 km yürüyüş yarıçapı
        // Stamina 20  => 1 km yürüyüş yarıçapı
        double maxRadiusKm = (stats.getStamina() / 100.0) * 5.0;

        String prompt = String.format(SYSTEM_PROMPT_TEMPLATE,
                stats.getStamina(),
                maxRadiusKm,
                stats.getPace(),
                String.join(", ", stats.getTraits()),
                focus,
                city);

        // Gemini API JSON request payload:
        // {
        //   "contents": [
        //     {
        //       "role": "user",
        //       "parts": [
        //         { "text": "<PROMPT>" }
        //       ]
        //     }
        //   ],
        //   "systemInstruction": {
        //     "parts": [
        //       { "text": "You only respond in JSON. Follow the requested format exactly." }
        //     ]
        //   },
        //   "generationConfig": {
        //     "responseMimeType": "application/json"
        //   }
        // }
        Map<String, Object> userPart = Map.of("text", prompt);
        Map<String, Object> userContent = Map.of(
            "role", "user",
            "parts", List.of(userPart)
        );

        Map<String, Object> systemPart = Map.of("text", "You only respond in JSON. Follow the requested format exactly.");
        Map<String, Object> systemInstruction = Map.of(
            "parts", List.of(systemPart)
        );

        Map<String, Object> generationConfig = Map.of(
            "responseMimeType", "application/json"
        );

        Map<String, Object> body = Map.of(
            "contents", List.of(userContent),
            "systemInstruction", systemInstruction,
            "generationConfig", generationConfig
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-goog-api-key", geminiApiKey);

        try {
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<Map> response = restTemplate.exchange(
                    GEMINI_API_URL, HttpMethod.POST,
                    new HttpEntity<>(body, headers), Map.class);

            @SuppressWarnings("unchecked")
            Map<String, Object> bodyMap = response.getBody();
            if (bodyMap == null) {
                return buildMockResponse(city, focus);
            }

            @SuppressWarnings("unchecked")
            List<?> candidates = (List<?>) bodyMap.get("candidates");
            if (candidates == null || candidates.isEmpty()) {
                return buildMockResponse(city, focus);
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> candidate = (Map<String, Object>) candidates.get(0);
            @SuppressWarnings("unchecked")
            Map<String, Object> contentMap = (Map<String, Object>) candidate.get("content");
            @SuppressWarnings("unchecked")
            List<?> parts = (List<?>) contentMap.get("parts");
            if (parts == null || parts.isEmpty()) {
                return buildMockResponse(city, focus);
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> part = (Map<String, Object>) parts.get(0);
            String content = (String) part.get("text");

            return objectMapper.readValue(content, AiRouteResponse.class);
        } catch (Exception e) {
            e.printStackTrace();
            return buildMockResponse(city, focus);
        }
    }

    private AiRouteResponse buildMockResponse(String city, String focus) {
        AiPlaceDto place = new AiPlaceDto(
                "Lokal Keşif Noktası",
                "Yalnızca yerli halkın bildiği, tenha ve özgün bir nokta.",
                "Avatar'ının " + focus + " özelliğiyle uyumlu.",
                41.0151, 28.9795,
                focus
        );
        return new AiRouteResponse(
                city + " Gizli Rota",
                focus + " Teması",
                List.of(place)
        );
    }
}
