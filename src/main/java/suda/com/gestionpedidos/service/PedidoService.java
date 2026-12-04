package suda.com.gestionpedidos.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import suda.com.gestionpedidos.dto.CrearPedidoRequest;
import suda.com.gestionpedidos.dto.PedidoCreadoResponse;
import suda.com.gestionpedidos.dto.PedidoResponse;
import suda.com.gestionpedidos.enums.EstadoPedido;
import suda.com.gestionpedidos.exception.ReglaNegocioException;
import suda.com.gestionpedidos.exception.RecursoNoEncontradoException;
import suda.com.gestionpedidos.model.DetalleProductoPedido;
import suda.com.gestionpedidos.model.Pedido;
import suda.com.gestionpedidos.model.Producto;
import suda.com.gestionpedidos.repository.PedidoRepository;
import suda.com.gestionpedidos.repository.ProductoRepository;
import suda.com.gestionpedidos.dto.RecibirPedidoRequest;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@Transactional
public class PedidoService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;

    public PedidoService(PedidoRepository pedidoRepository, ProductoRepository productoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
    }

    public PedidoCreadoResponse crear(CrearPedidoRequest solicitud) {
        String nombreCliente = solicitud.nombreCliente().trim();
        pedidoRepository.bloquearCliente(nombreCliente.toLowerCase(Locale.ROOT));
        if (pedidoRepository.existsByNombreClienteIgnoreCaseAndEstado(nombreCliente, EstadoPedido.PENDIENTE)) {
            throw new ReglaNegocioException("El cliente ya tiene un pedido pendiente", HttpStatus.CONFLICT);
        }

        Map<Long, Long> cantidades = new LinkedHashMap<>();
        for (var item : solicitud.productos()) {
            cantidades.merge(item.productoId(), item.cantidad().longValue(), Long::sum);
        }

        // Bloquea los productos en orden estable para evitar ventas simultáneas por encima del stock.
        List<Producto> productos = productoRepository.findAllByIdForUpdate(cantidades.keySet());
        Map<Long, Producto> porId = new LinkedHashMap<>();
        productos.forEach(producto -> porId.put(producto.getId(), producto));
        for (Long productoId : cantidades.keySet()) {
            if (!porId.containsKey(productoId)) {
                throw new RecursoNoEncontradoException("No se encontró el producto con ID " + productoId);
            }
        }

        // Se comprueba el pedido completo antes de modificar el stock.
        for (Map.Entry<Long, Long> entrada : cantidades.entrySet()) {
            Producto producto = porId.get(entrada.getKey());
            if (entrada.getValue() > Integer.MAX_VALUE) {
                throw new ReglaNegocioException("La cantidad solicitada para el producto " + producto.getNombre() + " es demasiado grande", HttpStatus.BAD_REQUEST);
            }
            if (producto.getStock() < entrada.getValue()) {
                throw new ReglaNegocioException("Stock insuficiente para el producto " + producto.getNombre(), HttpStatus.BAD_REQUEST);
            }
        }

        List<DetalleProductoPedido> detalles = new ArrayList<>();
        for (Map.Entry<Long, Long> entrada : cantidades.entrySet()) {
            Producto producto = porId.get(entrada.getKey());
            int cantidad = entrada.getValue().intValue();
            producto.setStock(producto.getStock() - cantidad);
            detalles.add(new DetalleProductoPedido(producto.getId(), producto.getNombre(), cantidad));
        }

        Pedido pedido = new Pedido(nombreCliente, generarCodigoUnico(), detalles);
        Pedido guardado = pedidoRepository.save(pedido);
        return new PedidoCreadoResponse(PedidoResponse.desde(guardado), guardado.getCodigoVerificacion());
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listar() {
        return pedidoRepository.findAll().stream().map(PedidoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse obtener(Long id) {
        return PedidoResponse.desde(buscar(id));
    }

    public PedidoResponse enviar(Long id) {
        Pedido pedido = buscarParaActualizar(id);
        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            throw new ReglaNegocioException("Solo se puede enviar un pedido pendiente", HttpStatus.CONFLICT);
        }
        pedido.setEstado(EstadoPedido.ENVIADO);
        return PedidoResponse.desde(pedido);
    }

    public PedidoResponse recibir(Long id, RecibirPedidoRequest solicitud) {
        Pedido pedido = buscarParaActualizar(id);
        if (pedido.getEstado() != EstadoPedido.ENVIADO) {
            throw new ReglaNegocioException("Solo se puede recibir un pedido que ya fue enviado", HttpStatus.CONFLICT);
        }
        if (!java.security.MessageDigest.isEqual(
                pedido.getCodigoVerificacion().getBytes(java.nio.charset.StandardCharsets.UTF_8),
                solicitud.codigoVerificacion().getBytes(java.nio.charset.StandardCharsets.UTF_8))) {
            throw new ReglaNegocioException("El código de verificación es incorrecto", HttpStatus.BAD_REQUEST);
        }
        pedido.setEstado(EstadoPedido.RECIBIDO);
        return PedidoResponse.desde(pedido);
    }

    private Pedido buscar(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el pedido con ID " + id));
    }

    private Pedido buscarParaActualizar(Long id) {
        return pedidoRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró el pedido con ID " + id));
    }

    private String generarCodigoUnico() {
        byte[] bytes = new byte[32];
        String codigo;
        do {
            RANDOM.nextBytes(bytes);
            codigo = HexFormat.of().formatHex(bytes);
        } while (pedidoRepository.existsByCodigoVerificacion(codigo));
        return codigo;
    }
}
