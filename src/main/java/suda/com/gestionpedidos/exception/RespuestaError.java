package suda.com.gestionpedidos.exception;

import java.time.LocalDateTime;

public record RespuestaError(LocalDateTime fecha, int estado, String error, String mensaje) {
}
