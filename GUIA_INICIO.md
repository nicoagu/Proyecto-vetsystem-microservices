# Guía de Inicio Rápido — VetSystem

## Requisitos previos

| Herramienta | Versión mínima | Descarga |
|---|---|---|
| Java JDK | 17 | https://adoptium.net |
| Maven | 3.8+ | https://maven.apache.org |
| MySQL | 8.0 | via XAMPP o Laragon |

---

## Paso 1 — Preparar MySQL

1. Iniciar **XAMPP** o **Laragon** y verificar que MySQL esté corriendo en `localhost:3306`
2. Abrir **phpMyAdmin** (`http://localhost/phpmyadmin`) o MySQL Workbench
3. Ejecutar los scripts en orden:

```
sql-scripts/01_create_databases.sql   ← crea las 11 bases de datos
sql-scripts/02_seed_auth.sql          ← usuarios de prueba
sql-scripts/03_seed_users.sql         ← perfiles de usuario
sql-scripts/04_seed_patients.sql      ← mascotas de prueba
sql-scripts/05_seed_inventory.sql     ← medicamentos
```

Los scripts `06` al `09` son opcionales (agregan comentarios y datos adicionales de citas/facturas).

---

## Paso 2 — Levantar los servicios

### Opción A: Script automático (recomendado)
```bash
chmod +x start-all.sh
./start-all.sh
```

### Opción B: Manual (una terminal por servicio)
Abrir 11 terminales y en cada una ejecutar:

```bash
# Terminal 1
cd auth-service && mvn spring-boot:run

# Terminal 2
cd inventory-service && mvn spring-boot:run

# Terminal 3
cd user-service && mvn spring-boot:run

# ... y así para cada servicio
```

**Orden recomendado:**
1. `auth-service` (8081)
2. `inventory-service` (8087)
3. `user-service` (8082), `patient-service` (8083), `notification-service` (8089), `audit-service` (8091)
4. `appointment-service` (8084), `medicalrecord-service` (8085), `prescription-service` (8086), `billing-service` (8088)
5. `report-service` (8090)

Esperar ~30 segundos a que cada servicio arranque antes de iniciar el siguiente grupo.

---

## Paso 3 — Verificar que todo funciona

```bash
chmod +x health-check.sh
./health-check.sh
```

Salida esperada (todos en verde con ✅):
```
✅ auth-service        :8081 — HTTP 200
✅ user-service        :8082 — HTTP 401
✅ patient-service     :8083 — HTTP 401
...
```

- **HTTP 200** = endpoint público respondiendo
- **HTTP 401** = servicio activo, requiere token JWT (correcto)

---

## Paso 4 — Probar con Postman

1. Abrir Postman → **Import** → seleccionar `sql-scripts/VetSystem.postman_collection.json`
2. Ejecutar **"Login Admin"** — el token JWT se guarda automáticamente en `{{token}}`
3. Ya puedes ejecutar cualquier otra petición

### Credenciales de prueba (contraseña para todas: `Admin1234!`)

| Email | Rol | Acceso |
|---|---|---|
| admin@vetsystem.com | ADMIN | Todo el sistema |
| vet@vetsystem.com | VETERINARIO | Historia clínica, prescripciones, citas |
| rec@vetsystem.com | RECEPCIONISTA | Agenda, facturación, pacientes |
| cliente@gmail.com | CLIENTE | Sus citas y mascotas |

---

## Flujo completo de prueba

```
1. POST /api/auth/login              → obtener token JWT
2. POST /api/patients                → registrar mascota
3. POST /api/appointments            → crear cita (notifica automáticamente)
4. PATCH /api/appointments/1/estado  → confirmar cita
5. POST /api/records                 → crear historia clínica (valida mascota)
6. POST /api/prescriptions           → crear receta (descuenta stock)
7. POST /api/billing                 → crear factura (calcula IVA 19%)
8. PATCH /api/billing/1/pagar        → registrar pago
9. GET  /api/reports/resumen         → ver estadísticas
10. GET /api/audit                   → ver log de auditoría
```

---

## Solución de problemas frecuentes

| Error | Causa | Solución |
|---|---|---|
| `Communications link failure` | MySQL no corre | Iniciar XAMPP/Laragon |
| `Access denied for user 'root'` | Contraseña MySQL diferente | Cambiar `spring.datasource.password` en `application.properties` |
| `401 Unauthorized` | Token expirado o faltante | Ejecutar Login de nuevo en Postman |
| `403 Forbidden` | Rol sin permisos | Usar el usuario correcto para ese endpoint |
| `Port 8081 already in use` | Puerto ocupado | `lsof -ti:8081 \| xargs kill` o cambiar puerto |
| `WebClient error 401` | Servicios internos bloqueados | Normal si los seeds no están cargados |
| `ClassNotFoundException MySQL` | Driver no descargado | `mvn dependency:resolve` |
| Servicio no arranca | Error en logs | Ver `logs/{servicio}.log` |

---

## Detener todos los servicios

```bash
./stop-all.sh
```

---

## Estructura de carpetas dentro de cada microservicio

```
{servicio}-service/
├── pom.xml
└── src/main/
    ├── java/com/vetsystem/{servicio}service/
    │   ├── {Entidad}.java                  ← Entidad JPA
    │   ├── {Entidad}Repository.java        ← Repositorio Spring Data
    │   ├── {Entidad}Service.java           ← Lógica de negocio
    │   ├── {Entidad}Controller.java        ← REST API con roles
    │   ├── dto/
    │   │   ├── {Entidad}RequestDTO.java    ← Entrada validada
    │   │   └── {Entidad}ResponseDTO.java   ← Salida limpia
    │   ├── config/
    │   │   ├── JwtAuthFilter.java          ← Valida JWT por petición
    │   │   ├── SecurityConfig.java         ← Spring Security + CORS
    │   │   ├── RoleValidator.java          ← Control de acceso por rol
    │   │   └── WebClientConfig.java        ← (solo en servicios que consumen otros)
    │   └── exception/
    │       └── GlobalExceptionHandler.java ← Errores en formato JSON
    └── resources/
        └── application.properties          ← Config puerto, DB, JWT
```
