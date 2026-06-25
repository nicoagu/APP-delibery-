package com.deliveryapp.restaurantservice.dto;

import jakarta.validation.constraints.*;
import java.time.LocalTime;

public record RestaurantRequestDTO(
    @NotNull(message = "ownerAuthUserId es obligatorio") Long ownerAuthUserId,
    @NotBlank(message = "El nombre es obligatorio") String nombre,
    @NotBlank(message = "La categoría es obligatoria") String categoria,
    String descripcion,
    @NotBlank(message = "La dirección es obligatoria") String direccion,
    Double latitud,
    Double longitud,
    @Positive(message = "El radio de cobertura debe ser positivo") Double radioCoberturaKm,
    LocalTime horaApertura,
    LocalTime horaCierre,
    @Min(value = 0, message = "El costo de envío no puede ser negativo") Double costoEnvio,
    @Min(value = 0, message = "El pedido mínimo no puede ser negativo") Double pedidoMinimo
) {}
