package pe.edu.upsjb.comercialandina.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.upsjb.comercialandina.dto.ApiDtos.*;
import pe.edu.upsjb.comercialandina.service.CatalogoService;

@RestController
@RequestMapping("/api/proveedores")
public class ProveedorController {
  private final CatalogoService servicio;

  public ProveedorController(CatalogoService servicio) {
    this.servicio = servicio;
  }

  @PostMapping
  public ResponseEntity<TerceroResponse> crear(@Valid @RequestBody TerceroRequest r) {
    TerceroResponse respuesta = servicio.crearProveedor(r);
    return ResponseEntity.created(URI.create("/api/proveedores/" + respuesta.id())).body(respuesta);
  }

  @GetMapping
  public List<TerceroResponse> listar() {
    return servicio.proveedores();
  }

  @GetMapping("/{id}")
  public TerceroResponse obtener(@PathVariable Long id) {
    return servicio.proveedor(id);
  }
}
