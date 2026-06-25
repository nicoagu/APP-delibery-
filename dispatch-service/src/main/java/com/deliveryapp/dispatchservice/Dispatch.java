package com.deliveryapp.dispatchservice;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "dispatches")
public class Dispatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false, unique = true)
    private Long orderId;

    @Column(name = "repartidor_id")
    private Long repartidorId;

    @Column(name = "restaurant_lat")
    private Double restaurantLat;

    @Column(name = "restaurant_lng")
    private Double restaurantLng;

    @Column(name = "entrega_lat")
    private Double entregaLat;

    @Column(name = "entrega_lng")
    private Double entregaLng;

    @Enumerated(EnumType.STRING)
    private Estado estado = Estado.BUSCANDO;

    private Integer intentosAsignacion = 0;

    private LocalDateTime fechaCreacion = LocalDateTime.now();
    private LocalDateTime fechaAsignacion;

    public enum Estado { BUSCANDO, ASIGNADO, SIN_REPARTIDORES_DISPONIBLES }

    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getRepartidorId() { return repartidorId; }
    public void setRepartidorId(Long repartidorId) { this.repartidorId = repartidorId; }
    public Double getRestaurantLat() { return restaurantLat; }
    public void setRestaurantLat(Double r) { this.restaurantLat = r; }
    public Double getRestaurantLng() { return restaurantLng; }
    public void setRestaurantLng(Double r) { this.restaurantLng = r; }
    public Double getEntregaLat() { return entregaLat; }
    public void setEntregaLat(Double e) { this.entregaLat = e; }
    public Double getEntregaLng() { return entregaLng; }
    public void setEntregaLng(Double e) { this.entregaLng = e; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public Integer getIntentosAsignacion() { return intentosAsignacion; }
    public void setIntentosAsignacion(Integer i) { this.intentosAsignacion = i; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public LocalDateTime getFechaAsignacion() { return fechaAsignacion; }
    public void setFechaAsignacion(LocalDateTime f) { this.fechaAsignacion = f; }
}
