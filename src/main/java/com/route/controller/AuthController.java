package com.route.controller;

import com.route.dto.AuthDtos;
import com.route.dto.AvatarUpdateRequest;
import com.route.repository.UserRepository;
import com.route.security.JwtCookieService;
import com.route.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Kayıt, giriş ve avatar yönetimi")
public class AuthController {

    private final AuthService authService;
    private final JwtCookieService jwtCookieService;
    private final UserRepository userRepository;

    public AuthController(AuthService authService,
                          JwtCookieService jwtCookieService,
                          UserRepository userRepository) {
        this.authService = authService;
        this.jwtCookieService = jwtCookieService;
        this.userRepository = userRepository;
    }

    @Operation(summary = "Yeni kullanıcı kaydı")
    @PostMapping("/register")
    public ResponseEntity<AuthDtos.AuthResponse> register(
            @Valid @RequestBody AuthDtos.RegisterRequest request) {

        AuthDtos.AuthResponse response = authService.register(request);

        // Register sonrası otomatik login — token üret ve cookie set et
        String token = authService.login(
            new AuthDtos.LoginRequest(request.email(), request.password())
        );
        var cookie = jwtCookieService.createHttpOnlyJwtCookie(token);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(response);
    }

    @Operation(summary = "Kullanıcı girişi — JWT cookie döner")
    @PostMapping("/login")
    public ResponseEntity<AuthDtos.AuthResponse> login(
            @Valid @RequestBody AuthDtos.LoginRequest request) {

        String token = authService.login(request);
        var cookie = jwtCookieService.createHttpOnlyJwtCookie(token);

        var user = userRepository.findByEmail(request.email()).orElseThrow();
        AuthDtos.AuthResponse body = new AuthDtos.AuthResponse(
                user.getId(), user.getEmail(), user.getFirstName());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(body);
    }

    @Operation(summary = "Çıkış — cookie'yi temizler")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        var deleteCookie = jwtCookieService.deleteJwtCookie();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, deleteCookie.toString())
                .build();
    }

    @Operation(summary = "Avatar istatistiklerini güncelle (Stamina, Pace, Traits)")
    @PutMapping("/avatar")
    public ResponseEntity<String> updateAvatar(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AvatarUpdateRequest request) {

        var user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        authService.updateAvatar(user.getId(), request);
        return ResponseEntity.ok("Avatar başarıyla güncellendi.");
    }
}
