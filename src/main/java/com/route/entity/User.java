package com.route.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "first_name", length = 50)
    private String firstName;

    @Column(name = "last_name", length = 50)
    private String lastName;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "avatar_stats", columnDefinition = "jsonb")
    private AvatarStats avatarStats;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    /**
     * Kullanıcının oyunlaştırma (gamification) profili.
     * JSONB olarak tek kolonda tutulur, çünkü bu yapı sık değişebilir.
     */
    @Getter
    @Setter
    public static class AvatarStats {
        private Integer stamina; // 0-100
        private String pace;     // Yavaş, Hızlı vs.
        private List<String> traits; // Sanat, Lezzet vs.

        // — Gamification (Oyunlaştırma) Verileri —
        private int routesGenerated = 0;
        private int placesDiscovered = 0;
        private List<String> badges = new ArrayList<>();

        public void incrementRoutesGenerated() {
            this.routesGenerated++;
        }

        public void incrementPlacesDiscovered() {
            this.placesDiscovered++;
        }

        public void addBadge(String badge) {
            if (this.badges == null) {
                this.badges = new ArrayList<>();
            }
            if (!this.badges.contains(badge)) {
                this.badges.add(badge);
            }
        }
    }
}