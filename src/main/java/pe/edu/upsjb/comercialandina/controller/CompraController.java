package pe.edu.upsjb.comercialandina.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.upsjb.comercialandina.dto.ApiDtos.*;
import pe.edu.upsjb.comercialandina.service.OperacionService;

@RestController
@RequestMapping("/api/compras")
public class CompraController {
  private final OperacionService servicio;

  public CompraController(OperacionService servicio) {
    this.servicio = servicio;
  }

  @PostMapping
  public ResponseEntity<CompraResponse> crear(@Valid @RequestBody CompraRequest r) {
    CompraResponse respuesta = servicio.comprar(r);
    return ResponseEntity.created(URI.create("/api/compras/" + respuesta.id())).body(respuesta);
  }

  @GetMapping
  public List<CompraResponse> listar() {
    return servicio.compras();
  }

  @GetMapping("/{id}")
  public CompraResponse obtener(@PathVariable Long id) {
    return servicio.compra(id);
  }
}
