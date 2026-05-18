package com.supermercado.simulador.domain.model;

import com.supermercado.simulador.domain.exception.DomainException;

import java.util.Objects;

public final class Cajera {

    private final String id;
    private final String nombre;

    public Cajera(String id, String nombre) {
        this.id = requireText(id, "El id de la cajera es obligatorio");
        this.nombre = requireText(nombre, "El nombre de la cajera es obligatorio");
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new DomainException(message);
        }
        return value.trim();
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Cajera cajera)) {
            return false;
        }
        return id.equals(cajera.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
