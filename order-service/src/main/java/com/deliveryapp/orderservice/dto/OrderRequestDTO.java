package com.deliveryapp.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record OrderRequestDTO(
    @NotNull(message = "clienteId es obligatorio") Long clienteId,
    @NotNull(message = "restaurantId es obligatorio") Long restaurantId,
    @NotBlank(message = "La dirección de entrega es obligatoria") String direccionEntrega,
    Double latitudEntrega,
    Double longitudEntrega,
    String notasCliente,
    @NotEmpty(message = "El pedido debe tener al menos un ítem")
    @Valid List<OrderItemRequestDTO> items
) {}
