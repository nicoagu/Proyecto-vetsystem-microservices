USE db_patients;

INSERT INTO patients (nombre, especie, raza, sexo, fecha_nacimiento, peso_kg, color_pelaje, propietario_id, activo) VALUES
('Firulais', 'perro', 'Labrador', 'MACHO', '2020-03-15', 28.5, 'Amarillo', 4, true),
('Michi',    'gato',  'Siamés',   'HEMBRA', '2021-07-20', 3.2,  'Blanco y gris', 4, true),
('Rocky',    'perro', 'Bulldog',  'MACHO', '2019-11-05', 22.0, 'Café', 4, true)
ON DUPLICATE KEY UPDATE nombre = nombre;
