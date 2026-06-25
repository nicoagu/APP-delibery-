package com.deliveryapp.restaurantservice;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalTime;

@Entity
@Table(name = "restaurants")
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_auth_user_id", nullable = false)
    private Long ownerAuthUserId;   // referencia al usuario con rol RESTAURANTE

    @NotBlank
    private String nombre;

    @NotBlank
    private String categoria;       // comida rápida, italiana, sushi, etc.

    private String descripcion;

    @NotBlank
    private String direccion;

    @Column(name = "latitud")
    private Double latitud;

    @Column(name = "longitud")
    private Double longitud;

    @Column(name = "radio_cobertura_km")
    private Double radioCoberturaKm = 5.0;

    private LocalTime horaApertura;
    private LocalTime horaCierre;

    @Min(0)
    private Double costoEnvio = 0.0;

    @Min(0)
    private Double pedidoMinimo = 0.0;

    @Enumerated(EnumType.STRING)
    private Estado estado = Estado.ABIERTO;

    @Column(nullable = false)
    private boolean activo = true;

    public enum Estado { ABIERTO, CERRADO, OCUPADO }

    public Long getId() { return id; }
    public Long getOwnerAuthUserId() { return ownerAuthUserId; }
    public void setOwnerAuthUserId(Long o) { this.ownerAuthUserId = o; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }
    public Double getLongitud() { return longitud; }
    public void setLongitud(Double longitud) { this.longitud = longitud; }
    public Double getRadioCoberturaKm() { return radioCoberturaKm; }
    public void setRadioCoberturaKm(Double r) { this.radioCoberturaKm = r; }
    public LocalTime getHoraApertura() { return horaApertura; }
    public void setHoraApertura(LocalTime h) { this.horaApertura = h; }
    public LocalTime getHoraCierre() { return horaCierre; }
    public void setHoraCierre(LocalTime h) { this.horaCierre = h; }
    public Double getCostoEnvio() { return costoEnvio; }
    public void setCostoEnvio(Double c) { this.costoEnvio = c; }
    public Double getPedidoMinimo() { return pedidoMinimo; }
    public void setPedidoMinimo(Double p) { this.pedidoMinimo = p; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
