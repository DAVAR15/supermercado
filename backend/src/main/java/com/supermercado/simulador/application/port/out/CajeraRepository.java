package com.supermercado.simulador.application.port.out;

import com.supermercado.simulador.domain.model.Cajera;

import java.util.List;
import java.util.Optional;

public interface CajeraRepository {

    Cajera save(Cajera cajera);

    Optional<Cajera> findById(String id);

    List<Cajera> findAll();

    void deleteById(String id);
}
