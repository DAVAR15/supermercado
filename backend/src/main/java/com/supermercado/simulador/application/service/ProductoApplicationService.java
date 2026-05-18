package com.supermercado.simulador.application.service;

import com.supermercado.simulador.application.dto.request.CreateProductoCommand;
import com.supermercado.simulador.application.dto.request.UpdateProductoCommand;
import com.supermercado.simulador.application.dto.response.ProductoResponse;
import com.supermercado.simulador.application.exception.ApplicationException;
import com.supermercado.simulador.application.mapper.ApplicationMapper;
import com.supermercado.simulador.application.port.in.ProductoUseCase;
import com.supermercado.simulador.application.port.out.IdGenerator;
import com.supermercado.simulador.application.port.out.ProductoRepository;
import com.supermercado.simulador.domain.model.Producto;

import java.util.List;

public class ProductoApplicationService implements ProductoUseCase {

    private final ProductoRepository productoRepository;
    private final IdGenerator idGenerator;

    public ProductoApplicationService(ProductoRepository productoRepository, IdGenerator idGenerator) {
        this.productoRepository = productoRepository;
        this.idGenerator = idGenerator;
    }

    @Override
    public ProductoResponse create(CreateProductoCommand command) {
        Producto producto = new Producto(
                idGenerator.generate(),
                command.getNombre(),
                command.getPrecio(),
                command.getTiempoCobroMillis()
        );
        return ApplicationMapper.toResponse(productoRepository.save(producto));
    }

    @Override
    public ProductoResponse update(String id, UpdateProductoCommand command) {
        productoRepository.findById(id)
                .orElseThrow(() -> new ApplicationException("Producto no encontrado: " + id));
        Producto producto = new Producto(
                id,
                command.getNombre(),
                command.getPrecio(),
                command.getTiempoCobroMillis()
        );
        return ApplicationMapper.toResponse(productoRepository.save(producto));
    }

    @Override
    public void delete(String id) {
        productoRepository.findById(id)
                .orElseThrow(() -> new ApplicationException("Producto no encontrado: " + id));
        productoRepository.deleteById(id);
    }

    @Override
    public List<ProductoResponse> findAll() {
        return productoRepository.findAll().stream()
                .map(ApplicationMapper::toResponse)
                .toList();
    }
}
