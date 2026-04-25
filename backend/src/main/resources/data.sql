-- =============================================================
-- SEED DATA - Endast för utvecklingsmiljö
-- Lösenord: password123 (BCrypt-hashat)
-- =============================================================

-- Users
INSERT IGNORE INTO users (username, email, password, role, created_at) VALUES
    ('admin', 'admin@carmarket.se', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ADMIN', NOW()),
    ('johndoe', 'johndoe@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'USER', NOW());

-- Cars
INSERT IGNORE INTO cars (brand, model, car_year, mileage, fuel_type, gearbox, color) VALUES
    ('Volvo', 'V60', 2021, 32000, 'DIESEL', 'AUTOMAT', 'Svart'),
    ('Toyota', 'Corolla', 2020, 45000, 'HYBRID', 'AUTOMAT', 'Vit'),
    ('BMW', '320i', 2019, 61000, 'BENSIN', 'AUTOMAT', 'Grå'),
    ('Ford', 'Focus', 2018, 78000, 'BENSIN', 'MANUELL', 'Röd'),
    ('Tesla', 'Model 3', 2022, 18000, 'EL', 'AUTOMAT', 'Vit'),
    ('Volkswagen', 'Golf', 2020, 54000, 'BENSIN', 'MANUELL', 'Blå'),
    ('Audi', 'A4', 2021, 29000, 'DIESEL', 'AUTOMAT', 'Silver'),
    ('Kia', 'Sportage', 2022, 21000, 'HYBRID', 'AUTOMAT', 'Grön'),
    ('Mercedes', 'C220', 2019, 67000, 'DIESEL', 'AUTOMAT', 'Svart'),
    ('Skoda', 'Octavia', 2020, 48000, 'BENSIN', 'MANUELL', 'Grå');

-- Listings (car_id matchar ordningen ovan, user_id 1 = admin, 2 = johndoe)
INSERT IGNORE INTO listings (title, description, price, status, created_at, updated_at, user_id, car_id) VALUES
    ('Volvo V60 – välskött familjebil', 'En pålitlig och välskött Volvo V60 med full servicehistorik. Perfekt för familjen.', 289000, 'ACTIVE', NOW(), NOW(), 1, 1),
    ('Toyota Corolla Hybrid – låg förbrukning', 'Sparsam hybridbil i utmärkt skick. Låg bränsleförbrukning och skatteförmån.', 219000, 'ACTIVE', NOW(), NOW(), 2, 2),
    ('BMW 320i – sportig och elegant', 'Sportpaket, läderklädsel och panoramatak. Nyservad och besiktigad.', 245000, 'ACTIVE', NOW(), NOW(), 1, 3),
    ('Ford Focus – prisvärd vardagsbil', 'Pålitlig och ekonomisk bil. Bra skick för årsmodellen. Ny däck.', 89000, 'ACTIVE', NOW(), NOW(), 2, 4),
    ('Tesla Model 3 – elbil med lång räckvidd', 'Nästan ny Tesla med 580 km räckvidd. Autopilot ingår. Laddkabel medföljer.', 389000, 'ACTIVE', NOW(), NOW(), 1, 5),
    ('VW Golf – klassiker i fint skick', 'Populär Golf med manuell låda. Ekonomisk och lättkörd. Nybesiktigad.', 139000, 'ACTIVE', NOW(), NOW(), 2, 6),
    ('Audi A4 – premium till bra pris', 'Fullt utrustad A4 med adaptiv farthållare, B&O-ljud och Matrix-ljus.', 319000, 'ACTIVE', NOW(), NOW(), 1, 7),
    ('Kia Sportage Hybrid – modern SUV', 'Rymlig SUV med hybridmotor. Garantin gäller till 2029. Nära ny.', 349000, 'ACTIVE', NOW(), NOW(), 2, 8),
    ('Mercedes C220 – lyxig dieselbil', 'Välutrustad Mercedes med massage-säten och head-up display. Låg förbrukning.', 275000, 'ACTIVE', NOW(), NOW(), 1, 9),
    ('Skoda Octavia – stor och praktisk', 'Stor kombi med generöst bagageutrymme. Perfekt för den som kör mycket.', 149000, 'ACTIVE', NOW(), NOW(), 2, 10);
