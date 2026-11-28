package pe.edu.upsjb.comercialandina.controller;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import pe.edu.upsjb.comercialandina.dto.ApiDtos.*;
import pe.edu.upsjb.comercialandina.service.InventarioService;

@RestController
@RequestMapping("/api")
public class InventarioController {
  private final InventarioService servicio;

  public InventarioController(InventarioService servicio) {
    this.servicio = servicio;
  }

  @GetMapping("/inventario")
  public List<InventarioResponse> listar() {
    return servicio.listar();
  }

  @GetMapping("/inventario/{productoId}")
  public InventarioResponse obtener(@PathVariable Long productoId) {
    return servicio.obtener(productoId);
  }

  @GetMapping("/kardex/{productoId}")
  public List<KardexResponse> kardex(@PathVariable Long productoId) {
    return servicio.kardex(productoId);
  }
}
