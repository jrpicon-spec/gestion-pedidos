package suda.com.gestionpedidos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import suda.com.gestionpedidos.enums.EstadoPedido;
import suda.com.gestionpedidos.model.Pedido;

import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    boolean existsByNombreClienteIgnoreCaseAndEstado(String nombreCliente, EstadoPedido estado);
    boolean existsByCodigoVerificacion(String codigoVerificacion);

    // Serializa creaciones del mismo cliente incluso cuando todavía no hay una fila que bloquear.
    @Query(value = "with bloqueo as (select pg_advisory_xact_lock(hashtextextended(:nombreCliente, 0))) select 1 from bloqueo", nativeQuery = true)
    Integer bloquearCliente(@Param("nombreCliente") String nombreCliente);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pedido p where p.id = :id")
    Optional<Pedido> findByIdForUpdate(@Param("id") Long id);
}
