package com.deliveryapp.authservice.dto;

public record TokenValidationDTO(
    boolean valid,
    String email,
    String role,
    Long userId
) {}
