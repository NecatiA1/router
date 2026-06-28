package com.route.repository;

import com.route.entity.Place;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * PlaceRepository Integration Testi — PostGIS spatial sorgular için.
 *
 * Neden TestContainers?
 * ST_DWithin, ST_Distance gibi PostGIS fonksiyonları GERÇEK PostgreSQL + PostGIS gerektirir.
 * H2 veya hsqldb bu fonksiyonları desteklemez.
 * TestContainers test başlarken gerçek bir Docker container ayağa kaldırır ve testten sonra yok eder.
 * Bu sayede CI/CD pipeline'da gerçek veritabanı ortamı simüle edilir.
 *
 * Neden @SpringBootTest?
 * @DataJpaTest Spring Boot 4.1'de farklı bir starter gerektiriyor.
 * @SpringBootTest tüm context'i yükler ama TestContainers ile gerçek DB verir —
 * integration test için yeterince hızlı (genelde 20-30 saniye).
 */
@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("PlaceRepository PostGIS Integration Testleri")
class PlaceRepositoryTest {

    // PostGIS destekli Docker image
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            DockerImageName.parse("postgis/postgis:15-3.4")
                    .asCompatibleSubstituteFor("postgres"))
            .withDatabaseName("route_test_db")
            .withUsername("test")
            .withPassword("test");

    // TestContainer'ın dinamik URL'sini Spring datasource'a bağla
    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.flyway.enabled", () -> "true");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
    }

    @Autowired
    private PlaceRepository placeRepository;

    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    private Place createPlace(String name, String city, String category, double lon, double lat) {
        Place place = new Place();
        place.setName(name);
        place.setCity(city);
        place.setCategory(category);
        place.setLocation(geometryFactory.createPoint(new Coordinate(lon, lat)));
        return placeRepository.save(place);
    }

    @Test
    @DisplayName("Persist ve findByCity: Kaydedilen mekan şehre göre bulunabilmeli")
    void persistAndFindByCity_returnsCorrectPlaces() {
        long beforeCount = placeRepository.findByCityIgnoreCase("TestCity").size();
        createPlace("T Galeri", "TestCity", "Sanat", 28.974, 41.015);
        createPlace("T Restoran", "TestCity", "Lezzet", 28.980, 41.010);

        List<Place> results = placeRepository.findByCityIgnoreCase("TestCity");
        assertThat(results.size()).isGreaterThanOrEqualTo(2);
        assertThat(results).extracting(Place::getCity).containsOnly("TestCity");
    }

    @Test
    @DisplayName("findByCityAndCategory: Kategori filtresi doğru çalışmalı")
    void findByCityAndCategory_filtersCorrectly() {
        createPlace("IT Galeri", "IntTestCity", "Sanat", 28.974, 41.015);
        createPlace("IT Restoran", "IntTestCity", "Lezzet", 28.980, 41.010);

        List<Place> sanats = placeRepository.findByCityIgnoreCaseAndCategoryIgnoreCase("IntTestCity", "Sanat");
        assertThat(sanats).isNotEmpty();
        assertThat(sanats).extracting(Place::getCategory).containsOnly("Sanat");
    }

    @Test
    @DisplayName("ST_DWithin: 500m içindeki mekanlar bulunmalı, dışarıdakiler hariç tutulmalı")
    void findPlacesWithinRadius_spatialQueryWorksCorrectly() {
        double centerLon = 35.1234;
        double centerLat = 38.5678;

        // ~50m yakında
        createPlace("Yakın Mekan", "SpatialCity", "Sanat",
                centerLon + 0.0005, centerLat + 0.0005);
        // ~16km uzakta
        createPlace("Uzak Mekan", "SpatialCity", "Lezzet",
                centerLon + 0.2, centerLat + 0.2);

        List<Place> nearbyPlaces = placeRepository.findPlacesWithinRadius(centerLon, centerLat, 500);

        assertThat(nearbyPlaces)
                .as("500m içindeki mekan bulunmalı")
                .extracting(Place::getName)
                .contains("Yakın Mekan")
                .doesNotContain("Uzak Mekan");
    }
}
