package com.supermercado.simulador.domain.model;

import com.supermercado.simulador.domain.exception.DomainException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public final class Cliente {

    private final String id;
    private final String nombre;
    private final List<ItemCarrito> items;

    public Cliente(String id, String nombre, List<ItemCarrito> items) {
        this.id = requireText(id, "El id del cliente es obligatorio");
        this.nombre = requireText(nombre, "El nombre del cliente es obligatorio");
        this.items = List.copyOf(requireItems(items));
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public List<ItemCarrito> getItems() {
        return items;
    }

    public BigDecimal calcularTotal() {
        return items.stream()
                .map(ItemCarrito::calcularTotalItem)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long calcularTiempoCobroMillis() {
        return items.stream()
                .mapToLong(ItemCarrito::calcularTiempoCobroMillisItem)
                .sum();
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new DomainException(message);
        }
        return value.trim();
    }

    private static List<ItemCarrito> requireItems(List<ItemCarrito> value) {
        if (value == null || value.isEmpty()) {
            throw new DomainException("El cliente debe tener al menos un ítem en el carrito");
        }
        if (value.stream().anyMatch(Objects::isNull)) {
            throw new DomainException("La lista de ítems no puede contener valores nulos");
        }
        return value;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Cliente cliente)) {
            return false;
        }
        return id.equals(cliente.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
