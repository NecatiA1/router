package com.route.service;

import com.route.dto.AuthDtos;
import com.route.entity.User;
import com.route.repository.UserRepository;
import com.route.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Unit Testleri")
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private User existingUser;

    @BeforeEach
    void setUp() {
        existingUser = new User();
        existingUser.setId(1L);
        existingUser.setEmail("mevcut@route.com");
        existingUser.setFirstName("Mevcut");
        existingUser.setLastName("Kullanıcı");
        existingUser.setPasswordHash("$2a$10$hashedpassword");
    }

    @Test
    @DisplayName("Kayıt: E-posta zaten kullanımdaysa exception fırlatmalı")
    void register_withDuplicateEmail_throwsException() {
        when(userRepository.existsByEmail("mevcut@route.com")).thenReturn(true);

        var request = new AuthDtos.RegisterRequest("Ad", "Soyad", "mevcut@route.com", "password123");

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("zaten kayıt");
    }

    @Test
    @DisplayName("Kayıt: Yeni kullanıcıda şifre hash'lenerek kaydedilmeli")
    void register_withValidData_encodesPasswordAndSaves() {
        when(userRepository.existsByEmail("yeni@route.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$encoded");
        when(userRepository.save(any())).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(42L);
            return u;
        });

        var request = new AuthDtos.RegisterRequest("Ahmet", "Yılmaz", "yeni@route.com", "password123");
        var response = authService.register(request);

        assertThat(response.userId()).isEqualTo(42L);
        assertThat(response.email()).isEqualTo("yeni@route.com");
        // Şifrenin encode edildiğini doğrula
        verify(passwordEncoder).encode("password123");
    }

    @Test
    @DisplayName("Login: Yanlış şifrede BadCredentialsException fırlatmalı")
    void login_withWrongPassword_throwsException() {
        when(userRepository.findByEmail("mevcut@route.com")).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("yanlisSifre", existingUser.getPasswordHash())).thenReturn(false);

        var request = new AuthDtos.LoginRequest("mevcut@route.com", "yanlisSifre");

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("Login: Doğru şifrede JWT döndürmeli")
    void login_withCorrectPassword_returnsJwtToken() {
        when(userRepository.findByEmail("mevcut@route.com")).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches("dogruSifre", existingUser.getPasswordHash())).thenReturn(true);
        when(jwtService.generateToken("mevcut@route.com", 1L)).thenReturn("jwt.token.here");

        var request = new AuthDtos.LoginRequest("mevcut@route.com", "dogruSifre");
        String token = authService.login(request);

        assertThat(token).isEqualTo("jwt.token.here");
    }
}
