package com.deliveryapp.reviewservice;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false, unique = true)
    private Long orderId;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(name = "restaurant_id", nullable = false)
    private Long restaurantId;

    @Column(name = "repartidor_id")
    private Long repartidorId;

    @Min(1) @Max(5)
    @Column(name = "calificacion_restaurante", nullable = false)
    private Integer calificacionRestaurante;

    @Min(1) @Max(5)
    @Column(name = "calificacion_repartidor")
    private Integer calificacionRepartidor;

    private String comentario;

    private LocalDateTime fechaCreacion = LocalDateTime.now();

    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }
    public Long getRepartidorId() { return repartidorId; }
    public void setRepartidorId(Long repartidorId) { this.repartidorId = repartidorId; }
    public Integer getCalificacionRestaurante() { return calificacionRestaurante; }
    public void setCalificacionRestaurante(Integer c) { this.calificacionRestaurante = c; }
    public Integer getCalificacionRepartidor() { return calificacionRepartidor; }
    public void setCalificacionRepartidor(Integer c) { this.calificacionRepartidor = c; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
}
