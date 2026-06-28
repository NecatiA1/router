package com.route.service;

import com.route.dto.AiPlaceDto;
import com.route.dto.AiRouteResponse;
import com.route.entity.User;
import com.route.repository.PlaceRepository;
import com.route.repository.RoutePlaceRepository;
import com.route.repository.RouteRepository;
import com.route.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * AiRouteService Unit Testi.
 *
 * Neden Mockito?
 * Gerçek veritabanına veya OpenAI API'sine bağlanmadan sadece servis mantığını test etmeliyiz.
 * Mockito, repository ve external servisleri "sahte" nesnelerle ikame eder.
 * Bu sayede testler hızlı (ms) ve çevre bağımsız (CI/CD'de API key gerektirmeden) çalışır.
 *
 * Neden @ExtendWith(MockitoExtension.class)?
 * Spring Context'i başlatmadan (çok hızlı) saf Mockito desteği sağlar.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AiRouteService Unit Testleri")
class AiRouteServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PlaceRepository placeRepository;
    @Mock private RouteRepository routeRepository;
    @Mock private RoutePlaceRepository routePlaceRepository;
    @Mock private ObjectMapper objectMapper;
    @Mock private LocationValidationService validationService;

    @InjectMocks
    private AiRouteService aiRouteService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@route.com");
        testUser.setFirstName("Test");
        testUser.setLastName("User");
        testUser.setPasswordHash("hash");

        User.AvatarStats stats = new User.AvatarStats();
        stats.setStamina(70);
        stats.setPace("Yavaş");
        stats.setTraits(List.of("Sanat", "Lezzet"));
        testUser.setAvatarStats(stats);
    }

    @Test
    @DisplayName("API key yoksa mock rota dönmeli")
    void generateAndSaveRoute_withNoApiKey_returnsMockRoute() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(placeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(routeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(routePlaceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(validationService.validateLocation(anyString(), anyString())).thenReturn(Optional.empty());

        // Act — API key boş olduğundan mock veri dönmeli
        AiRouteResponse result = aiRouteService.generateAndSaveRoute(1L, "İstanbul", "Sanat");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.routeTitle()).contains("İstanbul");
        assertThat(result.places()).isNotEmpty();
        assertThat(result.places().get(0).category()).isEqualTo("Sanat");
    }

    @Test
    @DisplayName("Avatar istatistiği olmayan kullanıcı için exception fırlatmalı")
    void generateAndSaveRoute_withNullAvatarStats_throwsException() {
        // Arrange
        testUser.setAvatarStats(null);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // Act & Assert
        assertThatThrownBy(() -> aiRouteService.generateAndSaveRoute(1L, "İstanbul", "Sanat"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Avatar istatistikleri");
    }

    @Test
    @DisplayName("Var olmayan kullanıcı ID için exception fırlatmalı")
    void generateAndSaveRoute_withUnknownUserId_throwsException() {
        // Arrange
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> aiRouteService.generateAndSaveRoute(99L, "Roma", "Lezzet"))
                .isInstanceOf(org.springframework.security.core.userdetails.UsernameNotFoundException.class);
    }

    @Test
    @DisplayName("Rota kaydedilirken routeRepository.save çağrılmalı")
    void generateAndSaveRoute_persistsRouteToDatabase() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(placeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(routeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(routePlaceRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(validationService.validateLocation(anyString(), anyString())).thenReturn(Optional.empty());

        // Act
        aiRouteService.generateAndSaveRoute(1L, "İstanbul", "Lezzet");

        // Assert — En az 1 kez rota kaydedilmeli
        verify(routeRepository, atLeastOnce()).save(any());
        // Her AI mekanı için 1 place ve 1 routePlace kaydı olmalı
        verify(placeRepository, atLeastOnce()).save(any());
        verify(routePlaceRepository, atLeastOnce()).save(any());
    }
}
