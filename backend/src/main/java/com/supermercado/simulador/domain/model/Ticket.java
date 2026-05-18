package com.supermercado.simulador.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class Ticket {

    private final String id;
    private final String clienteId;
    private final String clienteNombre;
    private final String cajeraId;
    private final String cajeraNombre;
    private final BigDecimal total;
    private final Instant inicioCobro;
    private final Instant finCobro;
    private final List<ItemCarrito> items;

    public Ticket(String id, String clienteId, String cajeraId, BigDecimal total, Instant inicioCobro, Instant finCobro) {
        this(id, clienteId, null, cajeraId, null, total, inicioCobro, finCobro, List.of());
    }

    public Ticket(
            String id,
            String clienteId,
            String clienteNombre,
            String cajeraId,
            String cajeraNombre,
            BigDecimal total,
            Instant inicioCobro,
            Instant finCobro,
            List<ItemCarrito> items
    ) {
        this.id = id;
        this.clienteId = clienteId;
        this.clienteNombre = clienteNombre;
        this.cajeraId = cajeraId;
        this.cajeraNombre = cajeraNombre;
        this.total = total;
        this.inicioCobro = inicioCobro;
        this.finCobro = finCobro;
        this.items = List.copyOf(items == null ? List.of() : items);
    }

    public String getId() {
        return id;
    }

    public String getClienteId() {
        return clienteId;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public String getCajeraId() {
        return cajeraId;
    }

    public String getCajeraNombre() {
        return cajeraNombre;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public Instant getInicioCobro() {
        return inicioCobro;
    }

    public Instant getFinCobro() {
        return finCobro;
    }

    public List<ItemCarrito> getItems() {
        return items;
    }
}
