package com.supermercado.simulador.application.mapper;

import com.supermercado.simulador.application.dto.response.CajeraResponse;
import com.supermercado.simulador.application.dto.response.ClienteResponse;
import com.supermercado.simulador.application.dto.response.ItemCarritoResponse;
import com.supermercado.simulador.application.dto.response.ProductoResponse;
import com.supermercado.simulador.domain.model.Cajera;
import com.supermercado.simulador.domain.model.Cliente;
import com.supermercado.simulador.domain.model.ItemCarrito;
import com.supermercado.simulador.domain.model.Producto;

import java.util.List;

public final class ApplicationMapper {

    private ApplicationMapper() {
    }

    public static CajeraResponse toResponse(Cajera cajera) {
        return new CajeraResponse(cajera.getId(), cajera.getNombre());
    }

    public static ClienteResponse toResponse(Cliente cliente) {
        List<ItemCarritoResponse> items = cliente.getItems().stream()
                .map(ApplicationMapper::toResponse)
                .toList();
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNombre(),
                items,
                cliente.calcularTotal(),
                cliente.calcularTiempoCobroMillis()
        );
    }

    public static ItemCarritoResponse toResponse(ItemCarrito item) {
        return new ItemCarritoResponse(
                toResponse(item.getProducto()),
                item.getCantidad(),
                item.calcularTotalItem(),
                item.calcularTiempoCobroMillisItem()
        );
    }

    public static ProductoResponse toResponse(Producto producto) {
        return new ProductoResponse(
                producto.getId(),
                producto.getNombre(),
                producto.getPrecio(),
                producto.getTiempoCobroMillis()
        );
    }

    public static com.supermercado.simulador.application.dto.response.TicketResponse toResponse(
            com.supermercado.simulador.domain.model.Ticket ticket,
            Cliente cliente,
            Cajera cajera
    ) {
        long tiempoTotalMillis = java.time.Duration.between(ticket.getInicioCobro(), ticket.getFinCobro()).toMillis();
        List<ItemCarritoResponse> items = !ticket.getItems().isEmpty()
                ? ticket.getItems().stream().map(ApplicationMapper::toResponse).toList()
                : cliente != null ? cliente.getItems().stream().map(ApplicationMapper::toResponse).toList() : List.of();
        return new com.supermercado.simulador.application.dto.response.TicketResponse(
                ticket.getId(),
                resolveClienteNombre(ticket, cliente),
                resolveCajeraNombre(ticket, cajera),
                ticket.getTotal(),
                tiempoTotalMillis,
                ticket.getInicioCobro(),
                ticket.getFinCobro(),
                items
        );
    }

    private static String resolveClienteNombre(com.supermercado.simulador.domain.model.Ticket ticket, Cliente cliente) {
        if (ticket.getClienteNombre() != null && !ticket.getClienteNombre().isBlank()) {
            return ticket.getClienteNombre();
        }
        if (cliente != null) {
            return cliente.getNombre();
        }
        return ticket.getClienteId() != null ? "Cliente Eliminado (" + ticket.getClienteId() + ")" : "Cliente general";
    }

    private static String resolveCajeraNombre(com.supermercado.simulador.domain.model.Ticket ticket, Cajera cajera) {
        if (ticket.getCajeraNombre() != null && !ticket.getCajeraNombre().isBlank()) {
            return ticket.getCajeraNombre();
        }
        if (cajera != null) {
            return cajera.getNombre();
        }
        return ticket.getCajeraId() != null ? "Cajera Eliminada (" + ticket.getCajeraId() + ")" : "Sin cajera asignada";
    }
}
