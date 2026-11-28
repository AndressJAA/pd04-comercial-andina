package pe.edu.upsjb.comercialandina.entity;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "cliente")
public class Cliente {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 20)
  private String documento;

  @Column(nullable = false, length = 200)
  private String nombre;

  protected Cliente() {}

  public Long getId() {
    return id;
  }

  public String getDocumento() {
    return documento;
  }

  public String getNombre() {
    return nombre;
  }

  public Cliente(String documento, String nombre) {
    this.documento = documento;
    this.nombre = nombre;
  }
}
