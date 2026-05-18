package com.supermercado.simulador.application.dto.request;

public final class UpdateCajeraCommand {

    private final String nombre;

    public UpdateCajeraCommand(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
