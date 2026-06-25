package com.deliveryapp.trackingservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
public class TrackingService {

    private static final Logger log = LoggerFactory.getLogger(TrackingService.class);
    private final TrackingRepository repo;

    public TrackingService(TrackingRepository repo) { this.repo = repo; }

    public TrackingSession iniciar(Long orderId, Long repartidorId) {
        log.info("Iniciando tracking — orderId: {} | repartidorId: {}", orderId, repartidorId);
        if (repo.findByOrderId(orderId).isPresent()) {
            log.warn("Ya existe sesión de tracking para orderId: {}", orderId);
            throw new RuntimeException("Ya existe seguimiento activo para este pedido");
        }
        TrackingSession t = new TrackingSession();
        t.setOrderId(orderId);
        t.setRepartidorId(repartidorId);
        t.setEtaMinutos(30); // estimación inicial
        TrackingSession saved = repo.save(t);
        log.info("Tracking iniciado — orderId: {}", orderId);
        return saved;
    }

    public TrackingSession actualizarUbicacion(Long orderId, Double lat, Double lng) {
        TrackingSession t = getByOrderId(orderId);
        if (t.getEstado() == TrackingSession.Estado.FINALIZADO) {
            log.warn("Intento de actualizar tracking finalizado — orderId: {}", orderId);
            throw new RuntimeException("Este seguimiento ya fue finalizado");
        }
        t.setLatitudActual(lat);
        t.setLongitudActual(lng);
        t.setUltimaActualizacion(LocalDateTime.now());

        // Recalcular ETA de forma simulada según distancia restante
        int etaRecalculado = recalcularEta(t);
        t.setEtaMinutos(etaRecalculado);

        TrackingSession saved = repo.save(t);
        log.debug("Ubicación actualizada — orderId: {} | lat: {} | lng: {} | ETA: {} min",
                orderId, lat, lng, etaRecalculado);
        return saved;
    }

    private int recalcularEta(TrackingSession t) {
        // Simulación simple: el ETA decrece con cada actualización hasta un mínimo de 2 min
        int actual = t.getEtaMinutos() != null ? t.getEtaMinutos() : 30;
        return Math.max(2, actual - 3);
    }

    public TrackingSession getByOrderId(Long orderId) {
        return repo.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("No hay seguimiento activo para el pedido: " + orderId));
    }

    public TrackingSession finalizar(Long orderId) {
        log.info("Finalizando tracking — orderId: {}", orderId);
        TrackingSession t = getByOrderId(orderId);
        t.setEstado(TrackingSession.Estado.FINALIZADO);
        t.setEtaMinutos(0);
        TrackingSession saved = repo.save(t);
        log.info("Tracking finalizado — orderId: {}", orderId);
        return saved;
    }
}
