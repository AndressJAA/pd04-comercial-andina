package pe.edu.upsjb.comercialandina.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.upsjb.comercialandina.dto.ApiDtos.*;
import pe.edu.upsjb.comercialandina.service.OperacionService;

@RestController
@RequestMapping("/api/ventas")
public class VentaController {
  private final OperacionService servicio;

  public VentaController(OperacionService servicio) {
    this.servicio = servicio;
  }

  @PostMapping
  public ResponseEntity<VentaResponse> crear(@Valid @RequestBody VentaRequest r) {
    VentaResponse respuesta = servicio.vender(r);
    return ResponseEntity.created(URI.create("/api/ventas/" + respuesta.id())).body(respuesta);
  }

  @GetMapping
  public List<VentaResponse> listar() {
    return servicio.ventas();
  }

  @GetMapping("/{id}")
  public VentaResponse obtener(@PathVariable Long id) {
    return servicio.venta(id);
  }
}
