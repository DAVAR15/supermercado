package com.supermercado.simulador.application.service;

import com.supermercado.simulador.application.exception.ApplicationException;
import com.supermercado.simulador.infrastructure.persistence.memory.InMemoryCajeraRepository;
import com.supermercado.simulador.infrastructure.persistence.memory.InMemoryClienteRepository;
import com.supermercado.simulador.infrastructure.persistence.memory.InMemoryProductoRepository;
import com.supermercado.simulador.infrastructure.persistence.memory.InMemoryTicketRepository;
import com.supermercado.simulador.simulation.engine.SupermarketSimulationEngine;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SimulationApplicationServiceTest {

    @Test
    void shouldRejectStartWithoutClientsAndCashiers() {
        SimulationApplicationService service = new SimulationApplicationService(
                new InMemoryClienteRepository(),
                new InMemoryCajeraRepository(),
                new InMemoryProductoRepository(),
                new SupermarketSimulationEngine(new InMemoryTicketRepository()),
                new InMemoryTicketRepository()
        );

        assertThatThrownBy(service::start)
                .isInstanceOf(ApplicationException.class)
                .hasMessage("No hay cajeras para iniciar la simulacion");
    }
}
