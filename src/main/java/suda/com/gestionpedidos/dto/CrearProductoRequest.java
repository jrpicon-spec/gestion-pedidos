package suda.com.gestionpedidos.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CrearProductoRequest(
        @NotBlank(message = "El nombre es obligatorio") @Size(max = 150, message = "El nombre no puede superar 150 caracteres") String nombre,
        @Size(max = 1000, message = "La descripción no puede superar 1000 caracteres") String descripcion,
        @NotNull(message = "El stock es obligatorio") @Min(value = 0, message = "El stock no puede ser negativo") Integer stock) {
}
