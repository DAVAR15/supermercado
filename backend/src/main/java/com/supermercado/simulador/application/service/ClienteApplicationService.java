package com.supermercado.simulador.application.service;

import com.supermercado.simulador.application.dto.request.CreateClienteCommand;
import com.supermercado.simulador.application.dto.request.UpdateClienteCommand;
import com.supermercado.simulador.application.dto.response.ClienteResponse;
import com.supermercado.simulador.application.exception.ApplicationException;
import com.supermercado.simulador.application.mapper.ApplicationMapper;
import com.supermercado.simulador.application.port.in.ClienteUseCase;
import com.supermercado.simulador.application.port.out.ClienteRepository;
import com.supermercado.simulador.application.port.out.IdGenerator;
import com.supermercado.simulador.application.port.out.ProductoRepository;
import com.supermercado.simulador.domain.model.Cliente;
import com.supermercado.simulador.domain.model.ItemCarrito;
import com.supermercado.simulador.domain.model.Producto;

import java.util.List;

public class ClienteApplicationService implements ClienteUseCase {

    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;
    private final IdGenerator idGenerator;

    public ClienteApplicationService(
            ClienteRepository clienteRepository,
            ProductoRepository productoRepository,
            IdGenerator idGenerator
    ) {
        this.clienteRepository = clienteRepository;
        this.productoRepository = productoRepository;
        this.idGenerator = idGenerator;
    }

    @Override
    public ClienteResponse create(CreateClienteCommand command) {
        List<ItemCarrito> items = command.getItems().stream()
                .map(req -> new ItemCarrito(findProductoOrFail(req.getProductoId()), req.getCantidad()))
                .toList();
        Cliente cliente = new Cliente(idGenerator.generate(), command.getNombre(), items);
        return ApplicationMapper.toResponse(clienteRepository.save(cliente));
    }

    @Override
    public ClienteResponse update(String id, UpdateClienteCommand command) {
        clienteRepository.findById(id)
                .orElseThrow(() -> new ApplicationException("Cliente no encontrado: " + id));
        List<ItemCarrito> items = command.getItems().stream()
                .map(req -> new ItemCarrito(findProductoOrFail(req.getProductoId()), req.getCantidad()))
                .toList();
        Cliente cliente = new Cliente(id, command.getNombre(), items);
        return ApplicationMapper.toResponse(clienteRepository.save(cliente));
    }

    @Override
    public void delete(String id) {
        clienteRepository.findById(id)
                .orElseThrow(() -> new ApplicationException("Cliente no encontrado: " + id));
        clienteRepository.deleteById(id);
    }

    @Override
    public List<ClienteResponse> findAll() {
        return clienteRepository.findAll().stream()
                .map(ApplicationMapper::toResponse)
                .toList();
    }

    private Producto findProductoOrFail(String productoId) {
        return productoRepository.findById(productoId)
                .orElseThrow(() -> new ApplicationException("Producto no encontrado: " + productoId));
    }
}
