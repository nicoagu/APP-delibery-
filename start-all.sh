#!/bin/bash
RED='\033[0;31m'; GREEN='\033[0;32m'; YELLOW='\033[1;33m'; CYAN='\033[0;36m'; NC='\033[0m'
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOG_DIR="$ROOT_DIR/logs"
mkdir -p "$LOG_DIR"

echo -e "${CYAN}=================================================${NC}"
echo -e "${CYAN}   DeliveryApp — Iniciando microservicios       ${NC}"
echo -e "${CYAN}=================================================${NC}"

start_service() {
  local svc=$1
  local dir="$ROOT_DIR/${svc}-service"
  if [ ! -f "$dir/pom.xml" ]; then
    echo -e "${RED}  [SKIP] $svc${NC}"; return
  fi
  echo -e "${YELLOW}  Iniciando $svc...${NC}"
  cd "$dir"
  nohup mvn spring-boot:run > "$LOG_DIR/${svc}.log" 2>&1 &
  echo $! > "$LOG_DIR/${svc}.pid"
  cd "$ROOT_DIR"
  sleep 1
}

echo -e "${CYAN}-- Fase 1: Servicios base --${NC}"
start_service auth
start_service menu
sleep 5

echo -e "${CYAN}-- Fase 2: Servicios de dominio --${NC}"
start_service user
start_service restaurant
start_service notification
start_service payment
sleep 5

echo -e "${CYAN}-- Fase 3: Servicios de flujo de pedido --${NC}"
start_service cart
start_service tracking
sleep 3
start_service order
start_service dispatch
sleep 3

echo -e "${CYAN}-- Fase 4: Reseñas --${NC}"
start_service review

echo -e "\n${GREEN}=================================================${NC}"
echo -e "${GREEN}  Todos los servicios iniciados.               ${NC}"
echo -e "${GREEN}=================================================${NC}"
echo -e "\nPuertos activos:"
echo "  Auth:          http://localhost:8081"
echo "  Users:         http://localhost:8082"
echo "  Restaurants:   http://localhost:8083"
echo "  Menu:          http://localhost:8084"
echo "  Cart:          http://localhost:8085"
echo "  Orders:        http://localhost:8086"
echo "  Payments:      http://localhost:8087"
echo "  Dispatch:      http://localhost:8088"
echo "  Tracking:      http://localhost:8089"
echo "  Notifications: http://localhost:8090"
echo "  Reviews:       http://localhost:8091"
