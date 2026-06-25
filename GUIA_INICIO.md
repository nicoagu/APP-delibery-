# Guía de Inicio Rápido — DeliveryApp

## Requisitos previos

| Herramienta | Versión mínima |
|---|---|
| Java JDK | 17 |
| Maven | 3.8+ |
| MySQL | 8.0 (via XAMPP o Laragon) |

---

## Paso 1 — Preparar MySQL

1. Iniciar XAMPP/Laragon, verificar MySQL en `localhost:3306`
2. Abrir phpMyAdmin y ejecutar en orden:
   ```
   sql-scripts/01_create_databases.sql
   sql-scripts/02_seed_auth.sql
   sql-scripts/03_seed_users.sql
   sql-scripts/04_seed_restaurants.sql
   sql-scripts/05_seed_menu.sql
   ```

---

## Paso 2 — Levantar los servicios

```bash
chmod +x start-all.sh
./start-all.sh
```

**Orden de arranque (automático en el script):**
1. `auth-service` (8081), `menu-service` (8084)
2. `user-service` (8082), `restaurant-service` (8083), `notification-service` (8090), `payment-service` (8087)
3. `cart-service` (8085), `tracking-service` (8089), luego `order-service` (8086), `dispatch-service` (8088)
4. `review-service` (8091)

---

## Paso 3 — Verificar

```bash
chmod +x health-check.sh
./health-check.sh
```

---

## Paso 4 — Probar con Postman

Importar `sql-scripts/DeliveryApp.postman_collection.json`.

### Credenciales de prueba (contraseña: `Admin1234!`)

| Email | Rol |
|---|---|
| admin@deliveryapp.com | ADMIN |
| cliente@gmail.com | CLIENTE |
| repartidor@gmail.com | REPARTIDOR |
| restaurante@gmail.com | RESTAURANTE |

---

## Flujo completo de prueba

```
1. POST /api/auth/login (cliente)             → token
2. GET  /api/restaurants/abiertos             → ver restaurantes
3. GET  /api/menu/restaurant/1/disponibles     → ver menú
4. POST /api/cart/1/items                      → agregar al carrito
5. POST /api/orders                            → crear pedido (cobra automático)
6. [login restaurante] PATCH /api/orders/1/aceptar
7. PATCH /api/orders/1/listo                   → dispara búsqueda de repartidor
8. [login repartidor] PATCH /api/orders/1/en-camino
9. PATCH /api/tracking/order/1/ubicacion       → actualizar posición GPS
10. PATCH /api/orders/1/entregado
11. [login cliente] POST /api/reviews          → calificar
```

---

## Solución de problemas

| Error | Solución |
|---|---|
| `Communications link failure` | Iniciar XAMPP/Laragon |
| `401 Unauthorized` | Login de nuevo, token expiró |
| `403 Forbidden` | Usar el rol correcto para ese endpoint |
| `Port already in use` | `lsof -ti:8086 \| xargs kill` |
| Pedido no encuentra repartidor | Verificar que el seed de repartidores esté cargado y `disponible=true` |

---

## Detener todo

```bash
./stop-all.sh
```
