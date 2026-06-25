package com.deliveryapp.authservice.dto;

public record TokenResponseDTO(
    String token,
    String email,
    String role,
    long expiresIn
) {}
