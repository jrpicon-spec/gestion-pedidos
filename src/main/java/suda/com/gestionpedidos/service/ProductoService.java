package suda.com.gestionpedidos.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import suda.com.gestionpedidos.dto.CrearProductoRequest;
import suda.com.gestionpedidos.dto.ProductoResponse;
import suda.com.gestionpedidos.exception.RecursoNoEncontradoException;
import suda.com.gestionpedidos.model.Producto;
import suda.com.gestionpedidos.repository.ProductoRepository;

import java.util.List;

@Service
@Transactional
public class ProductoService {
    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public ProductoResponse crear(CrearProductoRequest solicitud) {
        Producto producto = new Producto(solicitud.nombre().trim(), solicitud.descripcion(), solicitud.stock());
        return ProductoResponse.desde(productoRepository.save(producto));
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        return productoRepository.findAll().stream().map(ProductoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return ProductoResponse.desde(productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el producto con ID " + id)));
    }
}
