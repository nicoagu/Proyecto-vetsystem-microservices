USE db_auth;

-- Contraseñas encriptadas con BCrypt (password: Admin1234!)
-- admin@vetsystem.com → ADMIN
-- vet@vetsystem.com   → VETERINARIO
-- rec@vetsystem.com   → RECEPCIONISTA
-- cliente@gmail.com   → CLIENTE

INSERT INTO users (email, password, role, active) VALUES
('admin@vetsystem.com',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
 'ADMIN', true),
('vet@vetsystem.com',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
 'VETERINARIO', true),
('rec@vetsystem.com',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
 'RECEPCIONISTA', true),
('cliente@gmail.com',
 '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
 'CLIENTE', true)
ON DUPLICATE KEY UPDATE email = email;
