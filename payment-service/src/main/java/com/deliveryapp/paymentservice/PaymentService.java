package com.deliveryapp.paymentservice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private static final double COMISION_PORCENTAJE = 0.15; // 15% para la plataforma
    private final PaymentRepository repo;

    public PaymentService(PaymentRepository repo) { this.repo = repo; }

    public Payment cobrar(Long orderId, Long clienteId, Double monto) {
        log.info("Procesando cobro — orderId: {} | clienteId: {} | monto: ${}", orderId, clienteId, monto);

        if (repo.findByOrderId(orderId).isPresent()) {
            log.warn("Ya existe un pago registrado para orderId: {}", orderId);
            throw new RuntimeException("Ya existe un pago para este pedido");
        }

        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setClienteId(clienteId);
        payment.setMonto(monto);

        // Simulación de pasarela de pago — en producción sería Webpay/Stripe/MercadoPago
        boolean aprobado = simularAprobacion(monto);

        if (aprobado) {
            double comision = Math.round(monto * COMISION_PORCENTAJE * 100.0) / 100.0;
            double montoRestaurante = Math.round((monto - comision) * 100.0) / 100.0;
            payment.setComisionPlataforma(comision);
            payment.setMontoRestaurante(montoRestaurante);
            payment.setEstado(Payment.Estado.APROBADO);
            log.info("Pago aprobado — orderId: {} | comisión: ${} | restaurante recibe: ${}",
                    orderId, comision, montoRestaurante);
        } else {
            payment.setEstado(Payment.Estado.RECHAZADO);
            log.warn("Pago rechazado — orderId: {} | monto: ${}", orderId, monto);
        }

        return repo.save(payment);
    }

    private boolean simularAprobacion(Double monto) {
        // Regla simulada: montos absurdamente altos se rechazan (posible fraude)
        return monto > 0 && monto < 500000;
    }

    public Payment getById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado: " + id));
    }

    public Payment getByOrderId(Long orderId) {
        return repo.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("No hay pago registrado para el pedido: " + orderId));
    }

    public List<Payment> getByCliente(Long clienteId) { return repo.findByClienteId(clienteId); }
    public List<Payment> getAll() { return repo.findAll(); }

    public Payment reembolsar(Long orderId) {
        log.info("Procesando reembolso — orderId: {}", orderId);
        Payment p = getByOrderId(orderId);
        if (p.getEstado() != Payment.Estado.APROBADO) {
            log.warn("No se puede reembolsar un pago en estado: {}", p.getEstado());
            throw new RuntimeException("Solo se pueden reembolsar pagos aprobados");
        }
        p.setEstado(Payment.Estado.REEMBOLSADO);
        Payment saved = repo.save(p);
        log.info("Reembolso procesado — orderId: {} | monto: ${}", orderId, p.getMonto());
        return saved;
    }
}
