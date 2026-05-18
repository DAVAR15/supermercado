package com.supermercado.simulador.infrastructure.security.dto;

public record LoginResponse(
        String tokenType,
        String accessToken,
        String username,
        String role
) {
}
