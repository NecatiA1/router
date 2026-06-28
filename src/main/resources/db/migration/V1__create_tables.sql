-- V1: PostGIS aktifleştirme ve tablo şeması
-- Neden Flyway? ddl-auto=update şemayı otomatik oluşturur ama PostGIS
-- extension'ını aktif edemez. Flyway, veritabanı değişikliklerini sürümlü
-- SQL dosyaları ile tam kontrol altında yönetmemizi sağlar.

-- 1. PostGIS eklentisini aktif et (geometry tipi için şart)
CREATE EXTENSION IF NOT EXISTS postgis;

-- 2. users tablosu
CREATE TABLE IF NOT EXISTS users (
    id            BIGSERIAL PRIMARY KEY,
    first_name    VARCHAR(100) NOT NULL,
    last_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    avatar_stats  JSONB,
    created_at    TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 3. places tablosu
-- geometry(Point,4326): WGS84 koordinat sistemi (GPS standartı)
CREATE TABLE IF NOT EXISTS places (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    country     VARCHAR(100),
    city        VARCHAR(100),
    category    VARCHAR(100),
    -- Neden geometry(Point,4326)?
    -- Double lat/lng yerine PostGIS native tipi kullanmak ST_DWithin, ST_Distance
    -- gibi spatial fonksiyonların index desteğiyle çalışmasını sağlar.
    location    geometry(Point, 4326) NOT NULL
);

-- 4. Spatial Index: "500m yakınındaki mekanlar" sorgularını hızlandırır
-- Bu index olmadan her sorgu tüm tabloyu tarar (Full Table Scan → yavaş).
-- Bu index ile sadece ilgili koordinat bloğuna bakar (Index Scan → hızlı).
CREATE INDEX IF NOT EXISTS idx_places_location ON places USING GIST (location);

-- 5. routes tablosu
CREATE TABLE IF NOT EXISTS routes (
    id         BIGSERIAL PRIMARY KEY,
    route_name VARCHAR(255) NOT NULL,
    theme      VARCHAR(100),
    focus      VARCHAR(100),
    city       VARCHAR(100),
    user_id    BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- 6. route_places: Rota ↔ Mekan çoka-çok ilişki tablosu
CREATE TABLE IF NOT EXISTS route_places (
    id          BIGSERIAL PRIMARY KEY,
    route_id    BIGINT  NOT NULL REFERENCES routes(id)  ON DELETE CASCADE,
    place_id    BIGINT  NOT NULL REFERENCES places(id)  ON DELETE CASCADE,
    visit_order INTEGER NOT NULL
);
