package com.supermercado.simulador.application.dto.response;

import java.math.BigDecimal;

public final class ProductoResponse {

    private final String id;
    private final String nombre;
    private final BigDecimal precio;
    private final long tiempoCobroMillis;

    public ProductoResponse(String id, String nombre, BigDecimal precio, long tiempoCobroMillis) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.tiempoCobroMillis = tiempoCobroMillis;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public long getTiempoCobroMillis() {
        return tiempoCobroMillis;
    }
}
