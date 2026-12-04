package suda.com.gestionpedidos.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import suda.com.gestionpedidos.dto.CrearPedidoRequest;
import suda.com.gestionpedidos.dto.ProductoPedidoRequest;
import suda.com.gestionpedidos.dto.RecibirPedidoRequest;
import suda.com.gestionpedidos.enums.EstadoPedido;
import suda.com.gestionpedidos.exception.ReglaNegocioException;
import suda.com.gestionpedidos.exception.RecursoNoEncontradoException;
import suda.com.gestionpedidos.model.Pedido;
import suda.com.gestionpedidos.model.Producto;
import suda.com.gestionpedidos.repository.PedidoRepository;
import suda.com.gestionpedidos.repository.ProductoRepository;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {
    @Mock private PedidoRepository pedidoRepository;
    @Mock private ProductoRepository productoRepository;
    private PedidoService servicio;

    @BeforeEach
    void preparar() {
        servicio = new PedidoService(pedidoRepository, productoRepository);
    }

    @Test
    void acumulaLineasRepetidasYDescuentaUnaSolaVez() {
        Producto teclado = producto(1L, "Teclado", 10);
        when(pedidoRepository.existsByNombreClienteIgnoreCaseAndEstado("Ana", EstadoPedido.PENDIENTE)).thenReturn(false);
        when(productoRepository.findAllByIdForUpdate(anyCollection())).thenReturn(List.of(teclado));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        var respuesta = servicio.crear(new CrearPedidoRequest(" Ana ", List.of(
                new ProductoPedidoRequest(1L, 2), new ProductoPedidoRequest(1L, 3))));

        assertEquals(5, respuesta.pedido().productos().getFirst().cantidad());
        assertEquals(5, teclado.getStock());
        assertEquals(64, respuesta.codigoVerificacion().length());
        assertEquals(EstadoPedido.PENDIENTE, respuesta.pedido().estado());
        verify(pedidoRepository).bloquearCliente("ana");
    }

    @Test
    void rechazaSegundoPendienteAntesDeConsultarProductos() {
        when(pedidoRepository.existsByNombreClienteIgnoreCaseAndEstado("Ana", EstadoPedido.PENDIENTE)).thenReturn(true);

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> servicio.crear(solicitud("Ana", 1L, 1)));

        assertEquals(HttpStatus.CONFLICT, error.getEstadoHttp());
        verifyNoInteractions(productoRepository);
    }

    @Test
    void rechazaProductoInexistenteSinCambiarStock() {
        when(pedidoRepository.existsByNombreClienteIgnoreCaseAndEstado("Ana", EstadoPedido.PENDIENTE)).thenReturn(false);
        when(productoRepository.findAllByIdForUpdate(anyCollection())).thenReturn(List.of());

        assertThrows(RecursoNoEncontradoException.class, () -> servicio.crear(solicitud("Ana", 77L, 1)));
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void validaTodoElStockAntesDeDescontarCualquierProducto() {
        Producto disponible = producto(1L, "Teclado", 10);
        Producto agotado = producto(2L, "Mouse", 1);
        when(pedidoRepository.existsByNombreClienteIgnoreCaseAndEstado("Ana", EstadoPedido.PENDIENTE)).thenReturn(false);
        when(productoRepository.findAllByIdForUpdate(anyCollection())).thenReturn(List.of(disponible, agotado));

        ReglaNegocioException error = assertThrows(ReglaNegocioException.class, () -> servicio.crear(
                new CrearPedidoRequest("Ana", List.of(new ProductoPedidoRequest(1L, 2), new ProductoPedidoRequest(2L, 2)))));

        assertEquals(HttpStatus.BAD_REQUEST, error.getEstadoHttp());
        assertEquals(10, disponible.getStock());
        assertEquals(1, agotado.getStock());
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void completaFlujoPendienteEnviadoRecibidoYRechazaTransicionesInvalidas() throws Exception {
        Pedido pedido = new Pedido("Ana", "codigo-seguro", List.of());
        asignarId(pedido, 9L);
        when(pedidoRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(pedido));

        assertEquals(EstadoPedido.PENDIENTE, pedido.getEstado());
        assertEquals(HttpStatus.CONFLICT, assertThrows(ReglaNegocioException.class,
                () -> servicio.recibir(9L, new RecibirPedidoRequest("codigo-seguro"))).getEstadoHttp());

        assertEquals(EstadoPedido.ENVIADO, servicio.enviar(9L).estado());
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ReglaNegocioException.class,
                () -> servicio.recibir(9L, new RecibirPedidoRequest("incorrecto"))).getEstadoHttp());
        assertEquals(EstadoPedido.ENVIADO, pedido.getEstado());

        assertEquals(EstadoPedido.RECIBIDO, servicio.recibir(9L, new RecibirPedidoRequest("codigo-seguro")).estado());
        assertEquals(HttpStatus.CONFLICT, assertThrows(ReglaNegocioException.class,
                () -> servicio.enviar(9L)).getEstadoHttp());
    }

    @Test
    void servicioDeEscrituraEsTransaccional() {
        assertNotNull(PedidoService.class.getAnnotation(Transactional.class));
    }

    private CrearPedidoRequest solicitud(String cliente, Long productoId, int cantidad) {
        return new CrearPedidoRequest(cliente, List.of(new ProductoPedidoRequest(productoId, cantidad)));
    }

    private Producto producto(Long id, String nombre, int stock) {
        Producto producto = new Producto(nombre, "", stock);
        try {
            Field campo = Producto.class.getDeclaredField("id");
            campo.setAccessible(true);
            campo.set(producto, id);
            return producto;
        } catch (ReflectiveOperationException error) {
            throw new AssertionError(error);
        }
    }

    private void asignarId(Pedido pedido, Long id) throws ReflectiveOperationException {
        Field campo = Pedido.class.getDeclaredField("id");
        campo.setAccessible(true);
        campo.set(pedido, id);
    }
}
