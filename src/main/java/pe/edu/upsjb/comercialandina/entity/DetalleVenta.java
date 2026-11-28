package pe.edu.upsjb.comercialandina.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "detalle_venta")
@Check(constraints = "cantidad > 0 and importe >= 0")
public class DetalleVenta {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(nullable = false)
  private Venta venta;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(nullable = false)
  private Producto producto;

  @Column(nullable = false, precision = 24, scale = 6)
  private BigDecimal cantidad;

  @Column(nullable = false, precision = 38, scale = 12)
  private BigDecimal precioVenta;

  @Column(nullable = false, precision = 38, scale = 12)
  private BigDecimal importe;

  @Column(nullable = false, precision = 38, scale = 12)
  private BigDecimal costoUnitarioSalida;

  @Column(nullable = false, precision = 38, scale = 12)
  private BigDecimal valorSalida;

  protected DetalleVenta() {}

  public Long getId() {
    return id;
  }

  public Venta getVenta() {
    return venta;
  }

  public Producto getProducto() {
    return producto;
  }

  public BigDecimal getCantidad() {
    return cantidad;
  }

  public BigDecimal getPrecioVenta() {
    return precioVenta;
  }

  public BigDecimal getImporte() {
    return importe;
  }

  public BigDecimal getCostoUnitarioSalida() {
    return costoUnitarioSalida;
  }

  public BigDecimal getValorSalida() {
    return valorSalida;
  }

  public DetalleVenta(
      Venta operacion,
      Producto producto,
      BigDecimal cantidad,
      BigDecimal precioVenta,
      BigDecimal importe,
      BigDecimal costoUnitarioSalida,
      BigDecimal valorSalida) {
    this.venta = operacion;
    this.producto = producto;
    this.cantidad = cantidad;
    this.precioVenta = precioVenta;
    this.importe = importe;
    this.costoUnitarioSalida = costoUnitarioSalida;
    this.valorSalida = valorSalida;
  }
}
