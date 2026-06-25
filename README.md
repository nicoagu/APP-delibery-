# DeliveryApp — Sistema de pedidos a domicilio (estilo Uber Eats)
## Arquitectura de Microservicios · Spring Boot 3.2 · Java 17

---

## Los 11 microservicios

| # | Servicio | Puerto | Responsabilidad | BD |
|---|---|---|---|---|
| 1 | auth-service | 8081 | Login, JWT, BCrypt, 4 roles | db_auth |
| 2 | user-service | 8082 | Perfiles cliente/repartidor/restaurante | db_users |
| 3 | restaurant-service | 8083 | Perfil restaurante, horarios, cobertura | db_restaurants |
| 4 | menu-service | 8084 | Platos, precios, stock diario | db_menu |
| 5 | cart-service | 8085 | Carrito temporal | db_cart |
| 6 | order-service | 8086 | Ciclo de vida del pedido | db_orders |
| 7 | payment-service | 8087 | Cobro, comisión plataforma | db_payments |
| 8 | dispatch-service | 8088 | Asignación de repartidor | db_dispatch |
| 9 | tracking-service | 8089 | Ubicación en tiempo real, ETA | db_tracking |
| 10 | notification-service | 8090 | Notificaciones push/email | db_notifications |
| 11 | review-service | 8091 | Calificaciones post-entrega | db_reviews |

---

## Roles

- **CLIENTE** — ordena, paga, califica, rastrea su pedido
- **REPARTIDOR** — acepta entregas, actualiza ubicación, marca entregado
- **RESTAURANTE** — gestiona menú, acepta/rechaza pedidos
- **ADMIN** — supervisa todo el sistema

---

## Ciclo de vida de un pedido

```
CREADO → PAGO_CONFIRMADO → ACEPTADO_RESTAURANTE → EN_PREPARACION
       → LISTO_PARA_RECOGER → ASIGNADO_REPARTIDOR → EN_CAMINO → ENTREGADO
```
Estados alternativos: `CANCELADO`, `RECHAZADO_RESTAURANTE`

---

## Comunicación entre microservicios (WebClient)

| Origen | Destino | Acción |
|---|---|---|
| cart-service | menu-service | Valida disponibilidad antes de agregar al carrito |
| order-service | payment-service | Cobra automáticamente al confirmar pedido |
| order-service | dispatch-service | Solicita repartidor cuando está listo |
| order-service | notification-service | Notifica cada cambio de estado |
| dispatch-service | user-service | Busca repartidores disponibles |
| dispatch-service | order-service | Informa el repartidor asignado |
| dispatch-service | tracking-service | Inicia el rastreo en tiempo real |

---

## Reglas de negocio

1. No se puede agregar al carrito un producto sin stock disponible
2. Todos los ítems del carrito deben ser del mismo restaurante
3. El pago se procesa automáticamente al confirmar el pedido
4. Solo se pueden aceptar pedidos con pago confirmado
5. El repartidor asignado queda marcado como no disponible
6. No se puede calificar un pedido más de una vez
7. La comisión de la plataforma es 15% del total del pedido
8. No se puede cancelar un pedido ya entregado
9. El ETA se recalcula con cada actualización de ubicación del repartidor
10. No se puede modificar un pedido en estado terminal (ENTREGADO/CANCELADO)

---

## Inicio rápido

```bash
# 1. Iniciar MySQL (XAMPP/Laragon)
# 2. Ejecutar scripts SQL en sql-scripts/ (01 al 05)
# 3. Levantar todo:
chmod +x start-all.sh && ./start-all.sh

# Verificar:
./health-check.sh
```

Credenciales de prueba (contraseña: `Admin1234!`):
- admin@deliveryapp.com (ADMIN)
- cliente@gmail.com (CLIENTE)
- repartidor@gmail.com (REPARTIDOR)
- restaurante@gmail.com (RESTAURANTE)

---

## Colección Postman

Importar `sql-scripts/DeliveryApp.postman_collection.json`. El login guarda el token automáticamente.

---

## Seguridad

- BCrypt para contraseñas
- JWT HS256, 24h expiración
- Validación de rol por endpoint (RoleValidator)
- CORS configurado
- Logs estructurados con SLF4J + Logback en los 11 servicios
