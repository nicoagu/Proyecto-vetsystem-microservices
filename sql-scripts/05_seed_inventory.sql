USE db_inventory;

INSERT INTO medicamentos (nombre, descripcion, principio_activo, laboratorio, stock_actual, stock_minimo, precio_unitario, unidad_medida, fecha_vencimiento, activo) VALUES
('Amoxicilina 500mg', 'Antibiótico de amplio espectro', 'Amoxicilina', 'Bayer', 50, 10, 1500.00, 'comprimido', '2026-12-31', true),
('Meloxicam 1mg/ml',  'Antiinflamatorio para dolor articular', 'Meloxicam', 'Boehringer', 30, 5, 3200.00, 'frasco 10ml', '2026-06-30', true),
('Ivermectina 1%',    'Antiparasitario externo e interno', 'Ivermectina', 'MSD', 8, 10, 2800.00, 'ampolla', '2025-12-31', true),
('Tramadol 50mg',     'Analgésico opioide', 'Tramadol HCl', 'Pfizer', 20, 5, 890.00, 'comprimido', '2027-01-01', true),
('Suero Fisiológico', 'Solución NaCl 0.9%', 'Cloruro de Sodio', 'Laboratorio Chile', 100, 20, 450.00, 'bolsa 500ml', '2027-06-30', true)
ON DUPLICATE KEY UPDATE nombre = nombre;
