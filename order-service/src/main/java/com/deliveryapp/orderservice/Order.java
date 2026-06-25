package com.deliveryapp.orderservice;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String numeroOrden;       // ORD-00001

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(name = "restaurant_id", nullable = false)
    private Long restaurantId;

    @Column(name = "repartidor_id")
    private Long repartidorId;        // se asigna después

    @NotBlank
    private String direccionEntrega;

    private Double latitudEntrega;
    private Double longitudEntrega;

    @Column(nullable = false)
    private Double subtotal = 0.0;

    @Column(nullable = false)
    private Double costoEnvio = 0.0;

    @Column(nullable = false)
    private Double total = 0.0;

    @Enumerated(EnumType.STRING)
    private Estado estado = Estado.CREADO;

    private String notasCliente;

    private LocalDateTime fechaCreacion = LocalDateTime.now();
    private LocalDateTime fechaEntregaEstimada;
    private LocalDateTime fechaEntregaReal;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "order", orphanRemoval = true)
    private List<OrderItem> items;

    public enum Estado {
        CREADO,              // pedido generado desde el carrito
        PAGO_CONFIRMADO,      // payment-service autorizó el cobro
        ACEPTADO_RESTAURANTE, // restaurante confirmó que lo preparará
        EN_PREPARACION,
        LISTO_PARA_RECOGER,
        ASIGNADO_REPARTIDOR,
        EN_CAMINO,
        ENTREGADO,
        CANCELADO,
        RECHAZADO_RESTAURANTE
    }

    public Long getId() { return id; }
    public String getNumeroOrden() { return numeroOrden; }
    public void setNumeroOrden(String n) { this.numeroOrden = n; }
    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }
    public Long getRepartidorId() { return repartidorId; }
    public void setRepartidorId(Long repartidorId) { this.repartidorId = repartidorId; }
    public String getDireccionEntrega() { return direccionEntrega; }
    public void setDireccionEntrega(String d) { this.direccionEntrega = d; }
    public Double getLatitudEntrega() { return latitudEntrega; }
    public void setLatitudEntrega(Double l) { this.latitudEntrega = l; }
    public Double getLongitudEntrega() { return longitudEntrega; }
    public void setLongitudEntrega(Double l) { this.longitudEntrega = l; }
    public Double getSubtotal() { return subtotal; }
    public void setSubtotal(Double subtotal) { this.subtotal = subtotal; }
    public Double getCostoEnvio() { return costoEnvio; }
    public void setCostoEnvio(Double c) { this.costoEnvio = c; }
    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public String getNotasCliente() { return notasCliente; }
    public void setNotasCliente(String n) { this.notasCliente = n; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public LocalDateTime getFechaEntregaEstimada() { return fechaEntregaEstimada; }
    public void setFechaEntregaEstimada(LocalDateTime f) { this.fechaEntregaEstimada = f; }
    public LocalDateTime getFechaEntregaReal() { return fechaEntregaReal; }
    public void setFechaEntregaReal(LocalDateTime f) { this.fechaEntregaReal = f; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
}
