package com.deliveryapp.dispatchservice.dto;

import jakarta.validation.constraints.NotNull;

public record DispatchRequestDTO(
    @NotNull(message = "orderId es obligatorio") Long orderId,
    @NotNull(message = "restaurantId es obligatorio") Long restaurantId,
    Double lat,
    Double lng
) {}
