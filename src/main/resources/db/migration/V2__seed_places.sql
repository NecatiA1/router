-- V2: Gerçek mekan seed verisi (İstanbul odaklı başlangıç)
-- Neden seed? 3D haritada en az 1 pin görmek için veritabanında gerçek
-- koordinat verisi bulunması şarttır. ST_MakePoint(boylam, enlem) ile
-- PostGIS Point objesi oluşturuyoruz. SRID 4326 = GPS standardı.

INSERT INTO places (name, description, country, city, category, location)
VALUES
-- === İSTANBUL — SANAT ===
('Karaköy Galata Kulesi Arka Sokakları',
 'Turistlerin asla inmediği, lokal sanatçıların atölyelerle doldurduğu taş döşemeli sokaklar.',
 'Türkiye', 'İstanbul', 'Sanat',
 ST_SetSRID(ST_MakePoint(28.9741, 41.0260), 4326)),

('Akaretler Sıraevleri Kültür Koridoru',
 'Beşiktaş''ta restorasyon görmüş 19. yüzyıl sıra evlerinde küçük galerilerin oluşturduğu lokal sanat yolu.',
 'Türkiye', 'İstanbul', 'Sanat',
 ST_SetSRID(ST_MakePoint(29.0058, 41.0430), 4326)),

('Bomonti Bira Fabrikası Dönüşüm Alanı',
 'Şişli''nin eski fabrikasından dönüşen, deneysel sergiler ve underground etkinliklere ev sahipliği yapan alan.',
 'Türkiye', 'İstanbul', 'Sanat',
 ST_SetSRID(ST_MakePoint(28.9870, 41.0597), 4326)),

-- === İSTANBUL — LEZZET ===
('Çengelköy Çay Bahçesi',
 'Boğaz''a nazır, yalnızca mahalle halkının bildiği; simit, peynir ve çayın mükemmel buluştuğu tenha bahçe.',
 'Türkiye', 'İstanbul', 'Lezzet',
 ST_SetSRID(ST_MakePoint(29.0630, 41.0630), 4326)),

('Tarihi Kapalıçarşı Arkatları',
 'Kapalıçarşı''nın turist güzergahlarından uzak, 1461''den beri aynı tarifte kahve serveden lokal dükkânlar.',
 'Türkiye', 'İstanbul', 'Lezzet',
 ST_SetSRID(ST_MakePoint(28.9663, 41.0105), 4326)),

('Moda Rıhtım Balıkçıları',
 'Kadıköy Moda sahilinde sabah erken saatte tezgah kuran lokal balıkçıların taze ürünleri.',
 'Türkiye', 'İstanbul', 'Lezzet',
 ST_SetSRID(ST_MakePoint(29.0288, 40.9826), 4326)),

-- === İSTANBUL — DİNLENME / MANZARA ===
('Yıldız Parkı Gizli Köşkü',
 'Beşiktaş''taki Yıldız Parkı''nın içinde, haritada görünmeyen ve şehrin gürültüsünden korunaklı küçük köşk.',
 'Türkiye', 'İstanbul', 'Dinlenme',
 ST_SetSRID(ST_MakePoint(29.0150, 41.0492), 4326)),

('Büyükada Bisikletsiz Yollar',
 'Motorlu araçların yasak olduğu Prinkipo adasında lokal rehberlerin tanıttığı sakin koşu ve yürüyüş parkurları.',
 'Türkiye', 'İstanbul', 'Dinlenme',
 ST_SetSRID(ST_MakePoint(29.1231, 40.8762), 4326)),

-- === ROMA — SANAT ===
('Pigneto Sokak Sanatı Mahallesi',
 'Trastevere''nin gölgesinde kalan, roman yönetmenlerin ilham aldığı ve sokak sanatçılarının kapladığı özgün mahalle.',
 'İtalya', 'Roma', 'Sanat',
 ST_SetSRID(ST_MakePoint(12.5460, 41.8840), 4326)),

('Testaccio Pazar Sonrası Sanat Alanları',
 'Roma''nın eski mezbaha bölgesinde dönüşüm gösteren, emerging sanatçıların atölye galerileri.',
 'İtalya', 'Roma', 'Sanat',
 ST_SetSRID(ST_MakePoint(12.4760, 41.8778), 4326)),

-- === ROMA — LEZZET ===
('Campo de'' Fiori Sabah Pazarı',
 'Turistlerin öğleden önce gelmediği; lokal üreticilerin taze peynir, salam ve mevsim sebzelerini sattığı sabah pazarı.',
 'İtalya', 'Roma', 'Lezzet',
 ST_SetSRID(ST_MakePoint(12.4722, 41.8956), 4326)),

('Trastevere Gizli Osteria',
 'Trastevere''nin dar sokaklarında, menüsü olmayan ve sadece lokal müdavimlerinin gittiği ev yemeği restoranı.',
 'İtalya', 'Roma', 'Lezzet',
 ST_SetSRID(ST_MakePoint(12.4697, 41.8895), 4326));
