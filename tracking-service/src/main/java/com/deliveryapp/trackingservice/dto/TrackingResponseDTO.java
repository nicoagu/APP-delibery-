package com.deliveryapp.trackingservice.dto;

import com.deliveryapp.trackingservice.TrackingSession;
import java.time.LocalDateTime;

public record TrackingResponseDTO(
    Long id, Long orderId, Long repartidorId,
    Double latitudActual, Double longitudActual, Integer etaMinutos,
    TrackingSession.Estado estado, LocalDateTime ultimaActualizacion
) {
    public static TrackingResponseDTO from(TrackingSession t) {
        return new TrackingResponseDTO(t.getId(), t.getOrderId(), t.getRepartidorId(),
            t.getLatitudActual(), t.getLongitudActual(), t.getEtaMinutos(),
            t.getEstado(), t.getUltimaActualizacion());
    }
}
