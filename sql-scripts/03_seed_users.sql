USE db_users;

INSERT INTO user_profiles (auth_user_id, nombres, apellidos, telefono, direccion, role, especialidad) VALUES
(1, 'Carlos', 'Administrador', '912345678', 'Av. Principal 123', 'ADMIN', NULL),
(2, 'Dra. María', 'González', '923456789', 'Calle Veterinaria 456', 'VETERINARIO', 'Cirugía y Medicina Interna'),
(3, 'Ana', 'Recepción', '934567890', 'Calle Central 789', 'RECEPCIONISTA', NULL),
(4, 'Juan', 'Pérez', '945678901', 'Pasaje Los Pinos 12', 'CLIENTE', NULL)
ON DUPLICATE KEY UPDATE auth_user_id = auth_user_id;
