package com.deliveryapp.trackingservice;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tracking_sessions")
public class TrackingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false, unique = true)
    private Long orderId;

    @Column(name = "repartidor_id", nullable = false)
    private Long repartidorId;

    private Double latitudActual;
    private Double longitudActual;

    @Column(name = "eta_minutos")
    private Integer etaMinutos;

    @Enumerated(EnumType.STRING)
    private Estado estado = Estado.ACTIVO;

    private LocalDateTime fechaInicio = LocalDateTime.now();
    private LocalDateTime ultimaActualizacion = LocalDateTime.now();

    public enum Estado { ACTIVO, FINALIZADO }

    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getRepartidorId() { return repartidorId; }
    public void setRepartidorId(Long repartidorId) { this.repartidorId = repartidorId; }
    public Double getLatitudActual() { return latitudActual; }
    public void setLatitudActual(Double l) { this.latitudActual = l; }
    public Double getLongitudActual() { return longitudActual; }
    public void setLongitudActual(Double l) { this.longitudActual = l; }
    public Integer getEtaMinutos() { return etaMinutos; }
    public void setEtaMinutos(Integer e) { this.etaMinutos = e; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public LocalDateTime getFechaInicio() { return fechaInicio; }
    public LocalDateTime getUltimaActualizacion() { return ultimaActualizacion; }
    public void setUltimaActualizacion(LocalDateTime u) { this.ultimaActualizacion = u; }
}
