package com.deliveryapp.paymentservice.dto;

import com.deliveryapp.paymentservice.Payment;
import java.time.LocalDateTime;

public record PaymentResponseDTO(
    Long id, Long orderId, Long clienteId, Double monto,
    Double comisionPlataforma, Double montoRestaurante,
    Payment.Estado estado, Payment.MetodoPago metodoPago, LocalDateTime fechaPago
) {
    public static PaymentResponseDTO from(Payment p) {
        return new PaymentResponseDTO(p.getId(), p.getOrderId(), p.getClienteId(), p.getMonto(),
            p.getComisionPlataforma(), p.getMontoRestaurante(), p.getEstado(), p.getMetodoPago(), p.getFechaPago());
    }
}
