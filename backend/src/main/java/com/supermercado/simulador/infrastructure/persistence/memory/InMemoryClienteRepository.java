package com.supermercado.simulador.infrastructure.persistence.memory;

import com.supermercado.simulador.application.port.out.ClienteRepository;
import com.supermercado.simulador.domain.model.Cliente;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class InMemoryClienteRepository implements ClienteRepository {

    private final ConcurrentMap<String, Cliente> storage = new ConcurrentHashMap<>();

    @Override
    public Cliente save(Cliente cliente) {
        storage.put(cliente.getId(), cliente);
        return cliente;
    }

    @Override
    public Optional<Cliente> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Cliente> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void deleteById(String id) {
        storage.remove(id);
    }
}
