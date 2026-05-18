package com.supermercado.simulador.infrastructure.persistence.memory;

import com.supermercado.simulador.application.port.out.ProductoRepository;
import com.supermercado.simulador.domain.model.Producto;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class InMemoryProductoRepository implements ProductoRepository {

    private final ConcurrentMap<String, Producto> storage = new ConcurrentHashMap<>();

    @Override
    public Producto save(Producto producto) {
        storage.put(producto.getId(), producto);
        return producto;
    }

    @Override
    public Optional<Producto> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Producto> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void deleteById(String id) {
        storage.remove(id);
    }
}
