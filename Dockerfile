# Multi-stage Dockerfile
# Neden multi-stage build?
# Stage 1 (build): Maven + JDK → JAR üretir  (ağır, ~600MB)
# Stage 2 (runtime): Sadece JRE → JAR çalıştırır (hafif, ~180MB)
# Final image'da Maven, kaynak kod veya testler bulunmaz → güvenlik + boyut optimizasyonu.

# ─── Stage 1: Build ───────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app

# Bağımlılık katmanını cache'le (kaynak kod değişmeden tekrar indirilmesin)
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .
RUN chmod +x mvnw
RUN ./mvnw dependency:go-offline -q

# Kaynak kodu kopyala ve JAR üret (testleri atla — Docker içinde DB olmadığından)
COPY src ./src
RUN ./mvnw package -DskipTests -q

# ─── Stage 2: Runtime ─────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app

# Güvenlik: root yerine ayrı kullanıcı ile çalıştır
RUN addgroup -S routeapp && adduser -S routeapp -G routeapp
USER routeapp

# JAR'ı kopyala
COPY --from=build /app/target/*.jar app.jar

# Sağlık kontrolü endpoint'i (docker-compose'un beklediği)
HEALTHCHECK --interval=30s --timeout=10s --retries=3 \
  CMD wget -q --spider http://localhost:8080/actuator/health || exit 1

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=docker", "app.jar"]
