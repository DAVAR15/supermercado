package com.supermercado.simulador.application.port.out;

import com.supermercado.simulador.domain.model.Ticket;

import java.util.List;

public interface TicketRepository {

    Ticket save(Ticket ticket);

    List<Ticket> findAll();
}
