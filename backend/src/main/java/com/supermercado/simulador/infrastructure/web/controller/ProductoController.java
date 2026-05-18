package com.supermercado.simulador.infrastructure.web.controller;

import com.supermercado.simulador.application.dto.request.CreateProductoCommand;
import com.supermercado.simulador.application.dto.request.UpdateProductoCommand;
import com.supermercado.simulador.application.dto.response.ProductoResponse;
import com.supermercado.simulador.application.port.in.ProductoUseCase;
import com.supermercado.simulador.infrastructure.web.dto.CreateProductoHttpRequest;
import com.supermercado.simulador.infrastructure.web.dto.UpdateProductoHttpRequest;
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
@RequestMapping("/api/products")
public class ProductoController {

    private final ProductoUseCase productoUseCase;

    public ProductoController(ProductoUseCase productoUseCase) {
        this.productoUseCase = productoUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse create(@Valid @RequestBody CreateProductoHttpRequest request) {
        return productoUseCase.create(new CreateProductoCommand(
                request.nombre(),
                request.precio(),
                request.tiempoCobroMillis()
        ));
    }

    @PutMapping("/{id}")
    public ProductoResponse update(
            @PathVariable String id,
            @Valid @RequestBody UpdateProductoHttpRequest request
    ) {
        return productoUseCase.update(id, new UpdateProductoCommand(
                request.nombre(),
                request.precio(),
                request.tiempoCobroMillis()
        ));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        productoUseCase.delete(id);
    }

    @GetMapping
    public List<ProductoResponse> findAll() {
        return productoUseCase.findAll();
    }
}
