package com.deliveryapp.orderservice.dto;

import jakarta.validation.constraints.*;

public record OrderItemRequestDTO(
    @NotNull Long menuItemId,
    @NotBlank String nombreProducto,
    @Positive Integer cantidad,
    @Positive Double precioUnitario,
    String notasEspeciales
) {}
