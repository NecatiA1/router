package com.route.service;

import com.route.repository.UserRepository;
import org.springframework.stereotype.Service;

/**
 * Kullanıcıya özel iş kuralları buraya gelir.
 * Kayıt ve giriş işlemleri AuthService'e taşındı.
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }
}