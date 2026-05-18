package com.supermercado.simulador.infrastructure.persistence.memory;

import com.supermercado.simulador.application.port.out.TicketRepository;
import com.supermercado.simulador.domain.model.Ticket;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class InMemoryTicketRepository implements TicketRepository {

    private final List<Ticket> storage = new CopyOnWriteArrayList<>();

    @Override
    public Ticket save(Ticket ticket) {
        storage.add(ticket);
        return ticket;
    }

    @Override
    public List<Ticket> findAll() {
        return new ArrayList<>(storage);
    }
}
