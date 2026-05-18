package com.supermercado.simulador.simulation.worker;

import com.supermercado.simulador.application.port.out.TicketRepository;
import com.supermercado.simulador.domain.model.Cajera;
import com.supermercado.simulador.domain.model.Cliente;
import com.supermercado.simulador.domain.model.Ticket;
import com.supermercado.simulador.simulation.state.CajeraProgress;
import com.supermercado.simulador.simulation.state.CajeraState;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class CashierWorker implements Runnable {

    private static final long POLL_TIMEOUT_MILLIS = 100;

    private final Cajera cajera;
    private final BlockingQueue<Cliente> clienteQueue;
    private final AtomicBoolean running;
    private final AtomicInteger clientesAtendidosGlobal;
    private final Map<String, CajeraProgress> progressByCashier;
    private final TicketRepository ticketRepository;
    private final CountDownLatch completionLatch;
    private final Runnable completionCallback;
    private final boolean completeWhenQueueDrains;

    private int clientesAtendidosPorCajera;

    public CashierWorker(
            Cajera cajera,
            BlockingQueue<Cliente> clienteQueue,
            AtomicBoolean running,
            AtomicInteger clientesAtendidosGlobal,
            Map<String, CajeraProgress> progressByCashier,
            TicketRepository ticketRepository,
            CountDownLatch completionLatch,
            Runnable completionCallback,
            boolean completeWhenQueueDrains
    ) {
        this.cajera = cajera;
        this.clienteQueue = clienteQueue;
        this.running = running;
        this.clientesAtendidosGlobal = clientesAtendidosGlobal;
        this.progressByCashier = progressByCashier;
        this.ticketRepository = ticketRepository;
        this.completionLatch = completionLatch;
        this.completionCallback = completionCallback;
        this.completeWhenQueueDrains = completeWhenQueueDrains;
    }

    @Override
    public void run() {
        try {
            while (running.get()) {
                Cliente cliente = clienteQueue.poll(POLL_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS);
                if (cliente == null) {
                    if (completeWhenQueueDrains && clienteQueue.isEmpty()) {
                        return;
                    }
                    continue;
                }
                cobrar(cliente);
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } finally {
            updateProgress(CajeraState.DETENIDA, null, 0, 0);
            completionLatch.countDown();
            completionCallback.run();
        }
    }

    private void cobrar(Cliente cliente) throws InterruptedException {
        Instant inicio = Instant.now();
        
        int totalItems = cliente.getItems().stream()
                .mapToInt(com.supermercado.simulador.domain.model.ItemCarrito::getCantidad)
                .sum();
        int procesados = 0;
        
        updateProgress(CajeraState.COBRANDO, cliente.getId(), totalItems, procesados);
        
        for (com.supermercado.simulador.domain.model.ItemCarrito item : cliente.getItems()) {
            for (int i = 0; i < item.getCantidad(); i++) {
                Thread.sleep(item.getProducto().getTiempoCobroMillis());
                procesados++;
                updateProgress(CajeraState.COBRANDO, cliente.getId(), totalItems, procesados);
            }
        }
        
        Instant fin = Instant.now();

        Ticket ticket = new Ticket(
                UUID.randomUUID().toString(),
                cliente.getId(),
                cajera.getId(),
                cliente.calcularTotal(),
                inicio,
                fin
        );
        ticketRepository.save(ticket);
        clientesAtendidosGlobal.incrementAndGet();
        clientesAtendidosPorCajera++;
        updateProgress(CajeraState.DISPONIBLE, null, 0, 0);
    }

    private void updateProgress(CajeraState state, String clienteActualId, int totalItems, int procesadosItems) {
        progressByCashier.put(
                cajera.getId(),
                new CajeraProgress(
                        cajera.getId(),
                        cajera.getNombre(),
                        state,
                        clienteActualId,
                        clientesAtendidosPorCajera,
                        totalItems,
                        procesadosItems
                )
        );
    }
}
