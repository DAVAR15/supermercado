package com.supermercado.simulador.application.dto.request;

import java.util.List;

public final class FinalizeSaleCommand {

    private final String clienteId;
    private final String clienteNombre;
    private final String cajeraId;
    private final List<ItemCarritoRequest> items;

    public FinalizeSaleCommand(String clienteId, String clienteNombre, String cajeraId, List<ItemCarritoRequest> items) {
        this.clienteId = clienteId;
        this.clienteNombre = clienteNombre;
        this.cajeraId = cajeraId;
        this.items = List.copyOf(items);
    }

    public String getClienteId() {
        return clienteId;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public String getCajeraId() {
        return cajeraId;
    }

    public List<ItemCarritoRequest> getItems() {
        return items;
    }
}
