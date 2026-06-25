package com.deliveryapp.trackingservice.dto;

import jakarta.validation.constraints.NotNull;

public record LocationUpdateDTO(
    @NotNull(message = "La latitud es obligatoria") Double latitud,
    @NotNull(message = "La longitud es obligatoria") Double longitud
) {}
