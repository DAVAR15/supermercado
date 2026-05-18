package com.supermercado.simulador.infrastructure.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record FinalizeSaleHttpRequest(
        String clienteId,
        String clienteNombre,
        String cajeraId,

        @NotEmpty(message = "La venta debe tener al menos un item")
        List<@Valid ItemCarritoHttpRequest> items
) {
}
