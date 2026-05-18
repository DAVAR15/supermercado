package com.supermercado.simulador.application.port.in;

import com.supermercado.simulador.application.dto.request.CreateCajeraCommand;
import com.supermercado.simulador.application.dto.request.UpdateCajeraCommand;
import com.supermercado.simulador.application.dto.response.CajeraResponse;

import java.util.List;

public interface CajeraUseCase {

    CajeraResponse create(CreateCajeraCommand command);

    CajeraResponse update(String id, UpdateCajeraCommand command);

    void delete(String id);

    List<CajeraResponse> findAll();
}
