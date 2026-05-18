package com.supermercado.simulador.simulation.engine;

import com.supermercado.simulador.domain.model.Cajera;
import com.supermercado.simulador.domain.model.Cliente;
import com.supermercado.simulador.simulation.state.SimulationSnapshot;

import java.time.Duration;
import java.util.List;

public interface SimulationEngine {

    void start(List<Cajera> cajeras, List<Cliente> clientes);

    void stop();

    SimulationSnapshot getSnapshot();

    boolean awaitCompletion(Duration timeout);

    void assignCliente(String cajeraId, Cliente cliente);
}
