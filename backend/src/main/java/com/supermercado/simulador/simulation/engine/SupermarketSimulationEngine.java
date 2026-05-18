package com.supermercado.simulador.simulation.engine;

import com.supermercado.simulador.application.exception.ApplicationException;
import com.supermercado.simulador.application.port.out.TicketRepository;
import com.supermercado.simulador.domain.enums.SimulationStatus;
import com.supermercado.simulador.domain.model.Cajera;
import com.supermercado.simulador.domain.model.Cliente;
import com.supermercado.simulador.simulation.state.CajeraProgress;
import com.supermercado.simulador.simulation.state.CajeraState;
import com.supermercado.simulador.simulation.state.SimulationSnapshot;
import com.supermercado.simulador.simulation.worker.CashierWorker;

import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class SupermarketSimulationEngine implements SimulationEngine {

    private final TicketRepository ticketRepository;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicReference<SimulationStatus> status = new AtomicReference<>(SimulationStatus.CREATED);
    private final AtomicInteger clientesAtendidos = new AtomicInteger(0);
    private final Map<String, CajeraProgress> progressByCashier = new ConcurrentHashMap<>();
    private final Map<String, BlockingQueue<Cliente>> queuesByCashier = new ConcurrentHashMap<>();

    private volatile ExecutorService executorService;
    private volatile CountDownLatch completionLatch = new CountDownLatch(0);

    public SupermarketSimulationEngine(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Override
    public synchronized void start(List<Cajera> cajeras, List<Cliente> clientes) {
        if (running.get()) {
            throw new ApplicationException("La simulacion ya esta en ejecucion");
        }
        if (cajeras == null || cajeras.isEmpty()) {
            throw new ApplicationException("La simulacion requiere al menos una cajera");
        }

        queuesByCashier.clear();
        progressByCashier.clear();
        clientesAtendidos.set(0);
        running.set(true);
        status.set(SimulationStatus.RUNNING);
        completionLatch = new CountDownLatch(cajeras.size());
        executorService = Executors.newFixedThreadPool(cajeras.size());
        boolean completeWhenQueueDrains = clientes != null && !clientes.isEmpty();

        for (Cajera cajera : cajeras) {
            BlockingQueue<Cliente> queue = new LinkedBlockingQueue<>();
            queuesByCashier.put(cajera.getId(), queue);
            progressByCashier.put(
                    cajera.getId(),
                    new CajeraProgress(cajera.getId(), cajera.getNombre(), CajeraState.DISPONIBLE, null, 0, 0, 0)
            );
        }

        // Add initial clients round-robin if any
        if (clientes != null && !clientes.isEmpty()) {
            int i = 0;
            for (Cliente c : clientes) {
                queuesByCashier.get(cajeras.get(i % cajeras.size()).getId()).add(c);
                i++;
            }
        }

        for (Cajera cajera : cajeras) {
            executorService.submit(new CashierWorker(
                    cajera,
                    queuesByCashier.get(cajera.getId()),
                    running,
                    clientesAtendidos,
                    progressByCashier,
                    ticketRepository,
                    completionLatch,
                    this::completeIfAllWorkersFinished,
                    completeWhenQueueDrains
            ));
        }
    }

    @Override
    public synchronized void stop() {
        if (!running.get()) {
            return;
        }
        status.set(SimulationStatus.STOPPING);
        running.set(false);
        if (executorService != null) {
            executorService.shutdownNow();
        }
    }

    @Override
    public void assignCliente(String cajeraId, Cliente cliente) {
        if (!running.get()) {
            throw new ApplicationException("La simulacion no esta en ejecucion");
        }
        String targetCajeraId = resolveTargetCajeraId(cajeraId);
        BlockingQueue<Cliente> queue = queuesByCashier.get(targetCajeraId);
        if (queue == null) {
            throw new ApplicationException("Cajera no encontrada en la simulacion: " + targetCajeraId);
        }
        queue.add(cliente);
    }

    @Override
    public SimulationSnapshot getSnapshot() {
        List<CajeraProgress> cajeras = progressByCashier.values().stream()
                .sorted(Comparator.comparing(CajeraProgress::getCajeraId))
                .toList();
        int totalEnColas = queuesByCashier.values().stream().mapToInt(BlockingQueue::size).sum();
        return new SimulationSnapshot(status.get(), totalEnColas, clientesAtendidos.get(), cajeras);
    }

    @Override
    public boolean awaitCompletion(Duration timeout) {
        try {
            return completionLatch.await(timeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private void completeIfAllWorkersFinished() {
        if (completionLatch.getCount() > 0) {
            return;
        }
        running.set(false);
        boolean anyQueueNotEmpty = queuesByCashier.values().stream().anyMatch(q -> !q.isEmpty());
        if (status.get() == SimulationStatus.STOPPING) {
            status.set(SimulationStatus.STOPPED);
        } else if (!anyQueueNotEmpty) {
            status.set(SimulationStatus.COMPLETED);
        } else {
            status.set(SimulationStatus.STOPPED);
        }
        ExecutorService currentExecutor = executorService;
        if (currentExecutor != null) {
            currentExecutor.shutdown();
        }
    }

    private String resolveTargetCajeraId(String cajeraId) {
        if (cajeraId != null && !cajeraId.isBlank()) {
            return cajeraId;
        }
        return queuesByCashier.entrySet().stream()
                .min(Comparator.comparingInt(entry -> entry.getValue().size()))
                .map(Map.Entry::getKey)
                .orElseThrow(() -> new ApplicationException("No hay cajeras disponibles en la simulacion"));
    }
}
