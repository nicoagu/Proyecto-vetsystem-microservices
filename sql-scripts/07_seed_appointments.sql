-- Ejecutar DESPUÉS de que Spring Boot haya creado las tablas
-- y los servicios estén corriendo (para respetar la estructura JPA)

USE db_appointments;

INSERT INTO appointments
  (paciente_id, veterinario_id, cliente_id, fecha_hora, motivo, estado, observaciones)
VALUES
  (1, 2, 4, '2027-02-10 09:00:00', 'Control anual Firulais',    'PENDIENTE',   'Primera cita del año'),
  (2, 2, 4, '2027-02-10 10:00:00', 'Vacunación Michi',          'CONFIRMADA',  'Refuerzo vacuna rabia'),
  (3, 2, 4, '2027-02-11 11:00:00', 'Revisión Rocky post-cirugía','EN_CURSO',   NULL)
ON DUPLICATE KEY UPDATE paciente_id = paciente_id;
