package com.deliveryapp.orderservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final OrderRepository repo;
    private final WebClient paymentClient;
    private final WebClient dispatchClient;
    private final WebClient notificationClient;

    public OrderService(OrderRepository repo, WebClient.Builder builder) {
        this.repo = repo;
        this.paymentClient = builder.baseUrl("http://localhost:8087").build();
        this.dispatchClient = builder.baseUrl("http://localhost:8088").build();
        this.notificationClient = builder.baseUrl("http://localhost:8090").build();
    }

    public Order create(Order order, double costoEnvio) {
        log.info("Creando pedido — clienteId: {} | restaurantId: {} | ítems: {}",
                order.getClienteId(), order.getRestaurantId(),
                order.getItems() != null ? order.getItems().size() : 0);

        order.setNumeroOrden(generarNumero());
        order.setCostoEnvio(costoEnvio);

        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                item.setOrder(order);
                item.calcular();
            }
            double subtotal = order.getItems().stream().mapToDouble(OrderItem::getSubtotal).sum();
            order.setSubtotal(subtotal);
            order.setTotal(Math.round((subtotal + costoEnvio) * 100.0) / 100.0);
        }

        Order saved = repo.save(order);
        log.info("Pedido creado — número: {} | total: ${}", saved.getNumeroOrden(), saved.getTotal());

        // Procesar pago automáticamente
        procesarPago(saved);
        return saved;
    }

    private String generarNumero() {
        long count = repo.count() + 1;
        return String.format("ORD-%05d", count);
    }

    private void procesarPago(Order order) {
        log.info("Solicitando cobro — orderId: {} | total: ${}", order.getId(), order.getTotal());
        try {
            Boolean exitoso = paymentClient.post()
                    .uri("/api/payments/cobrar")
                    .bodyValue(new PaymentRequest(order.getId(), order.getClienteId(), order.getTotal()))
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .onErrorReturn(WebClientResponseException.class, false)
                    .onErrorReturn(Exception.class, false)
                    .block();

            if (Boolean.TRUE.equals(exitoso)) {
                order.setEstado(Order.Estado.PAGO_CONFIRMADO);
                repo.save(order);
                log.info("Pago confirmado — orderId: {}", order.getId());
                notificar(order.getClienteId(), "PAGO_CONFIRMADO",
                        "Tu pago de $" + order.getTotal() + " fue confirmado");
            } else {
                order.setEstado(Order.Estado.CANCELADO);
                repo.save(order);
                log.warn("Pago rechazado — orderId: {}", order.getId());
            }
        } catch (Exception e) {
            log.error("Payment-service no disponible: {}", e.getMessage());
        }
    }

    private void notificar(Long usuarioId, String tipo, String mensaje) {
        try {
            notificationClient.post()
                    .uri("/api/notifications")
                    .bodyValue(new NotificationRequest(usuarioId, tipo, mensaje))
                    .retrieve().bodyToMono(Void.class)
                    .onErrorResume(e -> {
                        log.warn("Notification-service no disponible: {}", e.getMessage());
                        return Mono.empty();
                    })
                    .subscribe();
        } catch (Exception e) {
            log.error("Error al notificar: {}", e.getMessage());
        }
    }

    public Order getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> {
                    log.warn("Pedido no encontrado — id: {}", id);
                    return new RuntimeException("Pedido no encontrado: " + id);
                });
    }

    public List<Order> getAll() { return repo.findAll(); }
    public List<Order> getByCliente(Long clienteId) { return repo.findByClienteId(clienteId); }
    public List<Order> getByRestaurant(Long restaurantId) { return repo.findByRestaurantId(restaurantId); }
    public List<Order> getByRepartidor(Long repartidorId) { return repo.findByRepartidorId(repartidorId); }

    public Order aceptarRestaurante(Long id) {
        log.info("Restaurante aceptando pedido id: {}", id);
        Order o = getById(id);
        if (o.getEstado() != Order.Estado.PAGO_CONFIRMADO) {
            log.warn("No se puede aceptar pedido en estado: {}", o.getEstado());
            throw new RuntimeException("Solo se pueden aceptar pedidos con pago confirmado");
        }
        o.setEstado(Order.Estado.ACEPTADO_RESTAURANTE);
        Order saved = repo.save(o);
        notificar(o.getClienteId(), "PEDIDO_ACEPTADO", "¡Tu pedido " + o.getNumeroOrden() + " fue aceptado!");
        log.info("Pedido aceptado — número: {}", saved.getNumeroOrden());
        return saved;
    }

    public Order rechazarRestaurante(Long id, String motivo) {
        log.info("Restaurante rechazando pedido id: {} | motivo: {}", id, motivo);
        Order o = getById(id);
        o.setEstado(Order.Estado.RECHAZADO_RESTAURANTE);
        Order saved = repo.save(o);
        notificar(o.getClienteId(), "PEDIDO_RECHAZADO",
                "Tu pedido " + o.getNumeroOrden() + " fue rechazado: " + motivo);
        return saved;
    }

    public Order marcarListoParaRecoger(Long id) {
        log.info("Marcando pedido listo para recoger — id: {}", id);
        Order o = getById(id);
        validarTransicion(o.getEstado(), Order.Estado.LISTO_PARA_RECOGER);
        o.setEstado(Order.Estado.LISTO_PARA_RECOGER);
        Order saved = repo.save(o);
        solicitarRepartidor(saved);
        return saved;
    }

    private void solicitarRepartidor(Order order) {
        log.info("Solicitando repartidor para pedido: {}", order.getNumeroOrden());
        try {
            dispatchClient.post()
                    .uri("/api/dispatch/asignar")
                    .bodyValue(new DispatchRequest(order.getId(), order.getRestaurantId(),
                            order.getLatitudEntrega(), order.getLongitudEntrega()))
                    .retrieve().bodyToMono(Void.class)
                    .onErrorResume(e -> {
                        log.warn("Dispatch-service no disponible: {}", e.getMessage());
                        return Mono.empty();
                    })
                    .subscribe();
        } catch (Exception e) {
            log.error("Error al solicitar repartidor: {}", e.getMessage());
        }
    }

    public Order asignarRepartidor(Long id, Long repartidorId) {
        log.info("Asignando repartidor {} al pedido {}", repartidorId, id);
        Order o = getById(id);
        o.setRepartidorId(repartidorId);
        o.setEstado(Order.Estado.ASIGNADO_REPARTIDOR);
        o.setFechaEntregaEstimada(LocalDateTime.now().plusMinutes(35));
        Order saved = repo.save(o);
        notificar(o.getClienteId(), "REPARTIDOR_ASIGNADO", "Un repartidor está en camino a recoger tu pedido");
        return saved;
    }

    public Order marcarEnCamino(Long id) {
        Order o = getById(id);
        validarTransicion(o.getEstado(), Order.Estado.EN_CAMINO);
        o.setEstado(Order.Estado.EN_CAMINO);
        Order saved = repo.save(o);
        notificar(o.getClienteId(), "EN_CAMINO", "Tu pedido va en camino");
        log.info("Pedido en camino — número: {}", saved.getNumeroOrden());
        return saved;
    }

    public Order marcarEntregado(Long id) {
        Order o = getById(id);
        validarTransicion(o.getEstado(), Order.Estado.ENTREGADO);
        o.setEstado(Order.Estado.ENTREGADO);
        o.setFechaEntregaReal(LocalDateTime.now());
        Order saved = repo.save(o);
        notificar(o.getClienteId(), "ENTREGADO", "Tu pedido fue entregado. ¡Buen provecho!");
        log.info("Pedido entregado — número: {}", saved.getNumeroOrden());
        return saved;
    }

    public Order cancelar(Long id) {
        Order o = getById(id);
        if (o.getEstado() == Order.Estado.ENTREGADO) {
            log.warn("Intento de cancelar pedido ya entregado — id: {}", id);
            throw new RuntimeException("No se puede cancelar un pedido ya entregado");
        }
        o.setEstado(Order.Estado.CANCELADO);
        Order saved = repo.save(o);
        notificar(o.getClienteId(), "PEDIDO_CANCELADO", "Tu pedido fue cancelado");
        return saved;
    }

    private void validarTransicion(Order.Estado actual, Order.Estado nuevo) {
        if (actual == Order.Estado.ENTREGADO || actual == Order.Estado.CANCELADO) {
            log.warn("Transición inválida desde estado terminal: {} → {}", actual, nuevo);
            throw new RuntimeException("No se puede modificar un pedido en estado " + actual);
        }
    }

    public record PaymentRequest(Long orderId, Long clienteId, Double monto) {}
    public record DispatchRequest(Long orderId, Long restaurantId, Double lat, Double lng) {}
    public record NotificationRequest(Long usuarioId, String tipo, String mensaje) {}
}
