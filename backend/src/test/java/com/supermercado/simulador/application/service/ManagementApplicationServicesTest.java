package com.supermercado.simulador.application.service;

import com.supermercado.simulador.application.dto.request.CreateCajeraCommand;
import com.supermercado.simulador.application.dto.request.CreateClienteCommand;
import com.supermercado.simulador.application.dto.request.CreateProductoCommand;
import com.supermercado.simulador.application.dto.request.FinalizeSaleCommand;
import com.supermercado.simulador.application.dto.request.ItemCarritoRequest;
import com.supermercado.simulador.application.dto.response.CajeraResponse;
import com.supermercado.simulador.application.dto.response.ClienteResponse;
import com.supermercado.simulador.application.dto.response.ProductoResponse;
import com.supermercado.simulador.application.dto.response.TicketResponse;
import com.supermercado.simulador.application.exception.ApplicationException;
import com.supermercado.simulador.application.port.out.IdGenerator;
import com.supermercado.simulador.infrastructure.persistence.memory.InMemoryCajeraRepository;
import com.supermercado.simulador.infrastructure.persistence.memory.InMemoryClienteRepository;
import com.supermercado.simulador.infrastructure.persistence.memory.InMemoryProductoRepository;
import com.supermercado.simulador.infrastructure.persistence.memory.InMemoryTicketRepository;
import com.supermercado.simulador.simulation.engine.SupermarketSimulationEngine;
import com.supermercado.simulador.simulation.state.SimulationSnapshot;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ManagementApplicationServicesTest {

    @Test
    void shouldCreateProductsClientsAndCashiersThroughUseCases() {
        TestContext context = new TestContext();

        ProductoResponse arroz = context.productoService.create(new CreateProductoCommand(
                "Arroz",
                BigDecimal.valueOf(2500),
                25
        ));
        ProductoResponse leche = context.productoService.create(new CreateProductoCommand(
                "Leche",
                BigDecimal.valueOf(4000),
                25
        ));
        ClienteResponse cliente = context.clienteService.create(new CreateClienteCommand(
                "Daniel",
                List.of(new ItemCarritoRequest(arroz.getId(), 1), new ItemCarritoRequest(leche.getId(), 1))
        ));
        CajeraResponse cajera = context.cajeraService.create(new CreateCajeraCommand("Ana"));

        assertThat(context.productoService.findAll()).hasSize(2);
        assertThat(context.clienteService.findAll()).hasSize(1);
        assertThat(context.cajeraService.findAll()).hasSize(1);
        assertThat(cliente.getTotal()).isEqualByComparingTo(BigDecimal.valueOf(6500));
        assertThat(cliente.getTiempoCobroMillis()).isEqualTo(50);
        assertThat(cajera.getNombre()).isEqualTo("Ana");
    }

    @Test
    void shouldRejectClientWhenProductDoesNotExist() {
        TestContext context = new TestContext();

        assertThatThrownBy(() -> context.clienteService.create(new CreateClienteCommand(
                "Daniel",
                List.of(new ItemCarritoRequest("producto-inexistente", 1))
        )))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("Producto no encontrado: producto-inexistente");
    }

    @Test
    void shouldPrepareDataAndRegisterSaleThroughApplicationServices() {
        TestContext context = new TestContext();
        ProductoResponse producto = context.productoService.create(new CreateProductoCommand(
                "Pan",
                BigDecimal.valueOf(1800),
                20
        ));
        ClienteResponse cliente = context.clienteService.create(new CreateClienteCommand(
                "Cliente 1",
                List.of(new ItemCarritoRequest(producto.getId(), 2))
        ));
        CajeraResponse cajera = context.cajeraService.create(new CreateCajeraCommand("Ana"));
        context.cajeraService.create(new CreateCajeraCommand("Luisa"));

        TicketResponse ticket = context.simulationService.finalizeSale(new FinalizeSaleCommand(
                cliente.getId(),
                cliente.getNombre(),
                cajera.getId(),
                List.of(new ItemCarritoRequest(producto.getId(), 2))
        ));
        SimulationSnapshot snapshot = context.simulationService.getSnapshot();

        assertThat(ticket.total()).isEqualByComparingTo(BigDecimal.valueOf(3600));
        assertThat(ticket.tiempoTotalMillis()).isEqualTo(90_040);
        assertThat(snapshot.getClientesAtendidos()).isEqualTo(1);
        assertThat(context.ticketRepository.findAll()).hasSize(1);
    }

    private static final class TestContext {

        private final InMemoryClienteRepository clienteRepository = new InMemoryClienteRepository();
        private final InMemoryCajeraRepository cajeraRepository = new InMemoryCajeraRepository();
        private final InMemoryProductoRepository productoRepository = new InMemoryProductoRepository();
        private final InMemoryTicketRepository ticketRepository = new InMemoryTicketRepository();
        private final IdGenerator idGenerator = new SequentialIdGenerator();
        private final SupermarketSimulationEngine engine = new SupermarketSimulationEngine(ticketRepository);
        private final ProductoApplicationService productoService = new ProductoApplicationService(productoRepository, idGenerator);
        private final ClienteApplicationService clienteService = new ClienteApplicationService(
                clienteRepository,
                productoRepository,
                idGenerator
        );
        private final CajeraApplicationService cajeraService = new CajeraApplicationService(cajeraRepository, idGenerator);
        private final SimulationApplicationService simulationService = new SimulationApplicationService(
                clienteRepository,
                cajeraRepository,
                productoRepository,
                engine,
                ticketRepository
        );
    }

    private static final class SequentialIdGenerator implements IdGenerator {

        private final AtomicInteger sequence = new AtomicInteger(0);

        @Override
        public String generate() {
            return "id-" + sequence.incrementAndGet();
        }
    }
}
