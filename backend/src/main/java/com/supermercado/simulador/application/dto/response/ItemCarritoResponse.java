package com.supermercado.simulador.application.dto.response;

import java.math.BigDecimal;

public final class ItemCarritoResponse {

    private final ProductoResponse producto;
    private final int cantidad;
    private final BigDecimal totalItem;
    private final long tiempoCobroMillisItem;

    public ItemCarritoResponse(ProductoResponse producto, int cantidad, BigDecimal totalItem, long tiempoCobroMillisItem) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.totalItem = totalItem;
        this.tiempoCobroMillisItem = tiempoCobroMillisItem;
    }

    public ProductoResponse getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getTotalItem() {
        return totalItem;
    }

    public long getTiempoCobroMillisItem() {
        return tiempoCobroMillisItem;
    }
}
