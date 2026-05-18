package com.supermercado.simulador.application.port.in;

import com.supermercado.simulador.application.dto.request.CreateClienteCommand;
import com.supermercado.simulador.application.dto.request.UpdateClienteCommand;
import com.supermercado.simulador.application.dto.response.ClienteResponse;

import java.util.List;

public interface ClienteUseCase {

    ClienteResponse create(CreateClienteCommand command);

    ClienteResponse update(String id, UpdateClienteCommand command);

    void delete(String id);

    List<ClienteResponse> findAll();
}
