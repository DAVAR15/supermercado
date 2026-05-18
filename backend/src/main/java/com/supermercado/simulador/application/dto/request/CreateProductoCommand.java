package com.supermercado.simulador.application.dto.request;

import java.math.BigDecimal;

public final class CreateProductoCommand {

    private final String nombre;
    private final BigDecimal precio;
    private final long tiempoCobroMillis;

    public CreateProductoCommand(String nombre, BigDecimal precio, long tiempoCobroMillis) {
        this.nombre = nombre;
        this.precio = precio;
        this.tiempoCobroMillis = tiempoCobroMillis;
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
