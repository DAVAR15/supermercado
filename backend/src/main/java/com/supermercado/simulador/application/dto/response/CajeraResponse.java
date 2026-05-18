package com.supermercado.simulador.application.dto.response;

public final class CajeraResponse {

    private final String id;
    private final String nombre;

    public CajeraResponse(String id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }
}
