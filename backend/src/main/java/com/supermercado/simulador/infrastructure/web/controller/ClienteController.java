package com.supermercado.simulador.infrastructure.web.controller;

import com.supermercado.simulador.application.dto.request.CreateClienteCommand;
import com.supermercado.simulador.application.dto.request.ItemCarritoRequest;
import com.supermercado.simulador.application.dto.request.UpdateClienteCommand;
import com.supermercado.simulador.application.dto.response.ClienteResponse;
import com.supermercado.simulador.application.port.in.ClienteUseCase;
import com.supermercado.simulador.infrastructure.web.dto.CreateClienteHttpRequest;
import com.supermercado.simulador.infrastructure.web.dto.UpdateClienteHttpRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class ClienteController {

    private final ClienteUseCase clienteUseCase;

    public ClienteController(ClienteUseCase clienteUseCase) {
        this.clienteUseCase = clienteUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteResponse create(@Valid @RequestBody CreateClienteHttpRequest request) {
        List<ItemCarritoRequest> items = request.items().stream()
                .map(item -> new ItemCarritoRequest(item.productoId(), item.cantidad()))
                .toList();
        return clienteUseCase.create(new CreateClienteCommand(request.nombre(), items));
    }

    @PutMapping("/{id}")
    public ClienteResponse update(
            @PathVariable String id,
            @Valid @RequestBody UpdateClienteHttpRequest request
    ) {
        List<ItemCarritoRequest> items = request.items().stream()
                .map(item -> new ItemCarritoRequest(item.productoId(), item.cantidad()))
                .toList();
        return clienteUseCase.update(id, new UpdateClienteCommand(request.nombre(), items));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        clienteUseCase.delete(id);
    }

    @GetMapping
    public List<ClienteResponse> findAll() {
        return clienteUseCase.findAll();
    }
}
