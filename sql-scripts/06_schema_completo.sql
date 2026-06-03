-- ============================================================
-- VetSystem — Esquema completo con todas las tablas
-- Ejecutar después de que Spring Boot cree las tablas
-- para agregar comentarios y constraints adicionales
-- ============================================================

-- ============================================================
-- db_auth
-- ============================================================
USE db_auth;
ALTER TABLE users
  MODIFY COLUMN email VARCHAR(150) NOT NULL COMMENT 'Email único del usuario',
  MODIFY COLUMN password VARCHAR(255) NOT NULL COMMENT 'Contraseña encriptada BCrypt',
  MODIFY COLUMN role ENUM('ADMIN','VETERINARIO','RECEPCIONISTA','CLIENTE') NOT NULL COMMENT 'Rol del sistema',
  MODIFY COLUMN active TINYINT(1) NOT NULL DEFAULT 1 COMMENT 'Estado activo/inactivo';

-- ============================================================
-- db_users
-- ============================================================
USE db_users;
ALTER TABLE user_profiles
  MODIFY COLUMN auth_user_id BIGINT NOT NULL COMMENT 'Referencia al ID en db_auth.users',
  MODIFY COLUMN nombres VARCHAR(100) NOT NULL,
  MODIFY COLUMN apellidos VARCHAR(100) NOT NULL,
  MODIFY COLUMN telefono VARCHAR(20) COMMENT 'Formato: solo dígitos 8-12',
  MODIFY COLUMN role ENUM('ADMIN','VETERINARIO','RECEPCIONISTA','CLIENTE') NOT NULL,
  MODIFY COLUMN especialidad VARCHAR(200) COMMENT 'Solo aplica para rol VETERINARIO';

-- ============================================================
-- db_patients
-- ============================================================
USE db_patients;
ALTER TABLE patients
  MODIFY COLUMN nombre VARCHAR(100) NOT NULL,
  MODIFY COLUMN especie VARCHAR(50) NOT NULL COMMENT 'perro, gato, conejo, ave, reptil, etc.',
  MODIFY COLUMN sexo ENUM('MACHO','HEMBRA'),
  MODIFY COLUMN peso_kg DECIMAL(6,2) COMMENT 'Peso en kilogramos',
  MODIFY COLUMN propietario_id BIGINT NOT NULL COMMENT 'Referencia a db_users.user_profiles.id',
  MODIFY COLUMN activo TINYINT(1) NOT NULL DEFAULT 1 COMMENT 'Soft delete';

-- ============================================================
-- db_appointments
-- ============================================================
USE db_appointments;
ALTER TABLE appointments
  MODIFY COLUMN paciente_id BIGINT NOT NULL COMMENT 'Referencia a db_patients.patients.id',
  MODIFY COLUMN veterinario_id BIGINT NOT NULL COMMENT 'Referencia a db_users.user_profiles.id (rol=VETERINARIO)',
  MODIFY COLUMN cliente_id BIGINT NOT NULL COMMENT 'Referencia a db_users.user_profiles.id (rol=CLIENTE)',
  MODIFY COLUMN fecha_hora DATETIME NOT NULL COMMENT 'Fecha y hora de la cita',
  MODIFY COLUMN motivo VARCHAR(500) NOT NULL,
  MODIFY COLUMN estado ENUM('PENDIENTE','CONFIRMADA','EN_CURSO','COMPLETADA','CANCELADA') NOT NULL DEFAULT 'PENDIENTE';

-- ============================================================
-- db_records
-- ============================================================
USE db_records;
ALTER TABLE medical_records
  MODIFY COLUMN paciente_id BIGINT NOT NULL COMMENT 'Referencia a db_patients.patients.id',
  MODIFY COLUMN veterinario_id BIGINT NOT NULL COMMENT 'Referencia a db_users.user_profiles.id',
  MODIFY COLUMN cita_id BIGINT COMMENT 'Referencia a db_appointments.appointments.id (opcional)',
  MODIFY COLUMN sintomas TEXT NOT NULL,
  MODIFY COLUMN diagnostico TEXT NOT NULL,
  MODIFY COLUMN temperatura_celsius DECIMAL(4,1) COMMENT 'Rango normal animal: 37.5-39.5',
  MODIFY COLUMN tipo_consulta ENUM('CONSULTA_GENERAL','URGENCIA','CONTROL','CIRUGIA','VACUNACION');

-- ============================================================
-- db_prescriptions
-- ============================================================
USE db_prescriptions;
ALTER TABLE prescriptions
  MODIFY COLUMN paciente_id BIGINT NOT NULL COMMENT 'Referencia a db_patients.patients.id',
  MODIFY COLUMN veterinario_id BIGINT NOT NULL COMMENT 'Referencia a db_users.user_profiles.id',
  MODIFY COLUMN estado ENUM('ACTIVA','DISPENSADA','VENCIDA','CANCELADA') NOT NULL DEFAULT 'ACTIVA';

ALTER TABLE prescription_items
  MODIFY COLUMN medicamento_id BIGINT NOT NULL COMMENT 'Referencia a db_inventory.medicamentos.id',
  MODIFY COLUMN cantidad INT NOT NULL COMMENT 'Cantidad a dispensar',
  MODIFY COLUMN dosis VARCHAR(200) NOT NULL COMMENT 'Ej: 1 tableta cada 8 horas con comida';

-- ============================================================
-- db_inventory
-- ============================================================
USE db_inventory;
ALTER TABLE medicamentos
  MODIFY COLUMN nombre VARCHAR(200) NOT NULL,
  MODIFY COLUMN principio_activo VARCHAR(200) NOT NULL,
  MODIFY COLUMN stock_actual INT NOT NULL DEFAULT 0 COMMENT 'Stock disponible actual',
  MODIFY COLUMN stock_minimo INT NOT NULL DEFAULT 5 COMMENT 'Alerta cuando stock_actual <= stock_minimo',
  MODIFY COLUMN precio_unitario DECIMAL(10,2) COMMENT 'Precio por unidad de medida',
  MODIFY COLUMN activo TINYINT(1) NOT NULL DEFAULT 1 COMMENT 'Soft delete';

-- ============================================================
-- db_billing
-- ============================================================
USE db_billing;
ALTER TABLE facturas
  MODIFY COLUMN numero_factura VARCHAR(20) NOT NULL COMMENT 'Formato: FAC-00001',
  MODIFY COLUMN cliente_id BIGINT NOT NULL COMMENT 'Referencia a db_users.user_profiles.id',
  MODIFY COLUMN cita_id BIGINT COMMENT 'Referencia a db_appointments.appointments.id',
  MODIFY COLUMN estado ENUM('PENDIENTE','PAGADA','ANULADA') NOT NULL DEFAULT 'PENDIENTE',
  MODIFY COLUMN metodo_pago ENUM('EFECTIVO','TARJETA','TRANSFERENCIA'),
  MODIFY COLUMN subtotal DECIMAL(12,2) NOT NULL DEFAULT 0,
  MODIFY COLUMN iva DECIMAL(12,2) NOT NULL DEFAULT 0 COMMENT 'IVA 19%',
  MODIFY COLUMN total DECIMAL(12,2) NOT NULL DEFAULT 0;

ALTER TABLE factura_items
  MODIFY COLUMN descripcion VARCHAR(300) NOT NULL,
  MODIFY COLUMN tipo ENUM('CONSULTA','MEDICAMENTO','PROCEDIMIENTO','VACUNA','OTRO');

-- ============================================================
-- db_notifications
-- ============================================================
USE db_notifications;
ALTER TABLE notifications
  MODIFY COLUMN usuario_id BIGINT NOT NULL COMMENT 'Referencia a db_users.user_profiles.id',
  MODIFY COLUMN tipo VARCHAR(50) NOT NULL COMMENT 'NUEVA_CITA, CAMBIO_ESTADO, RECORDATORIO, etc.',
  MODIFY COLUMN mensaje TEXT NOT NULL,
  MODIFY COLUMN estado ENUM('PENDIENTE','ENVIADA','FALLIDA','LEIDA') NOT NULL DEFAULT 'PENDIENTE',
  MODIFY COLUMN canal ENUM('EMAIL','SISTEMA','SMS') NOT NULL DEFAULT 'SISTEMA';

-- ============================================================
-- db_reports
-- ============================================================
USE db_reports;
ALTER TABLE report_logs
  MODIFY COLUMN tipo_reporte VARCHAR(100) COMMENT 'RESUMEN_GENERAL, STOCK_BAJO, etc.',
  MODIFY COLUMN generado_por BIGINT COMMENT 'Referencia a db_users.user_profiles.id';

-- ============================================================
-- db_audit
-- ============================================================
USE db_audit;
ALTER TABLE audit_logs
  MODIFY COLUMN usuario_id BIGINT COMMENT 'Referencia a db_users.user_profiles.id (null si sistema)',
  MODIFY COLUMN accion VARCHAR(50) NOT NULL COMMENT 'CREATE, UPDATE, DELETE, LOGIN, LOGOUT, etc.',
  MODIFY COLUMN entidad VARCHAR(100) NOT NULL COMMENT 'Nombre de la entidad afectada',
  MODIFY COLUMN entidad_id BIGINT COMMENT 'ID del registro afectado',
  MODIFY COLUMN detalle TEXT COMMENT 'Descripción detallada del cambio',
  MODIFY COLUMN ip VARCHAR(45) COMMENT 'IP del cliente (IPv4 o IPv6)',
  MODIFY COLUMN resultado ENUM('EXITOSO','FALLIDO') NOT NULL DEFAULT 'EXITOSO';
