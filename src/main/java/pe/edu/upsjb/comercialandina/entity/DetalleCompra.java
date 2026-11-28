package pe.edu.upsjb.comercialandina.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "detalle_compra")
@Check(constraints = "cantidad > 0 and importe >= 0")
public class DetalleCompra {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(nullable = false)
  private Compra compra;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(nullable = false)
  private Producto producto;

  @Column(nullable = false, precision = 24, scale = 6)
  private BigDecimal cantidad;

  @Column(nullable = false, precision = 38, scale = 12)
  private BigDecimal costoUnitario;

  @Column(nullable = false, precision = 38, scale = 12)
  private BigDecimal importe;

  protected DetalleCompra() {}

  public Long getId() {
    return id;
  }

  public Compra getCompra() {
    return compra;
  }

  public Producto getProducto() {
    return producto;
  }

  public BigDecimal getCantidad() {
    return cantidad;
  }

  public BigDecimal getCostoUnitario() {
    return costoUnitario;
  }

  public BigDecimal getImporte() {
    return importe;
  }

  public DetalleCompra(
      Compra operacion,
      Producto producto,
      BigDecimal cantidad,
      BigDecimal costoUnitario,
      BigDecimal importe) {
    this.compra = operacion;
    this.producto = producto;
    this.cantidad = cantidad;
    this.costoUnitario = costoUnitario;
    this.importe = importe;
  }
}
