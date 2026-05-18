package com.supermercado.simulador.infrastructure.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record UpdateProductoHttpRequest(
        @NotBlank(message = "El nombre del producto es obligatorio")
        String nombre,

        @NotNull(message = "El precio del producto es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio del producto debe ser mayor que cero")
        BigDecimal precio,

        @Min(value = 1, message = "El tiempo de cobro debe ser mayor que cero")
        long tiempoCobroMillis
) {
}
