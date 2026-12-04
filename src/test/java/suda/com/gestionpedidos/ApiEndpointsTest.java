package suda.com.gestionpedidos;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import suda.com.gestionpedidos.controller.PedidosController;
import suda.com.gestionpedidos.controller.ProductosController;
import suda.com.gestionpedidos.dto.PedidoResponse;
import suda.com.gestionpedidos.dto.ProductoResponse;
import suda.com.gestionpedidos.enums.EstadoPedido;
import suda.com.gestionpedidos.exception.GlobalExceptionHandler;
import suda.com.gestionpedidos.exception.ReglaNegocioException;
import suda.com.gestionpedidos.exception.RecursoNoEncontradoException;
import suda.com.gestionpedidos.service.PedidoService;
import suda.com.gestionpedidos.service.ProductoService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ApiEndpointsTest {
    private ProductoService productoService;
    private PedidoService pedidoService;
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        productoService = mock(ProductoService.class);
        pedidoService = mock(PedidoService.class);
        mvc = MockMvcBuilders.standaloneSetup(new ProductosController(productoService), new PedidosController(pedidoService))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test
    void crearProductoDevuelve201() throws Exception {
        when(productoService.crear(any())).thenReturn(new ProductoResponse(1L, "Teclado", "", 4));
        mvc.perform(post("/api/productos").contentType(APPLICATION_JSON)
                        .content("{\"nombre\":\"Teclado\",\"descripcion\":\"\",\"stock\":4}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void reglasYRecursosSeConviertenEnHttp409Y404() throws Exception {
        when(pedidoService.crear(any())).thenThrow(new ReglaNegocioException("Ya tiene un pendiente", org.springframework.http.HttpStatus.CONFLICT));
        mvc.perform(post("/api/pedidos").contentType(APPLICATION_JSON)
                        .content("{\"nombreCliente\":\"Ana\",\"productos\":[{\"productoId\":1,\"cantidad\":1}]}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.mensaje").value("Ya tiene un pendiente"));

        when(productoService.obtener(99L)).thenThrow(new RecursoNoEncontradoException("No se encontró el producto con ID 99"));
        mvc.perform(get("/api/productos/99")).andExpect(status().isNotFound()).andExpect(jsonPath("$.estado").value(404));
    }

    @Test
    void endpointRecibirExponeSoloElFlujoSolicitado() throws Exception {
        when(pedidoService.enviar(8L)).thenReturn(new PedidoResponse(8L, "Ana", EstadoPedido.ENVIADO, LocalDateTime.now(), List.of()));
        mvc.perform(put("/api/pedidos/8/enviar")).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("ENVIADO"));
        verify(pedidoService).enviar(8L);
    }

    @Test
    void controladoresDeclaranExactamenteLasOchoRutasPermitidas() {
        assertEquals(Set.of("POST /api/productos", "GET /api/productos", "GET /api/productos/{id}"), rutas(ProductosController.class));
        assertEquals(Set.of("POST /api/pedidos", "GET /api/pedidos", "GET /api/pedidos/{id}",
                "PUT /api/pedidos/{id}/enviar", "PUT /api/pedidos/{id}/recibir"), rutas(PedidosController.class));
    }

    private Set<String> rutas(Class<?> controller) {
        String base = controller.getAnnotation(RequestMapping.class).value()[0];
        return Arrays.stream(controller.getDeclaredMethods()).flatMap(metodo -> {
            if (metodo.isAnnotationPresent(GetMapping.class)) {
                return sufijos(metodo.getAnnotation(GetMapping.class).value()).map(ruta -> "GET " + base + ruta);
            }
            if (metodo.isAnnotationPresent(PostMapping.class)) {
                return sufijos(metodo.getAnnotation(PostMapping.class).value()).map(ruta -> "POST " + base + ruta);
            }
            if (metodo.isAnnotationPresent(PutMapping.class)) {
                return sufijos(metodo.getAnnotation(PutMapping.class).value()).map(ruta -> "PUT " + base + ruta);
            }
            return java.util.stream.Stream.empty();
        }).collect(Collectors.toSet());
    }

    private java.util.stream.Stream<String> sufijos(String[] rutas) {
        return rutas.length == 0 ? java.util.stream.Stream.of("") : Arrays.stream(rutas);
    }
}
