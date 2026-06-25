package com.deliveryapp.userservice;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "user_profiles")
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "auth_user_id", unique = true, nullable = false)
    private Long authUserId;

    @NotBlank
    private String nombres;

    @NotBlank
    private String apellidos;

    @Pattern(regexp = "\\d{8,12}")
    private String telefono;

    private String direccion;

    @Column(name = "latitud")
    private Double latitud;

    @Column(name = "longitud")
    private Double longitud;

    @Enumerated(EnumType.STRING)
    private Role role;

    // Solo para REPARTIDOR
    private String vehiculo;          // moto, bicicleta, auto
    private String placaVehiculo;

    @Column(name = "disponible")
    private Boolean disponible;       // solo aplica a REPARTIDOR

    @Column(name = "calificacion_promedio")
    private Double calificacionPromedio = 5.0;

    public enum Role { ADMIN, CLIENTE, REPARTIDOR, RESTAURANTE }

    public Long getId() { return id; }
    public Long getAuthUserId() { return authUserId; }
    public void setAuthUserId(Long authUserId) { this.authUserId = authUserId; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public Double getLatitud() { return latitud; }
    public void setLatitud(Double latitud) { this.latitud = latitud; }
    public Double getLongitud() { return longitud; }
    public void setLongitud(Double longitud) { this.longitud = longitud; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public String getVehiculo() { return vehiculo; }
    public void setVehiculo(String vehiculo) { this.vehiculo = vehiculo; }
    public String getPlacaVehiculo() { return placaVehiculo; }
    public void setPlacaVehiculo(String placaVehiculo) { this.placaVehiculo = placaVehiculo; }
    public Boolean getDisponible() { return disponible; }
    public void setDisponible(Boolean disponible) { this.disponible = disponible; }
    public Double getCalificacionPromedio() { return calificacionPromedio; }
    public void setCalificacionPromedio(Double c) { this.calificacionPromedio = c; }
}
