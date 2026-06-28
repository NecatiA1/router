package com.route.service;

import com.route.dto.PlaceDto;
import com.route.entity.Place;
import com.route.repository.PlaceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlaceService {

    private final PlaceRepository placeRepository;

    public PlaceService(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    /**
     * Şehre ve kategoriye göre mekanları döner.
     * entity → DTO dönüşümü burada yapılır.
     *
     * Neden burada dönüştürüyoruz?
     * Place entity'sindeki JTS geometry nesnesi Jackson ile serileşemez.
     * DTO'da latitude/longitude olarak Double'a dönüştürüp gönderiyoruz.
     */
    public List<PlaceDto> getPlacesByCityAndCategory(String city, String category) {
        List<Place> places = (category == null || category.isBlank())
                ? placeRepository.findByCityIgnoreCase(city)
                : placeRepository.findByCityIgnoreCaseAndCategoryIgnoreCase(city, category);

        return places.stream().map(this::toDto).toList();
    }

    /**
     * Koordinat bazlı yakınlık sorgusu (PostGIS ST_DWithin).
     */
    public List<PlaceDto> getPlacesNearby(double lat, double lon, double radiusMeters) {
        return placeRepository.findPlacesWithinRadius(lon, lat, radiusMeters)
                .stream()
                .map(this::toDto)
                .toList();
    }

    /**
     * Place entity → PlaceDto dönüşümü.
     * geometry.getX() = boylam (longitude), geometry.getY() = enlem (latitude).
     */
    public PlaceDto toDto(Place place) {
        return new PlaceDto(
                place.getId(),
                place.getName(),
                place.getDescription(),
                place.getCountry(),
                place.getCity(),
                place.getCategory(),
                place.getLocation() != null ? place.getLocation().getY() : 0.0,
                place.getLocation() != null ? place.getLocation().getX() : 0.0
        );
    }
}
