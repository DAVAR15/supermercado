package com.supermercado.simulador.application.port.in;

import com.supermercado.simulador.simulation.state.SimulationSnapshot;

public interface SimulationUseCase {

    void start();

    void stop();

    SimulationSnapshot getSnapshot();
    
    void assignCliente(String cajeraId, String clienteId);

    com.supermercado.simulador.application.dto.response.TicketResponse finalizeSale(
            com.supermercado.simulador.application.dto.request.FinalizeSaleCommand command
    );

    java.util.List<com.supermercado.simulador.application.dto.response.TicketResponse> getReport();
}
