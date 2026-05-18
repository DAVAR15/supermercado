package com.supermercado.simulador.simulation.state;

import com.supermercado.simulador.domain.enums.SimulationStatus;

import java.util.List;

public final class SimulationSnapshot {

    private final SimulationStatus estado;
    private final int clientesPendientes;
    private final int clientesAtendidos;
    private final List<CajeraProgress> cajeras;

    public SimulationSnapshot(SimulationStatus estado, int clientesPendientes, int clientesAtendidos, List<CajeraProgress> cajeras) {
        this.estado = estado;
        this.clientesPendientes = clientesPendientes;
        this.clientesAtendidos = clientesAtendidos;
        this.cajeras = List.copyOf(cajeras);
    }

    public SimulationStatus getEstado() {
        return estado;
    }

    public int getClientesPendientes() {
        return clientesPendientes;
    }

    public int getClientesAtendidos() {
        return clientesAtendidos;
    }

    public List<CajeraProgress> getCajeras() {
        return cajeras;
    }
}
