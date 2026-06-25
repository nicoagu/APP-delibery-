package com.deliveryapp.reviewservice.dto;

import com.deliveryapp.reviewservice.Review;
import java.time.LocalDateTime;

public record ReviewResponseDTO(
    Long id, Long orderId, Long clienteId, Long restaurantId, Long repartidorId,
    Integer calificacionRestaurante, Integer calificacionRepartidor,
    String comentario, LocalDateTime fechaCreacion
) {
    public static ReviewResponseDTO from(Review r) {
        return new ReviewResponseDTO(r.getId(), r.getOrderId(), r.getClienteId(), r.getRestaurantId(),
            r.getRepartidorId(), r.getCalificacionRestaurante(), r.getCalificacionRepartidor(),
            r.getComentario(), r.getFechaCreacion());
    }
}
