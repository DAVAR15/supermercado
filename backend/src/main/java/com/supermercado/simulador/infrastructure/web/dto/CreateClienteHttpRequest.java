package com.supermercado.simulador.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CreateClienteHttpRequest(
        @NotBlank(message = "El nombre del cliente es obligatorio")
        String nombre,

        @NotEmpty(message = "El cliente debe tener al menos un ítem en el carrito")
        List<ItemCarritoHttpRequest> items
) {
}
