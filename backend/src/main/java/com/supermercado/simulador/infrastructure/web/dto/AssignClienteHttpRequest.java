package com.supermercado.simulador.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;

public record AssignClienteHttpRequest(
        String cajeraId,

        @NotBlank(message = "El id del cliente es obligatorio")
        String clienteId
) {
}
