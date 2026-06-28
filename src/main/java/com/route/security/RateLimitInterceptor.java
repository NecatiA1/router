package com.route.security;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    // Neden Rate Limiting (Hız Sınırlandırması) yapıyoruz?
    // Uygulamanın API uçları AI modellerini tetiklediği için son derece pahalıdır.
    // Kötü niyetli biri veya bir bot, saniyede 100 kere rota yenileme butonuna basarak 
    // sistemimizi DDoS saldırısına maruz bırakabilir ve API faturamızı kabartabilir.
    // Bucket4j kütüphanesi kullanarak her kullanıcının IP adresine veya UserID'sine göre 
    // "Dakikada maksimum 5 yapay zeka isteği" gibi kotalar koyuyoruz.

    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();

    private Bucket createNewBucket() {
        // Örnek: Dakikada maksimum 5 istek (Token-bucket algoritması)
        Refill refill = Refill.greedy(5, Duration.ofMinutes(1));
        Bandwidth limit = Bandwidth.classic(5, refill);
        return Bucket.builder().addLimit(limit).build();
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        
        // Sadece AI çağrısı yapan endpoint'leri limitle (Örn: /api/routes/generate)
        if (request.getRequestURI().startsWith("/api/routes")) {
            String ip = request.getRemoteAddr();
            Bucket bucket = cache.computeIfAbsent(ip, k -> createNewBucket());

            if (bucket.tryConsume(1)) {
                return true; // Kotası var, isteği geçir
            } else {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value()); // 429 Too Many Requests
                response.getWriter().write("AI Rota olusturma limitinizi astiniz. Lutfen biraz bekleyin.");
                return false; // İsteği reddet
            }
        }
        return true;
    }
}
