package com.route.controller;

import com.route.dto.AiRouteResponse;
import com.route.repository.UserRepository;
import com.route.service.AiRouteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/routes")
@Tag(name = "Routes", description = "AI rota üretimi ve yönetimi")
public class RouteController {

    private final AiRouteService aiRouteService;
    private final UserRepository userRepository;

    public RouteController(AiRouteService aiRouteService, UserRepository userRepository) {
        this.aiRouteService = aiRouteService;
        this.userRepository = userRepository;
    }

    /**
     * AI rota oluşturma uç noktası.
     * Rate Limiter (Bucket4j) bu endpoint'i korur.
     *
     * POST /api/routes/generate?city=İstanbul&focus=Sanat
     */
    @Operation(summary = "AI ile kişiselleştirilmiş rota oluştur")
    @PostMapping("/generate")
    public ResponseEntity<AiRouteResponse> generateRoute(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String city,
            @RequestParam(defaultValue = "Genel") String focus) {

        var user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        AiRouteResponse response = aiRouteService.generateAndSaveRoute(user.getId(), city, focus);
        return ResponseEntity.ok(response);
    }
}
