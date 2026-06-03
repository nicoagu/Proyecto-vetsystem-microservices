#!/bin/bash
# ============================================================
# VetSystem — Script de arranque automático de microservicios
# ============================================================
# Uso: chmod +x start-all.sh && ./start-all.sh
# Requiere: Java 17+, Maven 3.8+, MySQL corriendo en :3306
# ============================================================

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m'

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOG_DIR="$ROOT_DIR/logs"
mkdir -p "$LOG_DIR"

echo -e "${CYAN}=================================================${NC}"
echo -e "${CYAN}   VetSystem — Iniciando microservicios         ${NC}"
echo -e "${CYAN}=================================================${NC}"

# Verificar MySQL
echo -e "\n${YELLOW}[1/2] Verificando MySQL en localhost:3306...${NC}"
if ! command -v mysql &>/dev/null; then
  echo -e "${YELLOW}  mysql client no encontrado — saltando verificación${NC}"
else
  if mysql -u root -proot -e "SELECT 1;" &>/dev/null 2>&1; then
    echo -e "${GREEN}  MySQL OK${NC}"
  else
    echo -e "${RED}  MySQL no disponible. Inicia XAMPP/Laragon primero.${NC}"
    exit 1
  fi
fi

# Función para iniciar un servicio
start_service() {
  local svc=$1
  local port=$2
  local dir="$ROOT_DIR/${svc}-service"

  if [ ! -f "$dir/pom.xml" ]; then
    echo -e "${RED}  [SKIP] $svc — directorio no encontrado${NC}"
    return
  fi

  echo -e "${YELLOW}  Iniciando $svc en puerto $port...${NC}"
  cd "$dir"
  nohup mvn spring-boot:run > "$LOG_DIR/${svc}.log" 2>&1 &
  echo $! > "$LOG_DIR/${svc}.pid"
  cd "$ROOT_DIR"
  sleep 1
  echo -e "${GREEN}  $svc iniciado (PID: $(cat $LOG_DIR/${svc}.pid))${NC}"
}

echo -e "\n${YELLOW}[2/2] Iniciando servicios en orden...${NC}\n"

# Fase 1 — sin dependencias externas
echo -e "${CYAN}-- Fase 1: Servicios base --${NC}"
start_service auth 8081
start_service inventory 8087
sleep 5

# Fase 2 — independientes
echo -e "${CYAN}-- Fase 2: Servicios de dominio --${NC}"
start_service user 8082
start_service patient 8083
start_service notification 8089
start_service audit 8091
sleep 5

# Fase 3 — dependen de patient/inventory/notification
echo -e "${CYAN}-- Fase 3: Servicios clínicos --${NC}"
start_service appointment 8084
start_service medicalrecord 8085
start_service prescription 8086
start_service billing 8088
sleep 3

# Fase 4
echo -e "${CYAN}-- Fase 4: Reportes --${NC}"
start_service report 8090

echo -e "\n${GREEN}=================================================${NC}"
echo -e "${GREEN}  Todos los servicios iniciados.               ${NC}"
echo -e "${GREEN}  Logs disponibles en: $LOG_DIR               ${NC}"
echo -e "${GREEN}=================================================${NC}"
echo -e "\nPuertos activos:"
echo -e "  Auth:          http://localhost:8081/api/auth/validate"
echo -e "  Users:         http://localhost:8082/api/users"
echo -e "  Patients:      http://localhost:8083/api/patients"
echo -e "  Appointments:  http://localhost:8084/api/appointments"
echo -e "  Records:       http://localhost:8085/api/records"
echo -e "  Prescriptions: http://localhost:8086/api/prescriptions"
echo -e "  Inventory:     http://localhost:8087/api/inventory"
echo -e "  Billing:       http://localhost:8088/api/billing"
echo -e "  Notifications: http://localhost:8089/api/notifications"
echo -e "  Reports:       http://localhost:8090/api/reports/resumen"
echo -e "  Audit:         http://localhost:8091/api/audit"
echo -e "\nPara detener todos: ${YELLOW}./stop-all.sh${NC}"
