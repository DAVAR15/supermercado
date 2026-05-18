package com.supermercado.simulador.application.dto.request;

import java.util.List;

public final class CreateClienteCommand {

    private final String nombre;
    private final List<ItemCarritoRequest> items;

    public CreateClienteCommand(String nombre, List<ItemCarritoRequest> items) {
        this.nombre = nombre;
        this.items = List.copyOf(items);
    }

    public String getNombre() {
        return nombre;
    }

    public List<ItemCarritoRequest> getItems() {
        return items;
    }
}
