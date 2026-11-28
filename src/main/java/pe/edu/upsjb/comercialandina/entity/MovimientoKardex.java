package pe.edu.upsjb.comercialandina.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.hibernate.annotations.Check;

@Entity
@Table(
    name = "movimiento_kardex",
    indexes = @Index(name = "idx_kardex_producto_fecha_id", columnList = "producto_id,fecha,id"))
@Check(
    constraints =
        "cantidad > 0 and importe >= 0 and stock_posterior >= 0 and valor_saldo >= 0 and ((tipo ="
            + " 'ENTRADA' and compra_id is not null and venta_id is null) or (tipo = 'SALIDA' and"
            + " venta_id is not null and compra_id is null))")
public class MovimientoKardex {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(nullable = false)
  private Producto producto;

  @Column(nullable = false)
  private LocalDate fecha;

  @Column(nullable = false)
  private Instant registradoEn;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 10)
  private TipoMovimiento tipo;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "compra_id")
  private Compra compra;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "venta_id")
  private Venta venta;

  @Column(nullable = false, precision = 24, scale = 6)
  private BigDecimal cantidad;

  @Column(nullable = false, precision = 38, scale = 12)
  private BigDecimal costoUnitario;

  @Column(nullable = false, precision = 38, scale = 12)
  private BigDecimal importe;

  @Column(nullable = false, precision = 38, scale = 12)
  private BigDecimal ajusteRedondeo;

  @Column(nullable = false, precision = 24, scale = 6)
  private BigDecimal stockPosterior;

  @Column(nullable = false, precision = 38, scale = 12)
  private BigDecimal costoPromedioPosterior;

  @Column(nullable = false, precision = 38, scale = 12)
  private BigDecimal valorSaldo;

  protected MovimientoKardex() {}

  public Long getId() {
    return id;
  }

  public Producto getProducto() {
    return producto;
  }

  public LocalDate getFecha() {
    return fecha;
  }

  public Instant getRegistradoEn() {
    return registradoEn;
  }

  public TipoMovimiento getTipo() {
    return tipo;
  }

  public Compra getCompra() {
    return compra;
  }

  public Venta getVenta() {
    return venta;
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

  public BigDecimal getAjusteRedondeo() {
    return ajusteRedondeo;
  }

  public BigDecimal getStockPosterior() {
    return stockPosterior;
  }

  public BigDecimal getCostoPromedioPosterior() {
    return costoPromedioPosterior;
  }

  public BigDecimal getValorSaldo() {
    return valorSaldo;
  }

  public MovimientoKardex(
      Inventario inv,
      LocalDate fecha,
      TipoMovimiento tipo,
      Compra compra,
      Venta venta,
      BigDecimal cantidad,
      BigDecimal costoUnitario,
      BigDecimal importe,
      BigDecimal ajusteRedondeo) {
    this.producto = inv.getProducto();
    this.fecha = fecha;
    this.registradoEn = Instant.now();
    this.tipo = tipo;
    this.compra = compra;
    this.venta = venta;
    this.cantidad = cantidad;
    this.costoUnitario = costoUnitario;
    this.importe = importe;
    this.ajusteRedondeo = ajusteRedondeo;
    this.stockPosterior = inv.getStock();
    this.costoPromedioPosterior = inv.getCostoPromedio();
    this.valorSaldo = inv.getValorTotal();
  }
}
