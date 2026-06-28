package com.route;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RouteApplication {

    public static void main(String[] args) {
        // Varsayılan profil: local (IDE'den çalıştırıldığında application-local.yaml yüklenir)
        // Docker'da SPRING_PROFILES_ACTIVE=docker env variable docker-compose.yml'den gelir
        System.setProperty("spring.profiles.default", "local");
        SpringApplication.run(RouteApplication.class, args);
    }
}
