#!/bin/bash
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOG_DIR="$ROOT_DIR/logs"

echo "Deteniendo todos los microservicios VetSystem..."
for svc in auth user patient appointment medicalrecord prescription inventory billing notification report audit; do
  PID_FILE="$LOG_DIR/${svc}.pid"
  if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE")
    if kill -0 "$PID" 2>/dev/null; then
      kill "$PID"
      echo "  Detenido: $svc (PID $PID)"
    fi
    rm -f "$PID_FILE"
  fi
done

# Matar procesos Maven restantes
pkill -f "spring-boot:run" 2>/dev/null
echo "Todos los servicios detenidos."
