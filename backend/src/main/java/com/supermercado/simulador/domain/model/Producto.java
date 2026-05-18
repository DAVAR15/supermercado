package com.supermercado.simulador.domain.model;

import com.supermercado.simulador.domain.exception.DomainException;

import java.math.BigDecimal;
import java.util.Objects;

public final class Producto {

    private final String id;
    private final String nombre;
    private final BigDecimal precio;
    private final long tiempoCobroMillis;

    public Producto(String id, String nombre, BigDecimal precio, long tiempoCobroMillis) {
        this.id = requireText(id, "El id del producto es obligatorio");
        this.nombre = requireText(nombre, "El nombre del producto es obligatorio");
        this.precio = requirePositivePrice(precio);
        this.tiempoCobroMillis = requirePositiveTime(tiempoCobroMillis);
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

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new DomainException(message);
        }
        return value.trim();
    }

    private static BigDecimal requirePositivePrice(BigDecimal value) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainException("El precio del producto debe ser mayor que cero");
        }
        return value;
    }

    private static long requirePositiveTime(long value) {
        if (value <= 0) {
            throw new DomainException("El tiempo de cobro debe ser mayor que cero");
        }
        return value;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Producto producto)) {
            return false;
        }
        return id.equals(producto.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
