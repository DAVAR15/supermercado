package com.supermercado.simulador.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateCajeraHttpRequest(
        @NotBlank(message = "El nombre de la cajera es obligatorio")
        String nombre
) {
}
