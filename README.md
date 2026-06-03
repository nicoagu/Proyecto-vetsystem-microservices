# VetSystem — Sistema de Gestión de Clínica Veterinaria
## Arquitectura de Microservicios · Spring Boot 3.2 · Java 17

---

## Estructura del proyecto

```
vetsystem/
├── auth-service/          puerto 8081 — db_auth
├── user-service/          puerto 8082 — db_users
├── patient-service/       puerto 8083 — db_patients
├── appointment-service/   puerto 8084 — db_appointments
├── medicalrecord-service/ puerto 8085 — db_records
├── prescription-service/  puerto 8086 — db_prescriptions
├── inventory-service/     puerto 8087 — db_inventory
├── billing-service/       puerto 8088 — db_billing
├── notification-service/  puerto 8089 — db_notifications
├── report-service/        puerto 8090 — db_reports
├── audit-service/         puerto 8091 — db_audit
├── sql-scripts/           scripts SQL y colección Postman
├── start-all.sh           inicia todos los servicios
├── stop-all.sh            detiene todos los servicios
└── GUIA_INICIO.md         instrucciones completas
```

---

## Capas implementadas en cada microservicio

```
src/main/java/com/vetsystem/{svc}service/
├── {Entidad}.java                    — entidad JPA + validaciones
├── {Entidad}Repository.java          — consultas JPA
├── {Entidad}Service.java             — lógica de negocio + reglas
├── {Entidad}Controller.java          — REST API + roles
├── dto/
│   ├── {Entidad}RequestDTO.java      — datos de entrada validados
│   └── {Entidad}ResponseDTO.java     — datos de salida limpios
├── config/
│   ├── JwtAuthFilter.java            — valida JWT en cada petición
│   ├── SecurityConfig.java           — Spring Security
│   ├── CorsConfig.java               — permite peticiones cross-origin
│   ├── WebClientConfig.java          — bean WebClient (donde aplica)
│   └── RoleValidator.java            — verifica permisos por endpoint
└── exception/
    └── GlobalExceptionHandler.java   — manejo uniforme de errores JSON
```

---

## Seguridad

| Mecanismo | Implementación |
|---|---|
| Encriptación de contraseñas | BCrypt (factor 10) en auth-service |
| Autenticación | JWT HS256, expira en 24h |
| Token incluye | email, rol, userId |
| Validación en cada servicio | JwtAuthFilter en los 10 servicios protegidos |
| Control de acceso | RoleValidator por endpoint |
| CORS | Configurado en todos los servicios |

### Matriz de permisos por rol

| Endpoint | ADMIN | VETERINARIO | RECEPCIONISTA | CLIENTE |
|---|:---:|:---:|:---:|:---:|
| Crear/eliminar usuarios | ✅ | ❌ | ❌ | ❌ |
| Ver pacientes | ✅ | ✅ | ✅ | ✅* |
| Registrar mascota | ✅ | ✅ | ✅ | ❌ |
| Crear cita | ✅ | ❌ | ✅ | ✅ |
| Crear historia clínica | ✅ | ✅ | ❌ | ❌ |
| Crear prescripción | ✅ | ✅ | ❌ | ❌ |
| Gestionar inventario | ✅ | ❌ | ❌ | ❌ |
| Crear factura | ✅ | ❌ | ✅ | ❌ |
| Ver reportes | ✅ | ✅* | ❌ | ❌ |
| Ver auditoría | ✅ | ❌ | ❌ | ❌ |

*Con restricciones adicionales (solo sus propios datos)

---

## Comunicación entre microservicios

| Origen | Destino | Tipo | Descripción |
|---|---|---|---|
| appointment-service | notification-service | WebClient async | Notifica al crear/cambiar cita |
| medicalrecord-service | patient-service | WebClient sync | Valida que la mascota exista |
| prescription-service | inventory-service | WebClient sync | Verifica stock y descuenta |
| report-service | appointment, billing, inventory | WebClient sync | Agrega datos para reportes |

Todas las llamadas WebClient tienen manejo de errores: si el servicio destino no está disponible, el sistema responde de forma controlada.

---

## Reglas de negocio implementadas

1. **Conflicto de horario**: Un veterinario no puede tener dos citas en ventana de 29 min
2. **Stock insuficiente**: No se puede prescribir un medicamento sin stock disponible
3. **Paciente inexistente**: No se puede crear historial para una mascota que no existe
4. **Factura ya pagada**: No se puede anular una factura en estado PAGADA
5. **Prescripción dispensada**: No se puede cancelar una prescripción ya dispensada
6. **Cita completada**: No se puede cambiar el estado de una cita completada
7. **IVA automático**: El 19% se calcula automáticamente al crear la factura
8. **Numeración de facturas**: Secuencial automática FAC-00001, FAC-00002...
9. **Soft delete**: Mascotas y medicamentos se desactivan, no se eliminan físicamente
10. **Alerta stock bajo**: Endpoint dedicado cuando stock_actual ≤ stock_minimo

---

## Inicio rápido

```bash
# 1. Iniciar MySQL (XAMPP o Laragon)
# 2. Ejecutar scripts SQL (ver sql-scripts/)
# 3. Levantar todos los servicios:
chmod +x start-all.sh && ./start-all.sh

# O manualmente por servicio:
cd auth-service && mvn spring-boot:run
```

Credenciales de prueba (contraseña: Admin1234!):
- admin@vetsystem.com (ADMIN)
- vet@vetsystem.com (VETERINARIO)
- rec@vetsystem.com (RECEPCIONISTA)
- cliente@gmail.com (CLIENTE)

---

## Colección Postman

Importar `sql-scripts/VetSystem.postman_collection.json`. El login guarda el token automáticamente en la variable `{{token}}` para todas las demás peticiones.

---

## Respuestas de error estandarizadas

Todos los servicios devuelven el mismo formato de error:
```json
{
  "status": 400,
  "message": "El veterinario ya tiene una cita en ese horario",
  "timestamp": "2025-01-15T10:30:00"
}
```

Códigos HTTP usados:
- `200 OK` — consulta exitosa
- `201 Created` — recurso creado
- `204 No Content` — eliminación exitosa
- `400 Bad Request` — error de validación o regla de negocio
- `401 Unauthorized` — token faltante o inválido
- `403 Forbidden` — rol sin permisos para ese endpoint
- `404 Not Found` — recurso no encontrado
- `422 Unprocessable Entity` — campos requeridos faltantes
- `500 Internal Server Error` — error inesperado
