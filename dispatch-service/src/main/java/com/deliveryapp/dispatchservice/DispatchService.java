package com.deliveryapp.dispatchservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class DispatchService {

    private static final Logger log = LoggerFactory.getLogger(DispatchService.class);
    private final DispatchRepository repo;
    private final WebClient userClient;
    private final WebClient orderClient;
    private final WebClient trackingClient;

    public DispatchService(DispatchRepository repo, WebClient.Builder builder) {
        this.repo = repo;
        this.userClient = builder.baseUrl("http://localhost:8082").build();
        this.orderClient = builder.baseUrl("http://localhost:8086").build();
        this.trackingClient = builder.baseUrl("http://localhost:8089").build();
    }

    @SuppressWarnings("unchecked")
    public Dispatch asignar(Long orderId, Long restaurantId, Double lat, Double lng) {
        log.info("Iniciando asignación de repartidor — orderId: {}", orderId);

        Dispatch dispatch = repo.findByOrderId(orderId).orElseGet(() -> {
            Dispatch d = new Dispatch();
            d.setOrderId(orderId);
            d.setEntregaLat(lat);
            d.setEntregaLng(lng);
            return d;
        });

        try {
            List<Map> repartidores = userClient.get()
                    .uri("/api/users/repartidores/disponibles")
                    .retrieve()
                    .bodyToFlux(Map.class)
                    .collectList()
                    .onErrorReturn(new ArrayList<>())
                    .block();

            dispatch.setIntentosAsignacion(dispatch.getIntentosAsignacion() + 1);

            if (repartidores == null || repartidores.isEmpty()) {
                dispatch.setEstado(Dispatch.Estado.SIN_REPARTIDORES_DISPONIBLES);
                log.warn("No hay repartidores disponibles para orderId: {}", orderId);
                return repo.save(dispatch);
            }

            // Selección simple: el primero disponible (en producción: por cercanía con Haversine)
            Map<String, Object> elegido = repartidores.get(0);
            Long repartidorId = ((Number) elegido.get("id")).longValue();

            dispatch.setRepartidorId(repartidorId);
            dispatch.setEstado(Dispatch.Estado.ASIGNADO);
            dispatch.setFechaAsignacion(LocalDateTime.now());
            Dispatch saved = repo.save(dispatch);

            log.info("Repartidor {} asignado al pedido {}", repartidorId, orderId);

            // Marcar repartidor como no disponible
            userClient.patch()
                    .uri("/api/users/" + repartidorId + "/disponibilidad?disponible=false")
                    .retrieve().bodyToMono(Void.class)
                    .onErrorResume(e -> Mono.empty()).subscribe();

            // Notificar a order-service
            orderClient.patch()
                    .uri("/api/orders/" + orderId + "/asignar-repartidor?repartidorId=" + repartidorId)
                    .retrieve().bodyToMono(Void.class)
                    .onErrorResume(e -> {
                        log.warn("Order-service no disponible: {}", e.getMessage());
                        return Mono.empty();
                    }).subscribe();

            // Iniciar tracking
            trackingClient.post()
                    .uri("/api/tracking/iniciar")
                    .bodyValue(new TrackingInitRequest(orderId, repartidorId))
                    .retrieve().bodyToMono(Void.class)
                    .onErrorResume(e -> {
                        log.warn("Tracking-service no disponible: {}", e.getMessage());
                        return Mono.empty();
                    }).subscribe();

            return saved;

        } catch (Exception e) {
            log.error("Error en proceso de asignación: {}", e.getMessage());
            dispatch.setEstado(Dispatch.Estado.SIN_REPARTIDORES_DISPONIBLES);
            return repo.save(dispatch);
        }
    }

    public Dispatch getByOrderId(Long orderId) {
        return repo.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("No hay despacho registrado para el pedido: " + orderId));
    }

    public List<Dispatch> getAll() { return repo.findAll(); }

    public List<Dispatch> getPendientes() {
        return repo.findByEstado(Dispatch.Estado.SIN_REPARTIDORES_DISPONIBLES);
    }

    public Dispatch reintentar(Long orderId, Long restaurantId, Double lat, Double lng) {
        log.info("Reintentando asignación para orderId: {}", orderId);
        return asignar(orderId, restaurantId, lat, lng);
    }

    public record TrackingInitRequest(Long orderId, Long repartidorId) {}
}
