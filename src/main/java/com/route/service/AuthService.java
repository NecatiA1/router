package com.route.service;

import com.route.dto.AuthDtos;
import com.route.dto.AvatarUpdateRequest;
import com.route.entity.User;
import com.route.repository.UserRepository;
import com.route.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /**
     * Yeni kullanıcı kaydı.
     * Şifre BCrypt ile hash'lenerek saklanır. Düz metin asla DB'ye gitmez.
     */
    @Transactional
    public AuthDtos.AuthResponse register(AuthDtos.RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Bu e-posta adresiyle zaten kayıt olunmuş.");
        }

        User user = new User();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        User saved = userRepository.save(user);
        return new AuthDtos.AuthResponse(saved.getId(), saved.getEmail(), saved.getFirstName());
    }

    /**
     * Login: e-posta ve şifreyi kontrol et, geçerliyse JWT üret.
     */
    public String login(AuthDtos.LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new UsernameNotFoundException("Kullanıcı bulunamadı."));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Geçersiz şifre.");
        }

        return jwtService.generateToken(user.getEmail(), user.getId());
    }

    /**
     * Avatar istatistiklerini güncelle.
     */
    @Transactional
    public void updateAvatar(Long userId, AvatarUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("Kullanıcı bulunamadı."));
        user.setAvatarStats(request.toAvatarStats());
        userRepository.save(user);
    }
}
