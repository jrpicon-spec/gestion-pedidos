package suda.com.gestionpedidos.dto;

import jakarta.validation.constraints.NotBlank;

public record RecibirPedidoRequest(@NotBlank(message = "El código de verificación es obligatorio") String codigoVerificacion) {
}
