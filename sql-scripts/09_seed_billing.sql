USE db_billing;

-- Factura de consulta para Firulais
INSERT INTO facturas
  (numero_factura, cliente_id, cita_id, fecha_emision, estado, subtotal, iva, total)
VALUES
  ('FAC-00001', 4, 1, NOW(), 'PENDIENTE', 40500.00, 7695.00, 48195.00)
ON DUPLICATE KEY UPDATE numero_factura = numero_factura;

INSERT INTO factura_items
  (factura_id, descripcion, cantidad, precio_unitario, subtotal, tipo)
VALUES
  (1, 'Consulta General', 1, 25000.00, 25000.00, 'CONSULTA'),
  (1, 'Amoxicilina 500mg', 10, 1500.00, 15000.00, 'MEDICAMENTO')
ON DUPLICATE KEY UPDATE descripcion = descripcion;
