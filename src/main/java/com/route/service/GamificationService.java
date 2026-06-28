package com.route.service;

import com.route.entity.User;
import com.route.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class GamificationService {

    private final UserRepository userRepository;

    public GamificationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Kullanıcı bir mekanı ziyaret ettiğinde (veya yakınına geldiğinde) tetiklenir.
     * XP veya Sayaç artırılır ve koşullar sağlanıyorsa badge verilir.
     * 
     * @return Kazanılan yeni badge'ler (Eğer yoksa boş liste).
     */
    @Transactional
    public List<String> discoverPlace(Long userId, Long placeId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("Kullanıcı bulunamadı."));

        User.AvatarStats stats = user.getAvatarStats();
        if (stats == null) {
            return List.of(); // Avatar seçmeden badge kazanılamaz
        }

        stats.incrementPlacesDiscovered();
        List<String> newBadges = new ArrayList<>();

        // Badge Kuralları
        if (stats.getPlacesDiscovered() == 1) {
            newBadges.add("İlk Adım");
        } else if (stats.getPlacesDiscovered() == 5) {
            newBadges.add("Deneyimli Kâşif");
        } else if (stats.getPlacesDiscovered() == 20) {
            newBadges.add("Şehir Efsanesi");
        }

        // Yeni kazanılan badgeleri profile ekle
        for (String badge : newBadges) {
            stats.addBadge(badge);
        }

        userRepository.save(user);
        return newBadges;
    }
}
