package com.supermercado.simulador.domain.model;

import com.supermercado.simulador.domain.enums.Rol;
import com.supermercado.simulador.domain.exception.DomainException;

import java.util.Objects;

public final class Usuario {

    private final String id;
    private final String username;
    private final String passwordHash;
    private final Rol rol;

    public Usuario(String id, String username, String passwordHash, Rol rol) {
        this.id = requireText(id, "El id del usuario es obligatorio");
        this.username = requireText(username, "El username del usuario es obligatorio");
        this.passwordHash = requireText(passwordHash, "El password hash del usuario es obligatorio");
        this.rol = requireRole(rol);
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Rol getRol() {
        return rol;
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new DomainException(message);
        }
        return value.trim();
    }

    private static Rol requireRole(Rol value) {
        if (value == null) {
            throw new DomainException("El rol del usuario es obligatorio");
        }
        return value;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Usuario usuario)) {
            return false;
        }
        return id.equals(usuario.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
