package com.route.repository;

import com.route.entity.Place;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlaceRepository extends JpaRepository<Place, Long> {

    // Neden @Query + native SQL?
    // Spring JPA'nın method-name query builder'ı PostGIS fonksiyonlarını (ST_DWithin,
    // ST_Distance) tanımaz. Bu yüzden native PostgreSQL / PostGIS SQL yazıyoruz.

    /**
     * ST_DWithin: Belirli bir koordinatın etrafındaki belirli mesafedeki mekanları döner.
     * Mesafe birimi: Metre (geography cast ile)
     * GIST index'i kullanır → çok hızlı.
     *
     * @param lon     Kullanıcının anlık boylamı
     * @param lat     Kullanıcının anlık enlemi
     * @param meters  Yarıçap (metre)
     */
    @Query(value = """
        SELECT * FROM places
        WHERE ST_DWithin(
            location::geography,
            ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography,
            :meters
        )
        ORDER BY ST_Distance(
            location::geography,
            ST_SetSRID(ST_MakePoint(:lon, :lat), 4326)::geography
        )
        """, nativeQuery = true)
    List<Place> findPlacesWithinRadius(
            @Param("lon") double lon,
            @Param("lat") double lat,
            @Param("meters") double meters
    );

    /**
     * Şehir ve kategori bazlı filtreleme (Zero-Typing buton entegrasyonu için)
     * Örn: city="İstanbul", category="Sanat"
     */
    List<Place> findByCityIgnoreCaseAndCategoryIgnoreCase(String city, String category);

    /**
     * Sadece şehre göre tüm mekanları döner (initial map load için)
     */
    List<Place> findByCityIgnoreCase(String city);
}
