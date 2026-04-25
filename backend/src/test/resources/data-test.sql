-- H2 test seed data used by application-test profile

INSERT INTO users (username, email, password, role, created_at) VALUES
    ('admin', 'admin@carmarket.se', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ADMIN', CURRENT_TIMESTAMP),
    ('johndoe', 'johndoe@example.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'USER', CURRENT_TIMESTAMP);

INSERT INTO cars (brand, model, car_year, mileage, registration_number, fuel_type, gearbox, color) VALUES
    ('Volvo', 'V60', 2021, 32000, 'AAA 101', 'DIESEL', 'AUTOMAT', 'Black'),
    ('Toyota', 'Corolla', 2020, 45000, 'AAA 102', 'HYBRID', 'AUTOMAT', 'White');

INSERT INTO listings (title, description, price, status, created_at, updated_at, user_id, car_id) VALUES
    ('Volvo V60 familjebil', 'Valskott Volvo med servicehistorik.', 289000, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1, 1),
    ('Toyota Corolla Hybrid', 'Sparsam hybrid i bra skick.', 219000, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 2, 2);
