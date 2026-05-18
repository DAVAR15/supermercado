package com.supermercado.simulador.infrastructure.web.controller;

import com.supermercado.simulador.application.port.in.SimulationUseCase;
import com.supermercado.simulador.application.dto.request.FinalizeSaleCommand;
import com.supermercado.simulador.application.dto.request.ItemCarritoRequest;
import com.supermercado.simulador.application.dto.response.TicketResponse;
import com.supermercado.simulador.infrastructure.web.dto.FinalizeSaleHttpRequest;
import com.supermercado.simulador.simulation.state.SimulationSnapshot;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/simulation")
public class SimulationController {

    private final SimulationUseCase simulationUseCase;

    public SimulationController(SimulationUseCase simulationUseCase) {
        this.simulationUseCase = simulationUseCase;
    }

    @PostMapping("/start")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SimulationSnapshot start() {
        simulationUseCase.start();
        return simulationUseCase.getSnapshot();
    }

    @PostMapping("/stop")
    public SimulationSnapshot stop() {
        simulationUseCase.stop();
        return simulationUseCase.getSnapshot();
    }

    @PostMapping("/assign")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public SimulationSnapshot assignCliente(@jakarta.validation.Valid @org.springframework.web.bind.annotation.RequestBody com.supermercado.simulador.infrastructure.web.dto.AssignClienteHttpRequest request) {
        simulationUseCase.assignCliente(request.cajeraId(), request.clienteId());
        return simulationUseCase.getSnapshot();
    }

    @PostMapping("/finalize-sale")
    public TicketResponse finalizeSale(@jakarta.validation.Valid @org.springframework.web.bind.annotation.RequestBody FinalizeSaleHttpRequest request) {
        java.util.List<ItemCarritoRequest> items = request.items().stream()
                .map(item -> new ItemCarritoRequest(item.productoId(), item.cantidad()))
                .toList();
        return simulationUseCase.finalizeSale(
                new FinalizeSaleCommand(request.clienteId(), request.clienteNombre(), request.cajeraId(), items)
        );
    }

    @GetMapping("/status")
    public SimulationSnapshot status() {
        return simulationUseCase.getSnapshot();
    }

    @GetMapping("/report")
    public java.util.List<com.supermercado.simulador.application.dto.response.TicketResponse> report() {
        return simulationUseCase.getReport();
    }
}
