package com.supermercado.simulador.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateCajeraHttpRequest(
        @NotBlank(message = "El nombre de la cajera es obligatorio")
        String nombre
) {
}
