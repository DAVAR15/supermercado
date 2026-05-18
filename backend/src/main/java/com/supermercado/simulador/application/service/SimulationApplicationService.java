package com.supermercado.simulador.application.service;

import com.supermercado.simulador.application.exception.ApplicationException;
import com.supermercado.simulador.application.dto.request.FinalizeSaleCommand;
import com.supermercado.simulador.application.dto.response.TicketResponse;
import com.supermercado.simulador.application.mapper.ApplicationMapper;
import com.supermercado.simulador.application.port.in.SimulationUseCase;
import com.supermercado.simulador.application.port.out.CajeraRepository;
import com.supermercado.simulador.application.port.out.ClienteRepository;
import com.supermercado.simulador.application.port.out.ProductoRepository;
import com.supermercado.simulador.domain.model.Cajera;
import com.supermercado.simulador.domain.model.Cliente;
import com.supermercado.simulador.domain.model.ItemCarrito;
import com.supermercado.simulador.domain.model.Producto;
import com.supermercado.simulador.domain.model.Ticket;
import com.supermercado.simulador.simulation.engine.SimulationEngine;
import com.supermercado.simulador.simulation.state.SimulationSnapshot;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class SimulationApplicationService implements SimulationUseCase {

    private static final long PAYMENT_TIME_MILLIS = 90_000;

    private final ClienteRepository clienteRepository;
    private final CajeraRepository cajeraRepository;
    private final ProductoRepository productoRepository;
    private final SimulationEngine simulationEngine;
    private final com.supermercado.simulador.application.port.out.TicketRepository ticketRepository;

    public SimulationApplicationService(
            ClienteRepository clienteRepository,
            CajeraRepository cajeraRepository,
            ProductoRepository productoRepository,
            SimulationEngine simulationEngine,
            com.supermercado.simulador.application.port.out.TicketRepository ticketRepository
    ) {
        this.clienteRepository = clienteRepository;
        this.cajeraRepository = cajeraRepository;
        this.productoRepository = productoRepository;
        this.simulationEngine = simulationEngine;
        this.ticketRepository = ticketRepository;
    }

    @Override
    public void start() {
        List<Cajera> cajeras = cajeraRepository.findAll();
        if (cajeras.isEmpty()) {
            throw new ApplicationException("No hay cajeras para iniciar la simulacion");
        }
        simulationEngine.start(cajeras, List.of());
    }

    @Override
    public void stop() {
        simulationEngine.stop();
    }

    @Override
    public SimulationSnapshot getSnapshot() {
        SimulationSnapshot snapshot = simulationEngine.getSnapshot();
        return new SimulationSnapshot(
                snapshot.getEstado(),
                snapshot.getClientesPendientes(),
                ticketRepository.findAll().size(),
                snapshot.getCajeras()
        );
    }

    @Override
    public void assignCliente(String cajeraId, String clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ApplicationException("Cliente no encontrado: " + clienteId));

        String targetCajeraId = cajeraId;
        if (targetCajeraId == null || targetCajeraId.trim().isEmpty()) {
            java.util.Set<String> cajerasRegistradas = cajeraRepository.findAll().stream()
                    .map(Cajera::getId)
                    .collect(java.util.stream.Collectors.toSet());
            targetCajeraId = simulationEngine.getSnapshot().getCajeras().stream()
                    .filter(cajera -> cajerasRegistradas.contains(cajera.getCajeraId()))
                    .min(java.util.Comparator.comparingInt(com.supermercado.simulador.simulation.state.CajeraProgress::getClientesAtendidos))
                    .map(com.supermercado.simulador.simulation.state.CajeraProgress::getCajeraId)
                    .orElseThrow(() -> new ApplicationException("No hay cajeras registradas disponibles en la simulacion"));
        } else if (cajeraRepository.findById(targetCajeraId).isEmpty()) {
            throw new ApplicationException("Cajera no encontrada: " + targetCajeraId);
        }

        simulationEngine.assignCliente(targetCajeraId, cliente);
    }

    @Override
    public TicketResponse finalizeSale(FinalizeSaleCommand command) {
        List<ItemCarrito> items = command.getItems().stream()
                .map(item -> new ItemCarrito(findProductoOrFail(item.getProductoId()), item.getCantidad()))
                .toList();
        String clienteNombre = resolveClienteNombre(command);
        Cajera cajera = resolveCajera(command.getCajeraId());
        java.math.BigDecimal total = items.stream()
                .map(ItemCarrito::calcularTotalItem)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        long tiempoCobroMillis = items.stream()
                .mapToLong(ItemCarrito::calcularTiempoCobroMillisItem)
                .sum() + PAYMENT_TIME_MILLIS;
        Instant inicioCobro = Instant.now();
        Instant finCobro = inicioCobro.plusMillis(tiempoCobroMillis);
        Ticket ticket = new Ticket(
                UUID.randomUUID().toString(),
                command.getClienteId(),
                clienteNombre,
                cajera != null ? cajera.getId() : null,
                cajera != null ? cajera.getNombre() : null,
                total,
                inicioCobro,
                finCobro,
                items
        );
        return ApplicationMapper.toResponse(ticketRepository.save(ticket), null, cajera);
    }

    @Override
    public List<TicketResponse> getReport() {
        return ticketRepository.findAll().stream()
                .map(ticket -> {
                    Cliente cliente = ticket.getClienteId() != null
                            ? clienteRepository.findById(ticket.getClienteId()).orElse(null)
                            : null;
                    Cajera cajera = ticket.getCajeraId() != null
                            ? cajeraRepository.findById(ticket.getCajeraId()).orElse(null)
                            : null;
                    return ApplicationMapper.toResponse(ticket, cliente, cajera);
                })
                .sorted(java.util.Comparator.comparing(TicketResponse::inicioCobro).reversed())
                .toList();
    }

    private String resolveClienteNombre(FinalizeSaleCommand command) {
        if (command.getClienteId() != null && !command.getClienteId().isBlank()) {
            Cliente current = clienteRepository.findById(command.getClienteId())
                    .orElseThrow(() -> new ApplicationException("Cliente no encontrado: " + command.getClienteId()));
            return command.getClienteNombre() == null || command.getClienteNombre().isBlank()
                    ? current.getNombre()
                    : command.getClienteNombre();
        }
        return command.getClienteNombre() == null || command.getClienteNombre().isBlank()
                ? "Cliente general"
                : command.getClienteNombre();
    }

    private Cajera resolveCajera(String cajeraId) {
        if (cajeraId == null || cajeraId.isBlank()) {
            return cajeraRepository.findAll().stream()
                    .findFirst()
                    .orElse(null);
        }
        return cajeraRepository.findById(cajeraId)
                .orElseThrow(() -> new ApplicationException("Cajera no encontrada: " + cajeraId));
    }

    private Producto findProductoOrFail(String productoId) {
        return productoRepository.findById(productoId)
                .orElseThrow(() -> new ApplicationException("Producto no encontrado: " + productoId));
    }

}
