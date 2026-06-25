package com.deliveryapp.trackingservice.dto;

import jakarta.validation.constraints.NotNull;

public record TrackingInitDTO(
    @NotNull(message = "orderId es obligatorio") Long orderId,
    @NotNull(message = "repartidorId es obligatorio") Long repartidorId
) {}
