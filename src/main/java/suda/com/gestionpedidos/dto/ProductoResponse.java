package suda.com.gestionpedidos.dto;

import suda.com.gestionpedidos.model.Producto;

public record ProductoResponse(Long id, String nombre, String descripcion, Integer stock) {
    public static ProductoResponse desde(Producto producto) {
        return new ProductoResponse(producto.getId(), producto.getNombre(), producto.getDescripcion(), producto.getStock());
    }
}
