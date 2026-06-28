package com.route.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.route.entity.User;

import java.util.List;

/**
 * Avatar güncelleme DTO'su.
 * Kullanıcı avatar özelliklerini (Stamina, Pace, Traits) kaydeder.
 */
public record AvatarUpdateRequest(
        @NotNull(message = "Stamina 0-100 arasında olmalı")
        Integer stamina,

        @NotBlank(message = "Tempo boş olamaz")
        String pace,

        @NotNull
        List<String> traits
) {
    /**
     * DTO → Entity iç sınıfına dönüşüm.
     */
    public User.AvatarStats toAvatarStats() {
        User.AvatarStats stats = new User.AvatarStats();
        stats.setStamina(stamina);
        stats.setPace(pace);
        stats.setTraits(traits);
        return stats;
    }
}
