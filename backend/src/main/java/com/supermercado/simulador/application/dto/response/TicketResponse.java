package com.supermercado.simulador.application.dto.response;

import java.math.BigDecimal;
import java.time.Instant;

public record TicketResponse(
                String id,
                String clienteNombre,
                String cajeraNombre,
                BigDecimal total,
                long tiempoTotalMillis,
                Instant inicioCobro,
                Instant finCobro,
                java.util.List<ItemCarritoResponse> items) {
}
