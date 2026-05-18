package com.supermercado.simulador.application.service;

import com.supermercado.simulador.application.dto.request.CreateCajeraCommand;
import com.supermercado.simulador.application.dto.request.UpdateCajeraCommand;
import com.supermercado.simulador.application.dto.response.CajeraResponse;
import com.supermercado.simulador.application.exception.ApplicationException;
import com.supermercado.simulador.application.mapper.ApplicationMapper;
import com.supermercado.simulador.application.port.in.CajeraUseCase;
import com.supermercado.simulador.application.port.out.CajeraRepository;
import com.supermercado.simulador.application.port.out.IdGenerator;
import com.supermercado.simulador.domain.model.Cajera;

import java.util.List;

public class CajeraApplicationService implements CajeraUseCase {

    private final CajeraRepository cajeraRepository;
    private final IdGenerator idGenerator;

    public CajeraApplicationService(CajeraRepository cajeraRepository, IdGenerator idGenerator) {
        this.cajeraRepository = cajeraRepository;
        this.idGenerator = idGenerator;
    }

    @Override
    public CajeraResponse create(CreateCajeraCommand command) {
        Cajera cajera = new Cajera(idGenerator.generate(), command.getNombre());
        return ApplicationMapper.toResponse(cajeraRepository.save(cajera));
    }

    @Override
    public CajeraResponse update(String id, UpdateCajeraCommand command) {
        cajeraRepository.findById(id)
                .orElseThrow(() -> new ApplicationException("Cajera no encontrada: " + id));
        Cajera cajera = new Cajera(id, command.getNombre());
        return ApplicationMapper.toResponse(cajeraRepository.save(cajera));
    }

    @Override
    public void delete(String id) {
        cajeraRepository.findById(id)
                .orElseThrow(() -> new ApplicationException("Cajera no encontrada: " + id));
        cajeraRepository.deleteById(id);
    }

    @Override
    public List<CajeraResponse> findAll() {
        return cajeraRepository.findAll().stream()
                .map(ApplicationMapper::toResponse)
                .toList();
    }
}
