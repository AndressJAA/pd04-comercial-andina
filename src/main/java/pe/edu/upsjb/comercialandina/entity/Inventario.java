package pe.edu.upsjb.comercialandina.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "inventario")
@Check(
    constraints =
        "stock >= 0 and costo_promedio >= 0 and valor_total >= 0 and (stock <> 0 or valor_total ="
            + " 0)")
public class Inventario {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "producto_id", nullable = false, unique = true)
  private Producto producto;

  @Column(nullable = false, precision = 24, scale = 6)
  private BigDecimal stock;

  @Column(nullable = false, precision = 38, scale = 12)
  private BigDecimal costoPromedio;

  @Column(nullable = false, precision = 38, scale = 12)
  private BigDecimal valorTotal;

  @Column private LocalDate ultimaFecha;
  @Version private long version;

  protected Inventario() {}

  public Long getId() {
    return id;
  }

  public Producto getProducto() {
    return producto;
  }

  public BigDecimal getStock() {
    return stock;
  }

  public BigDecimal getCostoPromedio() {
    return costoPromedio;
  }

  public BigDecimal getValorTotal() {
    return valorTotal;
  }

  public LocalDate getUltimaFecha() {
    return ultimaFecha;
  }

  public long getVersion() {
    return version;
  }

  public Inventario(Producto producto) {
    this.producto = producto;
    stock = BigDecimal.ZERO;
    costoPromedio = BigDecimal.ZERO;
    valorTotal = BigDecimal.ZERO;
  }

  public void actualizar(
      BigDecimal stock, BigDecimal costoPromedio, BigDecimal valorTotal, LocalDate fecha) {
    this.stock = stock;
    this.costoPromedio = costoPromedio;
    this.valorTotal = valorTotal;
    this.ultimaFecha = fecha;
  }
}
