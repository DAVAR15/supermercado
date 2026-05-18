package com.supermercado.simulador.application.port.out;

import com.supermercado.simulador.domain.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository {

    Cliente save(Cliente cliente);

    Optional<Cliente> findById(String id);

    List<Cliente> findAll();

    void deleteById(String id);
}
