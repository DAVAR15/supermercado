package com.supermercado.simulador.simulation.engine;

import com.supermercado.simulador.domain.enums.SimulationStatus;
import com.supermercado.simulador.domain.model.Cajera;
import com.supermercado.simulador.domain.model.Cliente;
import com.supermercado.simulador.domain.model.ItemCarrito;
import com.supermercado.simulador.domain.model.Producto;
import com.supermercado.simulador.infrastructure.persistence.memory.InMemoryTicketRepository;
import com.supermercado.simulador.simulation.state.SimulationSnapshot;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SupermarketSimulationEngineTest {

    @Test
    void shouldProcessAllClientsWithConcurrentCashiers() {
        InMemoryTicketRepository ticketRepository = new InMemoryTicketRepository();
        SupermarketSimulationEngine engine = new SupermarketSimulationEngine(ticketRepository);

        List<Cajera> cajeras = List.of(
                new Cajera("cajera-1", "Ana"),
                new Cajera("cajera-2", "Luisa")
        );
        List<Cliente> clientes = List.of(
                cliente("cliente-1", 50),
                cliente("cliente-2", 50),
                cliente("cliente-3", 50)
        );

        engine.start(cajeras, clientes);

        boolean completed = engine.awaitCompletion(Duration.ofSeconds(2));
        SimulationSnapshot snapshot = engine.getSnapshot();

        assertThat(completed).isTrue();
        assertThat(snapshot.getEstado()).isEqualTo(SimulationStatus.COMPLETED);
        assertThat(snapshot.getClientesPendientes()).isZero();
        assertThat(snapshot.getClientesAtendidos()).isEqualTo(3);
        assertThat(ticketRepository.findAll()).hasSize(3);
    }

    @Test
    void shouldExposeCashierProgressInSnapshot() {
        InMemoryTicketRepository ticketRepository = new InMemoryTicketRepository();
        SupermarketSimulationEngine engine = new SupermarketSimulationEngine(ticketRepository);

        engine.start(
                List.of(new Cajera("cajera-1", "Ana")),
                List.of(cliente("cliente-1", 20))
        );

        boolean completed = engine.awaitCompletion(Duration.ofSeconds(2));
        SimulationSnapshot snapshot = engine.getSnapshot();

        assertThat(completed).isTrue();
        assertThat(snapshot.getCajeras()).hasSize(1);
        assertThat(snapshot.getCajeras().get(0).getCajeraId()).isEqualTo("cajera-1");
        assertThat(snapshot.getCajeras().get(0).getClientesAtendidos()).isEqualTo(1);
    }

    @Test
    void shouldKeepCashiersAvailableWhenStartedWithoutInitialClients() {
        InMemoryTicketRepository ticketRepository = new InMemoryTicketRepository();
        SupermarketSimulationEngine engine = new SupermarketSimulationEngine(ticketRepository);

        engine.start(List.of(new Cajera("cajera-1", "Ana")), List.of());

        boolean completed = engine.awaitCompletion(Duration.ofMillis(250));
        SimulationSnapshot snapshot = engine.getSnapshot();

        assertThat(completed).isFalse();
        assertThat(snapshot.getEstado()).isEqualTo(SimulationStatus.RUNNING);

        engine.stop();
    }

    private Cliente cliente(String id, long tiempoCobroMillis) {
        Producto producto = new Producto(
                "producto-" + id,
                "Producto " + id,
                BigDecimal.valueOf(1000),
                tiempoCobroMillis
        );
        return new Cliente(id, "Cliente " + id, List.of(new ItemCarrito(producto, 1)));
    }
}
