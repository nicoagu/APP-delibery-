package com.deliveryapp.userservice.dto;

import com.deliveryapp.userservice.UserProfile;

public record UserProfileResponseDTO(
    Long id,
    Long authUserId,
    String nombres,
    String apellidos,
    String telefono,
    String direccion,
    Double latitud,
    Double longitud,
    UserProfile.Role role,
    String vehiculo,
    String placaVehiculo,
    Boolean disponible,
    Double calificacionPromedio,
    String nombreCompleto
) {
    public static UserProfileResponseDTO from(UserProfile p) {
        return new UserProfileResponseDTO(p.getId(), p.getAuthUserId(), p.getNombres(),
            p.getApellidos(), p.getTelefono(), p.getDireccion(), p.getLatitud(), p.getLongitud(),
            p.getRole(), p.getVehiculo(), p.getPlacaVehiculo(), p.getDisponible(),
            p.getCalificacionPromedio(), p.getNombres() + " " + p.getApellidos());
    }
}
