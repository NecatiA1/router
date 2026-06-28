package com.route.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;


@Entity
@Table(name = "routes")
@Getter
@Setter
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "route_name", nullable = false)
    private String routeName;

    @Column(length = 100)
    private String theme;

    @Column(length = 100)
    private String focus;

    @Column(length = 100)
    private String city;

    // Neden-Sonuç: Bir rota MUTLAKA bir kullanıcıya ait olmalıdır.
    // @ManyToOne ile veritabanına "Çok sayıda rota tek bir kullanıcıya
    // bağlanabilir" diyoruz.
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}