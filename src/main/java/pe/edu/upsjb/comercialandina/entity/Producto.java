package pe.edu.upsjb.comercialandina.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "producto")
@Check(constraints = "precio_venta >= 0")
public class Producto {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 40)
  private String codigo;

  @Column(nullable = false, length = 200)
  private String descripcion;

  @Column(nullable = false, length = 30)
  private String unidadMedida;

  @Column(nullable = false, precision = 18, scale = 2)
  private BigDecimal precioVenta;

  protected Producto() {}

  public Long getId() {
    return id;
  }

  public String getCodigo() {
    return codigo;
  }

  public String getDescripcion() {
    return descripcion;
  }

  public String getUnidadMedida() {
    return unidadMedida;
  }

  public BigDecimal getPrecioVenta() {
    return precioVenta;
  }

  public Producto(String codigo, String descripcion, String unidadMedida, BigDecimal precioVenta) {
    this.codigo = codigo;
    this.descripcion = descripcion;
    this.unidadMedida = unidadMedida;
    this.precioVenta = precioVenta;
  }
}
