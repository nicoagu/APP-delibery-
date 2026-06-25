package com.deliveryapp.cartservice.dto;

import jakarta.validation.constraints.*;

public record CartItemRequestDTO(
    @NotNull(message = "menuItemId es obligatorio") Long menuItemId,
    @Positive(message = "La cantidad debe ser positiva") Integer cantidad,
    String notasEspeciales
) {}
