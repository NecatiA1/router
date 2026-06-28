package com.route.controller;

import com.route.repository.UserRepository;
import com.route.service.GamificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/places")
@Tag(name = "Gamification", description = "Mekan keşfetme ve oyunlaştırma mekanikleri")
public class GamificationController {

    private final GamificationService gamificationService;
    private final UserRepository userRepository;

    public GamificationController(GamificationService gamificationService, UserRepository userRepository) {
        this.gamificationService = gamificationService;
        this.userRepository = userRepository;
    }

    /**
     * Kullanıcı bir mekanın yanına gelip "Keşfettim" dediğinde çalışır.
     * 
     * POST /api/places/{id}/discover
     */
    @Operation(summary = "Mekanı keşfedildi olarak işaretle ve XP/Badge kazan")
    @PostMapping("/{placeId}/discover")
    public ResponseEntity<DiscoverResponse> discoverPlace(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long placeId) {

        var user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        
        List<String> newBadges = gamificationService.discoverPlace(user.getId(), placeId);
        
        String message = newBadges.isEmpty() 
            ? "Mekan keşfedildi!" 
            : "Yeni rozet kazandınız: " + String.join(", ", newBadges);
            
        return ResponseEntity.ok(new DiscoverResponse(message, newBadges));
    }

    public record DiscoverResponse(String message, List<String> newBadges) {}
}
