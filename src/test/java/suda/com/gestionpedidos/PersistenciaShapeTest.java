package suda.com.gestionpedidos;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import suda.com.gestionpedidos.model.DetalleProductoPedido;
import suda.com.gestionpedidos.model.Pedido;
import suda.com.gestionpedidos.model.Producto;
import suda.com.gestionpedidos.repository.PedidoRepository;
import suda.com.gestionpedidos.repository.ProductoRepository;

import jakarta.persistence.Entity;
import jakarta.persistence.LockModeType;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PersistenciaShapeTest {
    @Test
    void elModeloDeclaraSolamenteLasDosEntidadesRequeridasYJsonb() throws Exception {
        List<Class<?>> entidades = List.of(Producto.class, Pedido.class, DetalleProductoPedido.class).stream()
                .filter(tipo -> tipo.isAnnotationPresent(Entity.class)).toList();

        assertEquals(List.of(Producto.class, Pedido.class), entidades);
        Field productos = Pedido.class.getDeclaredField("productos");
        assertEquals(SqlTypes.JSON, productos.getAnnotation(JdbcTypeCode.class).value());
        assertTrue(productos.getAnnotation(jakarta.persistence.Column.class).columnDefinition().contains("jsonb"));
    }

    @Test
    void repositoriosDeclaranBloqueosParaCreacionYTransiciones() throws Exception {
        var cliente = PedidoRepository.class.getMethod("bloquearCliente", String.class).getAnnotation(Query.class);
        assertTrue(cliente.nativeQuery());
        assertTrue(cliente.value().contains("pg_advisory_xact_lock"));
        assertEquals(LockModeType.PESSIMISTIC_WRITE,
                PedidoRepository.class.getMethod("findByIdForUpdate", Long.class).getAnnotation(Lock.class).value());
        assertEquals(LockModeType.PESSIMISTIC_WRITE,
                ProductoRepository.class.getMethod("findAllByIdForUpdate", java.util.Collection.class).getAnnotation(Lock.class).value());
    }
}
