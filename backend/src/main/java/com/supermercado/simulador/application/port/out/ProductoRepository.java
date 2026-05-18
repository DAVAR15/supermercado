package com.supermercado.simulador.application.port.out;

import com.supermercado.simulador.domain.model.Producto;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository {

    Producto save(Producto producto);

    Optional<Producto> findById(String id);

    List<Producto> findAll();

    void deleteById(String id);
}
