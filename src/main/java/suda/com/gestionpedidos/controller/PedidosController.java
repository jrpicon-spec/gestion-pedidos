package suda.com.gestionpedidos.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import suda.com.gestionpedidos.dto.CrearPedidoRequest;
import suda.com.gestionpedidos.dto.PedidoCreadoResponse;
import suda.com.gestionpedidos.dto.PedidoResponse;
import suda.com.gestionpedidos.dto.RecibirPedidoRequest;
import suda.com.gestionpedidos.service.PedidoService;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidosController {
    private final PedidoService pedidoService;

    public PedidosController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoCreadoResponse crear(@Valid @RequestBody CrearPedidoRequest solicitud) {
        return pedidoService.crear(solicitud);
    }

    @GetMapping
    public List<PedidoResponse> listar() { return pedidoService.listar(); }

    @GetMapping("/{id}")
    public PedidoResponse obtener(@PathVariable Long id) { return pedidoService.obtener(id); }

    @PutMapping("/{id}/enviar")
    public PedidoResponse enviar(@PathVariable Long id) { return pedidoService.enviar(id); }

    @PutMapping("/{id}/recibir")
    public PedidoResponse recibir(@PathVariable Long id, @Valid @RequestBody RecibirPedidoRequest solicitud) {
        return pedidoService.recibir(id, solicitud);
    }
}
