package suda.com.gestionpedidos.dto;

import suda.com.gestionpedidos.enums.EstadoPedido;
import suda.com.gestionpedidos.model.DetalleProductoPedido;
import suda.com.gestionpedidos.model.Pedido;

import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(Long id, String nombreCliente, EstadoPedido estado, LocalDateTime fechaCreacion,
                             List<DetalleProductoPedido> productos) {
    public static PedidoResponse desde(Pedido pedido) {
        return new PedidoResponse(pedido.getId(), pedido.getNombreCliente(), pedido.getEstado(), pedido.getFechaCreacion(), pedido.getProductos());
    }
}
