package com.supermercado.simulador.application.port.in;

import com.supermercado.simulador.application.dto.request.CreateProductoCommand;
import com.supermercado.simulador.application.dto.request.UpdateProductoCommand;
import com.supermercado.simulador.application.dto.response.ProductoResponse;

import java.util.List;

public interface ProductoUseCase {

    ProductoResponse create(CreateProductoCommand command);

    ProductoResponse update(String id, UpdateProductoCommand command);

    void delete(String id);

    List<ProductoResponse> findAll();
}
