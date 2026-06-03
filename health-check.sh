#!/bin/bash
# VetSystem — Health Check de todos los microservicios
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo "======================================="
echo "  VetSystem — Health Check"
echo "======================================="

check() {
  local name=$1
  local url=$2
  local code
  code=$(curl -s -o /dev/null -w "%{http_code}" --max-time 5 "$url" 2>/dev/null)
  if [ "$code" = "200" ] || [ "$code" = "401" ]; then
    # 401 también significa que el servicio responde (token requerido = OK)
    echo -e "  ${GREEN}✅ $name${NC} ($url) — HTTP $code"
  else
    echo -e "  ${RED}❌ $name${NC} ($url) — HTTP ${code:-timeout}"
  fi
}

echo ""
echo "Verificando servicios..."
check "auth-service       :8081" "http://localhost:8081/api/auth/validate"
check "user-service       :8082" "http://localhost:8082/api/users"
check "patient-service    :8083" "http://localhost:8083/api/patients"
check "appointment-service:8084" "http://localhost:8084/api/appointments"
check "medicalrecord      :8085" "http://localhost:8085/api/records/1"
check "prescription       :8086" "http://localhost:8086/api/prescriptions"
check "inventory-service  :8087" "http://localhost:8087/api/inventory"
check "billing-service    :8088" "http://localhost:8088/api/billing"
check "notification       :8089" "http://localhost:8089/api/notifications"
check "report-service     :8090" "http://localhost:8090/api/reports/resumen"
check "audit-service      :8091" "http://localhost:8091/api/audit"

echo ""
echo "Nota: HTTP 401 = servicio activo (requiere token JWT)"
echo "      HTTP 200 = endpoint público respondiendo"
echo "      timeout/000 = servicio no disponible"
