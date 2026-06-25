package com.deliveryapp.reviewservice.dto;

import jakarta.validation.constraints.*;

public record ReviewRequestDTO(
    @NotNull(message = "orderId es obligatorio") Long orderId,
    @NotNull(message = "clienteId es obligatorio") Long clienteId,
    @NotNull(message = "restaurantId es obligatorio") Long restaurantId,
    Long repartidorId,
    @Min(value = 1, message = "La calificación mínima es 1")
    @Max(value = 5, message = "La calificación máxima es 5")
    @NotNull(message = "La calificación del restaurante es obligatoria")
    Integer calificacionRestaurante,
    @Min(value = 1, message = "La calificación mínima es 1")
    @Max(value = 5, message = "La calificación máxima es 5")
    Integer calificacionRepartidor,
    String comentario
) {}
