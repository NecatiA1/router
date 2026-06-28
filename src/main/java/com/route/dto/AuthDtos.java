package com.route.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Register ve Login isteklerinde kullanılacak DTO'lar.
 *
 * Neden Entity değil DTO kullanıyoruz?
 * Entity doğrudan Controller'a bağlanırsa, kullanıcı
 * JSON'a "id" veya "passwordHash" gibi alanlar ekleyerek
 * veritabanını manipüle edebilir (Mass Assignment saldırısı).
 * DTO yalnızca istemcinin GÖNDEREBİLECEĞİ alanları tanımlar.
 */
public class AuthDtos {

    public record RegisterRequest(
        @NotBlank(message = "Ad boş olamaz")
        String firstName,

        @NotBlank(message = "Soyad boş olamaz")
        String lastName,

        @Email(message = "Geçerli bir e-posta giriniz")
        @NotBlank
        String email,

        @NotBlank
        @Size(min = 8, message = "Şifre en az 8 karakter olmalı")
        String password
    ) {}

    public record LoginRequest(
        @Email @NotBlank String email,
        @NotBlank String password
    ) {}

    public record AuthResponse(
        Long userId,
        String email,
        String firstName
    ) {}
}
