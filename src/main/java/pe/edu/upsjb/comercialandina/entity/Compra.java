package pe.edu.upsjb.comercialandina.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "compra")
public class Compra {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private LocalDate fecha;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(nullable = false)
  private Proveedor proveedor;

  @Column(nullable = false, precision = 38, scale = 12)
  private BigDecimal total;

  @OneToMany(mappedBy = "compra", cascade = CascadeType.ALL)
  @OrderBy("id ASC")
  private List<DetalleCompra> detalles;

  protected Compra() {}

  public Long getId() {
    return id;
  }

  public LocalDate getFecha() {
    return fecha;
  }

  public Proveedor getProveedor() {
    return proveedor;
  }

  public BigDecimal getTotal() {
    return total;
  }

  public List<DetalleCompra> getDetalles() {
    return detalles;
  }

  public Compra(LocalDate fecha, Proveedor proveedor) {
    this.fecha = fecha;
    this.proveedor = proveedor;
    this.total = BigDecimal.ZERO;
    this.detalles = new ArrayList<>();
  }

  public void agregar(DetalleCompra detalle) {
    detalles.add(detalle);
    total = total.add(detalle.getImporte());
  }
}
