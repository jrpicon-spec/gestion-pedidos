package suda.com.gestionpedidos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import suda.com.gestionpedidos.enums.EstadoPedido;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "pedidos", uniqueConstraints = @UniqueConstraint(name = "uk_pedidos_codigo_verificacion", columnNames = "codigo_verificacion"))
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre_cliente", nullable = false, length = 150)
    private String nombreCliente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPedido estado;

    @Column(name = "codigo_verificacion", nullable = false, length = 64)
    private String codigoVerificacion;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "productos", nullable = false, columnDefinition = "jsonb")
    private List<DetalleProductoPedido> productos;

    protected Pedido() {
    }

    public Pedido(String nombreCliente, String codigoVerificacion, List<DetalleProductoPedido> productos) {
        this.nombreCliente = nombreCliente;
        this.codigoVerificacion = codigoVerificacion;
        this.productos = productos;
        this.estado = EstadoPedido.PENDIENTE;
        this.fechaCreacion = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getNombreCliente() { return nombreCliente; }
    public EstadoPedido getEstado() { return estado; }
    public String getCodigoVerificacion() { return codigoVerificacion; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public List<DetalleProductoPedido> getProductos() { return productos; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }
}
