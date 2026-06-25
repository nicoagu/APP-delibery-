#!/bin/bash
GREEN='\033[0;32m'; RED='\033[0;31m'; NC='\033[0m'
echo "======================================="
echo "  DeliveryApp — Health Check"
echo "======================================="
check() {
  local name=$1; local url=$2
  local code=$(curl -s -o /dev/null -w "%{http_code}" --max-time 5 "$url" 2>/dev/null)
  if [ "$code" = "200" ] || [ "$code" = "401" ]; then
    echo -e "  ${GREEN}✅ $name${NC} — HTTP $code"
  else
    echo -e "  ${RED}❌ $name${NC} — HTTP ${code:-timeout}"
  fi
}
check "auth-service        :8081" "http://localhost:8081/api/auth/validate"
check "user-service         :8082" "http://localhost:8082/api/users"
check "restaurant-service   :8083" "http://localhost:8083/api/restaurants"
check "menu-service         :8084" "http://localhost:8084/api/menu/restaurant/1"
check "cart-service         :8085" "http://localhost:8085/api/cart/1"
check "order-service        :8086" "http://localhost:8086/api/orders"
check "payment-service      :8087" "http://localhost:8087/api/payments"
check "dispatch-service     :8088" "http://localhost:8088/api/dispatch"
check "tracking-service     :8089" "http://localhost:8089/api/tracking/order/1"
check "notification-service :8090" "http://localhost:8090/api/notifications"
check "review-service       :8091" "http://localhost:8091/api/reviews"
