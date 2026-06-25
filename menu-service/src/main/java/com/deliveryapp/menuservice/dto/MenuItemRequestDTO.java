package com.deliveryapp.menuservice.dto;

import jakarta.validation.constraints.*;

public record MenuItemRequestDTO(
    @NotNull(message = "restaurantId es obligatorio") Long restaurantId,
    @NotBlank(message = "El nombre es obligatorio") String nombre,
    String descripcion,
    @NotBlank(message = "La categoría es obligatoria") String categoria,
    @Positive(message = "El precio debe ser positivo") Double precio,
    String imagenUrl,
    @Min(value = 0, message = "El stock no puede ser negativo") Integer stockDiario
) {}
