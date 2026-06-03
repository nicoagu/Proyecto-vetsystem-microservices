USE db_records;

INSERT INTO medical_records
  (paciente_id, veterinario_id, cita_id, sintomas, diagnostico, tratamiento,
   temperatura_celsius, peso_kg, fecha_consulta, tipo_consulta)
VALUES
  (1, 2, 1,
   'Decaimiento, falta de apetito, temperatura elevada',
   'Infección bacteriana leve en vías respiratorias',
   'Amoxicilina 500mg cada 8 horas por 7 días. Reposo y hidratación.',
   39.2, 28.0, NOW(), 'CONSULTA_GENERAL'),

  (2, 2, 2,
   'Revisión de rutina, sin síntomas',
   'Animal sano. Vacunación al día.',
   'Vacuna antirrábica aplicada. Control en 1 año.',
   38.5, 3.3, NOW(), 'VACUNACION')
ON DUPLICATE KEY UPDATE paciente_id = paciente_id;
