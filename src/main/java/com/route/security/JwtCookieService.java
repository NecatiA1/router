package com.route.security;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

@Service
public class JwtCookieService {

    // Neden JWT'yi LocalStorage'da tutmuyoruz?
    // Eğer bir saldırgan XSS (Cross-Site Scripting) açığı bulursa, LocalStorage'daki token'ı
    // JavaScript ile (document.cookie veya localStorage.getItem) kolayca çalabilir.
    // HttpOnly = true yaptığımızda, JavaScript bu cookie'yi okuyamaz. Sadece tarayıcı 
    // arka planda backend'e istek atarken bu cookie'yi güvenli bir şekilde ekler.
    
    // Neden SameSite = Strict veya Lax?
    // CSRF (Cross-Site Request Forgery) saldırılarını engellemek için. Başka bir siteden 
    // bizim API'mize istek atıldığında tarayıcı bu cookie'yi göndermez.

    @org.springframework.beans.factory.annotation.Value("${app.jwt.cookie-secure:false}")
    private boolean cookieSecure;

    public ResponseCookie createHttpOnlyJwtCookie(String jwtToken) {
        return ResponseCookie.from("route_auth_token", jwtToken)
                .httpOnly(true)
                .secure(cookieSecure) // Local HTTP için false, Production HTTPS için true
                .path("/")
                .maxAge(24 * 60 * 60) // 1 Gün
                .sameSite("Lax") // Local dev ortamında farklı portlar arası (5173 -> 8080) daha uyumlu
                .build();
    }
    
    public ResponseCookie deleteJwtCookie() {
        return ResponseCookie.from("route_auth_token", "")
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(0)
                .build();
    }
}
