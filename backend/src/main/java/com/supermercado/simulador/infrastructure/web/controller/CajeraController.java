package com.supermercado.simulador.infrastructure.web.controller;

import com.supermercado.simulador.application.dto.request.CreateCajeraCommand;
import com.supermercado.simulador.application.dto.request.UpdateCajeraCommand;
import com.supermercado.simulador.application.dto.response.CajeraResponse;
import com.supermercado.simulador.application.port.in.CajeraUseCase;
import com.supermercado.simulador.infrastructure.web.dto.CreateCajeraHttpRequest;
import com.supermercado.simulador.infrastructure.web.dto.UpdateCajeraHttpRequest;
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
@RequestMapping("/api/cashiers")
public class CajeraController {

    private final CajeraUseCase cajeraUseCase;

    public CajeraController(CajeraUseCase cajeraUseCase) {
        this.cajeraUseCase = cajeraUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CajeraResponse create(@Valid @RequestBody CreateCajeraHttpRequest request) {
        return cajeraUseCase.create(new CreateCajeraCommand(request.nombre()));
    }

    @PutMapping("/{id}")
    public CajeraResponse update(
            @PathVariable String id,
            @Valid @RequestBody UpdateCajeraHttpRequest request
    ) {
        return cajeraUseCase.update(id, new UpdateCajeraCommand(request.nombre()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        cajeraUseCase.delete(id);
    }

    @GetMapping
    public List<CajeraResponse> findAll() {
        return cajeraUseCase.findAll();
    }
}
