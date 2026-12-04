package suda.com.gestionpedidos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CrearPedidoRequest(
        @NotBlank(message = "El nombre del cliente es obligatorio") @Size(max = 150, message = "El nombre del cliente no puede superar 150 caracteres") String nombreCliente,
        @NotEmpty(message = "El pedido debe incluir al menos un producto") List<@Valid ProductoPedidoRequest> productos) {
}
