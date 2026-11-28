package pe.edu.upsjb.comercialandina.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.upsjb.comercialandina.dto.ApiDtos.*;
import pe.edu.upsjb.comercialandina.service.CatalogoService;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {
  private final CatalogoService servicio;

  public ProductoController(CatalogoService servicio) {
    this.servicio = servicio;
  }

  @PostMapping
  public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest r) {
    ProductoResponse respuesta = servicio.crearProducto(r);
    return ResponseEntity.created(URI.create("/api/productos/" + respuesta.id())).body(respuesta);
  }

  @GetMapping
  public List<ProductoResponse> listar() {
    return servicio.productos();
  }

  @GetMapping("/{id}")
  public ProductoResponse obtener(@PathVariable Long id) {
    return servicio.producto(id);
  }
}
