package com.route.controller;

import com.route.dto.PlaceDto;
import com.route.service.PlaceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/places")
@Tag(name = "Places", description = "Mekan sorgulama ve yakın mekan bulma")
public class PlaceController {

    private final PlaceService placeService;

    public PlaceController(PlaceService placeService) {
        this.placeService = placeService;
    }

    /**
     * Şehre göre mekan listesi — haritanın ilk yüklemesi için.
     * Opsiyonel olarak category filtresi uygulanabilir.
     *
     * GET /api/places?city=İstanbul
     * GET /api/places?city=İstanbul&category=Sanat
     */
    @Operation(summary = "Şehre (ve opsiyonel kategoriye) göre mekanları listele")
    @GetMapping
    public ResponseEntity<List<PlaceDto>> getPlaces(
            @RequestParam String city,
            @RequestParam(required = false) String category) {
        return ResponseEntity.ok(placeService.getPlacesByCityAndCategory(city, category));
    }

    /**
     * PostGIS ST_DWithin ile koordinat bazlı yakın mekan arama.
     *
     * GET /api/places/nearby?lat=41.01&lon=28.97&radius=500
     */
    @Operation(summary = "Koordinat etrafındaki mekanları bul (PostGIS ST_DWithin)")
    @GetMapping("/nearby")
    public ResponseEntity<List<PlaceDto>> getNearby(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "1000") double radius) {
        return ResponseEntity.ok(placeService.getPlacesNearby(lat, lon, radius));
    }
}
