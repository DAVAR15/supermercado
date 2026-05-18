package com.supermercado.simulador.application.dto.request;

public final class CreateCajeraCommand {

    private final String nombre;

    public CreateCajeraCommand(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
