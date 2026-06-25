package com.deliveryapp.paymentservice;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false, unique = true)
    private Long orderId;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Positive
    @Column(nullable = false)
    private Double monto;

    @Column(name = "comision_plataforma")
    private Double comisionPlataforma;   // 15% del monto, ganancia de la app

    @Column(name = "monto_restaurante")
    private Double montoRestaurante;     // lo que recibe el restaurante

    @Enumerated(EnumType.STRING)
    private Estado estado = Estado.PENDIENTE;

    @Enumerated(EnumType.STRING)
    private MetodoPago metodoPago = MetodoPago.TARJETA;

    private LocalDateTime fechaPago = LocalDateTime.now();

    public enum Estado { PENDIENTE, APROBADO, RECHAZADO, REEMBOLSADO }
    public enum MetodoPago { TARJETA, EFECTIVO, BILLETERA_DIGITAL }

    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public Double getMonto() { return monto; }
    public void setMonto(Double monto) { this.monto = monto; }
    public Double getComisionPlataforma() { return comisionPlataforma; }
    public void setComisionPlataforma(Double c) { this.comisionPlataforma = c; }
    public Double getMontoRestaurante() { return montoRestaurante; }
    public void setMontoRestaurante(Double m) { this.montoRestaurante = m; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public MetodoPago getMetodoPago() { return metodoPago; }
    public void setMetodoPago(MetodoPago m) { this.metodoPago = m; }
    public LocalDateTime getFechaPago() { return fechaPago; }
}
