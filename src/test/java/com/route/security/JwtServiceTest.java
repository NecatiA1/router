package com.route.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.*;

/**
 * JwtService Unit Testi.
 *
 * Neden ReflectionTestUtils?
 * JwtService'deki @Value alanları Spring container olmadan inject edilemez.
 * ReflectionTestUtils, private @Value alanlarını test ortamında set etmemizi sağlar.
 */
@DisplayName("JwtService Unit Testleri")
class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        // @Value değerlerini test için direkt inject ediyoruz
        ReflectionTestUtils.setField(jwtService, "jwtSecret",
                "test-secret-key-at-least-32-characters-long-for-hs256!");
        ReflectionTestUtils.setField(jwtService, "jwtExpirationMs", 3_600_000L);
    }

    @Test
    @DisplayName("Token üretildikten sonra geçerli olmalı")
    void generatedToken_isValid() {
        String token = jwtService.generateToken("test@route.com", 1L);
        assertThat(jwtService.isTokenValid(token)).isTrue();
    }

    @Test
    @DisplayName("Token'dan doğru email extract edilmeli")
    void extractEmail_returnsCorrectEmail() {
        String token = jwtService.generateToken("ahmet@route.com", 5L);
        assertThat(jwtService.extractEmail(token)).isEqualTo("ahmet@route.com");
    }

    @Test
    @DisplayName("Token'dan doğru userId extract edilmeli")
    void extractUserId_returnsCorrectUserId() {
        String token = jwtService.generateToken("kullanici@route.com", 42L);
        assertThat(jwtService.extractUserId(token)).isEqualTo(42L);
    }

    @Test
    @DisplayName("Bozuk token invalid sayılmalı")
    void corruptedToken_isInvalid() {
        assertThat(jwtService.isTokenValid("bozuk.token.degeri")).isFalse();
    }

    @Test
    @DisplayName("Farklı secretle imzalanmış token invalid sayılmalı")
    void tokenSignedWithDifferentSecret_isInvalid() {
        JwtService otherService = new JwtService();
        ReflectionTestUtils.setField(otherService, "jwtSecret",
                "farkli-secret-key-at-least-32-characters-long-!!!");
        ReflectionTestUtils.setField(otherService, "jwtExpirationMs", 3_600_000L);

        String foreignToken = otherService.generateToken("hacker@evil.com", 0L);

        assertThat(jwtService.isTokenValid(foreignToken)).isFalse();
    }
}
