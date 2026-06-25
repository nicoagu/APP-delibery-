package com.deliveryapp.paymentservice.dto;

import jakarta.validation.constraints.*;

public record PaymentRequestDTO(
    @NotNull(message = "orderId es obligatorio") Long orderId,
    @NotNull(message = "clienteId es obligatorio") Long clienteId,
    @Positive(message = "El monto debe ser positivo") Double monto
) {}
