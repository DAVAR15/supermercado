package com.supermercado.simulador.application.dto.request;

public final class ItemCarritoRequest {

    private final String productoId;
    private final int cantidad;

    public ItemCarritoRequest(String productoId, int cantidad) {
        this.productoId = productoId;
        this.cantidad = cantidad;
    }

    public String getProductoId() {
        return productoId;
    }

    public int getCantidad() {
        return cantidad;
    }
}
