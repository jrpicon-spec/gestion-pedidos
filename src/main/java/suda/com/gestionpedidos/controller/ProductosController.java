package suda.com.gestionpedidos.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import suda.com.gestionpedidos.dto.CrearProductoRequest;
import suda.com.gestionpedidos.dto.ProductoResponse;
import suda.com.gestionpedidos.service.ProductoService;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductosController {
    private final ProductoService productoService;

    public ProductosController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crear(@Valid @RequestBody CrearProductoRequest solicitud) {
        return productoService.crear(solicitud);
    }

    @GetMapping
    public List<ProductoResponse> listar() { return productoService.listar(); }

    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) { return productoService.obtener(id); }
}
