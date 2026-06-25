package com.deliveryapp.restaurantservice.dto;

import com.deliveryapp.restaurantservice.Restaurant;
import java.time.LocalTime;

public record RestaurantResponseDTO(
    Long id,
    Long ownerAuthUserId,
    String nombre,
    String categoria,
    String descripcion,
    String direccion,
    Double latitud,
    Double longitud,
    Double radioCoberturaKm,
    LocalTime horaApertura,
    LocalTime horaCierre,
    Double costoEnvio,
    Double pedidoMinimo,
    Restaurant.Estado estado
) {
    public static RestaurantResponseDTO from(Restaurant r) {
        return new RestaurantResponseDTO(r.getId(), r.getOwnerAuthUserId(), r.getNombre(),
            r.getCategoria(), r.getDescripcion(), r.getDireccion(), r.getLatitud(), r.getLongitud(),
            r.getRadioCoberturaKm(), r.getHoraApertura(), r.getHoraCierre(),
            r.getCostoEnvio(), r.getPedidoMinimo(), r.getEstado());
    }
}
