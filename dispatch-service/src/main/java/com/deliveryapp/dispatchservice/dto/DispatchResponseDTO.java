package com.deliveryapp.dispatchservice.dto;

import com.deliveryapp.dispatchservice.Dispatch;
import java.time.LocalDateTime;

public record DispatchResponseDTO(
    Long id, Long orderId, Long repartidorId, Dispatch.Estado estado,
    Integer intentosAsignacion, LocalDateTime fechaCreacion, LocalDateTime fechaAsignacion
) {
    public static DispatchResponseDTO from(Dispatch d) {
        return new DispatchResponseDTO(d.getId(), d.getOrderId(), d.getRepartidorId(), d.getEstado(),
            d.getIntentosAsignacion(), d.getFechaCreacion(), d.getFechaAsignacion());
    }
}
