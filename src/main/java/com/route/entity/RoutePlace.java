package com.route.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "route_places")
@Getter
@Setter
public class RoutePlace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Neden-Sonuç: Bu satır hangi rotaya ait?
    @ManyToOne
    @JoinColumn(name = "route_id", nullable = false)
    private Route route;

    // Neden-Sonuç: Bu satır hangi mekana işaret ediyor?
    @ManyToOne
    @JoinColumn(name = "place_id", nullable = false)
    private Place place;

    // Kullanıcının bu mekanı kaçıncı sırada gezeceği (Örn: 1. durak, 2. durak)
    @Column(name = "visit_order", nullable = false)
    private Integer visitOrder;
}