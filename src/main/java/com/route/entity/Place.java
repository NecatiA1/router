package com.route.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.locationtech.jts.geom.Point;

@Entity
@Table(name = "places")
@Getter
@Setter
public class Place {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String country;

    private String city;

    @Column(length = 100)
    private String category;

    // Harita üzerindeki matematiksel konum verileri
    // PostGIS optimizasyonu için enlem/boylam yerine JTS Geometry Point kullanıyoruz
    @Column(columnDefinition = "geometry(Point,4326)")
    private Point location;
}