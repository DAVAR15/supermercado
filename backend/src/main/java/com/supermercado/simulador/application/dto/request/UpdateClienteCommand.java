package com.supermercado.simulador.application.dto.request;

import java.util.List;

public final class UpdateClienteCommand {

    private final String nombre;
    private final List<ItemCarritoRequest> items;

    public UpdateClienteCommand(String nombre, List<ItemCarritoRequest> items) {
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
