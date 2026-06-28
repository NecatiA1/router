package com.route.security;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.time.Duration;

import static org.assertj.core.api.Assertions.*;

/**
 * RateLimitInterceptor Unit Testi.
 *
 * Neden MockHttpServletRequest?
 * Gerçek HTTP isteği olmadan Spring'in MockMvc'sini kullanmadan,
 * sadece interceptor mantığını test ediyoruz.
 * Bu şekilde test son derece hızlı ve izole çalışır.
 */
@DisplayName("RateLimitInterceptor Unit Testleri")
class RateLimitInterceptorTest {

    private RateLimitInterceptor interceptor;

    @BeforeEach
    void setUp() {
        interceptor = new RateLimitInterceptor();
    }

    @Test
    @DisplayName("İlk 5 istek geçmeli (limit = 5/dk)")
    void first5Requests_shouldPass() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("10.0.0.1");
        request.setRequestURI("/api/routes/generate");

        MockHttpServletResponse response = new MockHttpServletResponse();

        // İlk 5 istek geçmeli
        for (int i = 0; i < 5; i++) {
            boolean result = interceptor.preHandle(request, response, new Object());
            assertThat(result)
                .as("İstek #%d geçmeli", i + 1)
                .isTrue();
        }
    }

    @Test
    @DisplayName("6. istek reddedilmeli ve 429 dönmeli")
    void sixthRequest_shouldBeRejectedWith429() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("10.0.0.2"); // Farklı IP (diğer test bucket'ından izole)
        request.setRequestURI("/api/routes/generate");

        MockHttpServletResponse response = new MockHttpServletResponse();

        // İlk 5 tüket
        for (int i = 0; i < 5; i++) {
            interceptor.preHandle(request, response, new Object());
        }

        // 6. istek reddedilmeli
        boolean result = interceptor.preHandle(request, response, new Object());
        assertThat(result).isFalse();
        assertThat(response.getStatus()).isEqualTo(429);
    }

    @Test
    @DisplayName("/api/places gibi korumasız endpoint'ler her zaman geçmeli")
    void nonRouteEndpoint_shouldAlwaysPass() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("10.0.0.3");
        request.setRequestURI("/api/places"); // Rate limit uygulanmaz

        MockHttpServletResponse response = new MockHttpServletResponse();

        // 100 istek bile geçmeli
        for (int i = 0; i < 100; i++) {
            boolean result = interceptor.preHandle(request, response, new Object());
            assertThat(result).isTrue();
        }
    }

    @Test
    @DisplayName("Farklı IP'ler birbirinin limitini etkilememeli")
    void differentIps_shouldHaveSeparateBuckets() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        // IP A'nın 5 hakkını tüket
        MockHttpServletRequest requestA = new MockHttpServletRequest();
        requestA.setRemoteAddr("192.168.1.1");
        requestA.setRequestURI("/api/routes/generate");
        for (int i = 0; i < 5; i++) interceptor.preHandle(requestA, response, new Object());

        // IP A reddedilmeli
        assertThat(interceptor.preHandle(requestA, response, new Object())).isFalse();

        // IP B hala geçebilmeli (farklı bucket)
        MockHttpServletRequest requestB = new MockHttpServletRequest();
        requestB.setRemoteAddr("192.168.1.2");
        requestB.setRequestURI("/api/routes/generate");
        assertThat(interceptor.preHandle(requestB, response, new Object())).isTrue();
    }
}
