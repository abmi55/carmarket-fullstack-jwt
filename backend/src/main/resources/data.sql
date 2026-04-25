-- Seed data for local development
-- Password for all seeded users: password123 (BCrypt hash)

INSERT IGNORE INTO users (username, email, password, role, created_at) VALUES
    ('admin', 'admin@carmarket.se', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ADMIN', NOW()),
    ('johndoe', 'johndoe@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'USER', NOW());

INSERT IGNORE INTO cars (brand, model, car_year, mileage, registration_number, fuel_type, gearbox, color) VALUES
    ('Volvo', 'V60', 2021, 32000, 'AAA 001', 'DIESEL', 'AUTOMAT', 'Black'),
    ('Toyota', 'Corolla', 2020, 45000, 'AAA 002', 'HYBRID', 'AUTOMAT', 'White'),
    ('BMW', '320i', 2019, 61000, 'AAA 003', 'BENSIN', 'AUTOMAT', 'Gray'),
    ('Ford', 'Focus', 2018, 78000, 'AAA 004', 'BENSIN', 'MANUELL', 'Red'),
    ('Tesla', 'Model 3', 2022, 18000, 'AAA 005', 'EL', 'AUTOMAT', 'White'),
    ('Volkswagen', 'Golf', 2020, 54000, 'AAA 006', 'BENSIN', 'MANUELL', 'Blue'),
    ('Audi', 'A4', 2021, 29000, 'AAA 007', 'DIESEL', 'AUTOMAT', 'Silver'),
    ('Kia', 'Sportage', 2022, 21000, 'AAA 008', 'HYBRID', 'AUTOMAT', 'Green'),
    ('Mercedes', 'C220', 2019, 67000, 'AAA 009', 'DIESEL', 'AUTOMAT', 'Black'),
    ('Skoda', 'Octavia', 2020, 48000, 'AAA 010', 'BENSIN', 'MANUELL', 'Gray');

INSERT IGNORE INTO listings (title, description, price, status, created_at, updated_at, user_id, car_id) VALUES
    ('Volvo V60 family car', 'Reliable Volvo V60 with complete service history.', 289000, 'ACTIVE', NOW(), NOW(), 1, 1),
    ('Toyota Corolla Hybrid', 'Low consumption hybrid in good condition.', 219000, 'ACTIVE', NOW(), NOW(), 2, 2),
    ('BMW 320i sport', 'Sport package, leather interior and panoramic roof.', 245000, 'ACTIVE', NOW(), NOW(), 1, 3),
    ('Ford Focus value car', 'Reliable and economical commuter car.', 89000, 'ACTIVE', NOW(), NOW(), 2, 4),
    ('Tesla Model 3 long range', 'Near-new Tesla with long range and autopilot.', 389000, 'ACTIVE', NOW(), NOW(), 1, 5),
    ('VW Golf classic', 'Popular Golf with manual gearbox and low running cost.', 139000, 'ACTIVE', NOW(), NOW(), 2, 6),
    ('Audi A4 premium', 'Well equipped A4 with adaptive cruise and premium audio.', 319000, 'ACTIVE', NOW(), NOW(), 1, 7),
    ('Kia Sportage Hybrid SUV', 'Spacious hybrid SUV, almost new.', 349000, 'ACTIVE', NOW(), NOW(), 2, 8),
    ('Mercedes C220 luxury diesel', 'Well equipped diesel sedan with comfort features.', 275000, 'ACTIVE', NOW(), NOW(), 1, 9),
    ('Skoda Octavia practical wagon', 'Large wagon with generous cargo space.', 149000, 'ACTIVE', NOW(), NOW(), 2, 10);
