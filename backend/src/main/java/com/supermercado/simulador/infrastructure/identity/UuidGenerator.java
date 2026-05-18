package com.supermercado.simulador.infrastructure.identity;

import com.supermercado.simulador.application.port.out.IdGenerator;

import java.util.UUID;

public class UuidGenerator implements IdGenerator {

    @Override
    public String generate() {
        return UUID.randomUUID().toString();
    }
}
