#!/bin/bash
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOG_DIR="$ROOT_DIR/logs"
echo "Deteniendo todos los microservicios DeliveryApp..."
for svc in auth user restaurant menu cart order payment dispatch tracking notification review; do
  PID_FILE="$LOG_DIR/${svc}.pid"
  if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE")
    if kill -0 "$PID" 2>/dev/null; then kill "$PID"; echo "  Detenido: $svc"; fi
    rm -f "$PID_FILE"
  fi
done
pkill -f "spring-boot:run" 2>/dev/null
echo "Todos los servicios detenidos."
