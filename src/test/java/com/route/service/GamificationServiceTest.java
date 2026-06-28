package com.route.service;

import com.route.entity.User;
import com.route.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GamificationService Unit Testleri")
class GamificationServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private GamificationService gamificationService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        User.AvatarStats stats = new User.AvatarStats();
        testUser.setAvatarStats(stats);
    }

    @Test
    @DisplayName("1. mekanı keşfedince 'İlk Adım' rozeti kazanılmalı")
    void discoverPlace_firstTime_givesFirstBadge() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        List<String> newBadges = gamificationService.discoverPlace(1L, 100L);

        assertThat(newBadges).containsExactly("İlk Adım");
        assertThat(testUser.getAvatarStats().getPlacesDiscovered()).isEqualTo(1);
        assertThat(testUser.getAvatarStats().getBadges()).contains("İlk Adım");
        verify(userRepository).save(testUser);
    }

    @Test
    @DisplayName("5. mekanı keşfedince 'Deneyimli Kâşif' rozeti kazanılmalı")
    void discoverPlace_fifthTime_givesExplorerBadge() {
        testUser.getAvatarStats().setPlacesDiscovered(4); // 4 kere keşfetmiş
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        List<String> newBadges = gamificationService.discoverPlace(1L, 101L);

        assertThat(newBadges).containsExactly("Deneyimli Kâşif");
        assertThat(testUser.getAvatarStats().getPlacesDiscovered()).isEqualTo(5);
        verify(userRepository).save(testUser);
    }

    @Test
    @DisplayName("Ara sayılarda rozet verilmemeli")
    void discoverPlace_intermediateTime_givesNoBadge() {
        testUser.getAvatarStats().setPlacesDiscovered(2); // 3. defa olacak
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        List<String> newBadges = gamificationService.discoverPlace(1L, 102L);

        assertThat(newBadges).isEmpty();
        assertThat(testUser.getAvatarStats().getPlacesDiscovered()).isEqualTo(3);
    }
}
