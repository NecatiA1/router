package com.route.dto;

/**
 * Place entity'sini frontend'e güvenli biçimde taşıyan DTO.
 *
 * Neden Entity yerine DTO?
 * Place entity'si geometry(Point) alanı içeriyor. Jackson bu alanı
 * varsayılan olarak serileştiremez (JTS geometry JSON serializer yoktur).
 * DTO'da latitude/longitude olarak Double'a dönüştürüp gönderiyoruz.
 */
public record PlaceDto(
        Long id,
        String name,
        String description,
        String country,
        String city,
        String category,
        double latitude,
        double longitude
) {}
