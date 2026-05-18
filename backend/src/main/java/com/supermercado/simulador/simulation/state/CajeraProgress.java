package com.supermercado.simulador.simulation.state;

public final class CajeraProgress {

    private final String cajeraId;
    private final String cajeraNombre;
    private final CajeraState estado;
    private final String clienteActualId;
    private final int clientesAtendidos;
    private final int itemsTotalesCliente;
    private final int itemsProcesadosCliente;

    public CajeraProgress(
            String cajeraId,
            String cajeraNombre,
            CajeraState estado,
            String clienteActualId,
            int clientesAtendidos,
            int itemsTotalesCliente,
            int itemsProcesadosCliente
    ) {
        this.cajeraId = cajeraId;
        this.cajeraNombre = cajeraNombre;
        this.estado = estado;
        this.clienteActualId = clienteActualId;
        this.clientesAtendidos = clientesAtendidos;
        this.itemsTotalesCliente = itemsTotalesCliente;
        this.itemsProcesadosCliente = itemsProcesadosCliente;
    }

    public String getCajeraId() {
        return cajeraId;
    }

    public String getCajeraNombre() {
        return cajeraNombre;
    }

    public CajeraState getEstado() {
        return estado;
    }

    public String getClienteActualId() {
        return clienteActualId;
    }

    public int getClientesAtendidos() {
        return clientesAtendidos;
    }

    public int getItemsTotalesCliente() {
        return itemsTotalesCliente;
    }

    public int getItemsProcesadosCliente() {
        return itemsProcesadosCliente;
    }
}
