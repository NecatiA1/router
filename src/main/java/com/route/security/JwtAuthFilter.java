package com.route.security;

import com.route.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * Her HTTP isteğinde bir kez çalışan JWT doğrulama filtresi.
 *
 * Neden OncePerRequestFilter?
 * Servlet'ler bazı durumlarda filter'ı birden fazla çalıştırabilir.
 * OncePerRequestFilter bunu garanti altına alır.
 *
 * Neden Cookie'den okuyoruz, Authorization header'dan değil?
 * HttpOnly cookie, JavaScript tarafından okunamaz. Yani XSS saldırısında
 * saldırgan token'a ulaşamaz. Header'dan taşımak ise bunu imkânsız kılar.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // Cookie'den JWT'yi çıkar
        String token = extractTokenFromCookie(request);

        if (token != null && jwtService.isTokenValid(token)) {
            String email = jwtService.extractEmail(token);

            // Kullanıcı var mı kontrol et, SecurityContext'e yerleştir
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                boolean userExists = userRepository.existsByEmail(email);

                if (userExists) {
                    UserDetails userDetails = User.withUsername(email)
                            .password("") // Şifre burada gerekmez, token zaten doğrulandı
                            .authorities(Collections.emptyList())
                            .build();

                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails, null, userDetails.getAuthorities());

                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private String extractTokenFromCookie(HttpServletRequest request) {
        if (request.getCookies() == null) return null;

        for (Cookie cookie : request.getCookies()) {
            if ("route_auth_token".equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }
}
