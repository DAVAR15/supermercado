package com.supermercado.simulador.application.dto.response;

import java.math.BigDecimal;
import java.util.List;

public final class ClienteResponse {

    private final String id;
    private final String nombre;
    private final List<ItemCarritoResponse> items;
    private final BigDecimal total;
    private final long tiempoCobroMillis;

    public ClienteResponse(String id, String nombre, List<ItemCarritoResponse> items, BigDecimal total, long tiempoCobroMillis) {
        this.id = id;
        this.nombre = nombre;
        this.items = List.copyOf(items);
        this.total = total;
        this.tiempoCobroMillis = tiempoCobroMillis;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public List<ItemCarritoResponse> getItems() {
        return items;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public long getTiempoCobroMillis() {
        return tiempoCobroMillis;
    }
}
