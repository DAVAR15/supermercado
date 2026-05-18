package com.supermercado.simulador.infrastructure.persistence.memory;

import com.supermercado.simulador.application.port.out.CajeraRepository;
import com.supermercado.simulador.domain.model.Cajera;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class InMemoryCajeraRepository implements CajeraRepository {

    private final ConcurrentMap<String, Cajera> storage = new ConcurrentHashMap<>();

    @Override
    public Cajera save(Cajera cajera) {
        storage.put(cajera.getId(), cajera);
        return cajera;
    }

    @Override
    public Optional<Cajera> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Cajera> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void deleteById(String id) {
        storage.remove(id);
    }
}
