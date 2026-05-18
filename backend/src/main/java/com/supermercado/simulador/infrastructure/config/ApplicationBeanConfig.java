package com.supermercado.simulador.infrastructure.config;

import com.supermercado.simulador.application.port.out.CajeraRepository;
import com.supermercado.simulador.application.port.out.ClienteRepository;
import com.supermercado.simulador.application.port.out.IdGenerator;
import com.supermercado.simulador.application.port.out.ProductoRepository;
import com.supermercado.simulador.application.port.out.TicketRepository;
import com.supermercado.simulador.application.port.out.UsuarioRepository;
import com.supermercado.simulador.application.service.CajeraApplicationService;
import com.supermercado.simulador.application.service.ClienteApplicationService;
import com.supermercado.simulador.application.service.ProductoApplicationService;
import com.supermercado.simulador.application.service.SimulationApplicationService;
import com.supermercado.simulador.infrastructure.identity.UuidGenerator;
import com.supermercado.simulador.infrastructure.persistence.memory.InMemoryCajeraRepository;
import com.supermercado.simulador.infrastructure.persistence.memory.InMemoryClienteRepository;
import com.supermercado.simulador.infrastructure.persistence.memory.InMemoryProductoRepository;
import com.supermercado.simulador.infrastructure.persistence.memory.InMemoryTicketRepository;
import com.supermercado.simulador.infrastructure.persistence.memory.InMemoryUsuarioRepository;
import com.supermercado.simulador.simulation.engine.SimulationEngine;
import com.supermercado.simulador.simulation.engine.SupermarketSimulationEngine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationBeanConfig {

    @Bean
    public ClienteRepository clienteRepository() {
        return new InMemoryClienteRepository();
    }

    @Bean
    public CajeraRepository cajeraRepository() {
        return new InMemoryCajeraRepository();
    }

    @Bean
    public ProductoRepository productoRepository() {
        return new InMemoryProductoRepository();
    }

    @Bean
    public TicketRepository ticketRepository() {
        return new InMemoryTicketRepository();
    }

    @Bean
    public UsuarioRepository usuarioRepository() {
        return new InMemoryUsuarioRepository();
    }

    @Bean
    public IdGenerator idGenerator() {
        return new UuidGenerator();
    }

    @Bean
    public SimulationEngine simulationEngine(TicketRepository ticketRepository) {
        return new SupermarketSimulationEngine(ticketRepository);
    }

    @Bean
    public ProductoApplicationService productoApplicationService(
            ProductoRepository productoRepository,
            IdGenerator idGenerator
    ) {
        return new ProductoApplicationService(productoRepository, idGenerator);
    }

    @Bean
    public ClienteApplicationService clienteApplicationService(
            ClienteRepository clienteRepository,
            ProductoRepository productoRepository,
            IdGenerator idGenerator
    ) {
        return new ClienteApplicationService(clienteRepository, productoRepository, idGenerator);
    }

    @Bean
    public CajeraApplicationService cajeraApplicationService(
            CajeraRepository cajeraRepository,
            IdGenerator idGenerator
    ) {
        return new CajeraApplicationService(cajeraRepository, idGenerator);
    }

    @Bean
    public SimulationApplicationService simulationApplicationService(
            ClienteRepository clienteRepository,
            CajeraRepository cajeraRepository,
            ProductoRepository productoRepository,
            SimulationEngine simulationEngine,
            TicketRepository ticketRepository
    ) {
        return new SimulationApplicationService(
                clienteRepository,
                cajeraRepository,
                productoRepository,
                simulationEngine,
                ticketRepository
        );
    }
}
