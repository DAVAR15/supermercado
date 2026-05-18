package com.supermercado.simulador.domain.model;

import com.supermercado.simulador.domain.exception.DomainException;

import java.math.BigDecimal;
import java.util.Objects;

public final class ItemCarrito {

    private final Producto producto;
    private final int cantidad;

    public ItemCarrito(Producto producto, int cantidad) {
        this.producto = requireProducto(producto);
        this.cantidad = requirePositiveQuantity(cantidad);
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal calcularTotalItem() {
        return producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));
    }

    public long calcularTiempoCobroMillisItem() {
        return producto.getTiempoCobroMillis() * cantidad;
    }

    private static Producto requireProducto(Producto producto) {
        if (producto == null) {
            throw new DomainException("El producto del item es obligatorio");
        }
        return producto;
    }

    private static int requirePositiveQuantity(int cantidad) {
        if (cantidad <= 0) {
            throw new DomainException("La cantidad debe ser mayor que cero");
        }
        return cantidad;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ItemCarrito that = (ItemCarrito) o;
        return producto.equals(that.producto);
    }

    @Override
    public int hashCode() {
        return Objects.hash(producto);
    }
}
