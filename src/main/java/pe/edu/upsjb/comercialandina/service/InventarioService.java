package pe.edu.upsjb.comercialandina.service;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upsjb.comercialandina.dto.ApiDtos.*;
import pe.edu.upsjb.comercialandina.exception.NoEncontradoException;
import pe.edu.upsjb.comercialandina.repository.*;

@Service
@Transactional(readOnly = true)
public class InventarioService {
  private final InventarioRepository inventarios;
  private final MovimientoKardexRepository movimientos;

  public InventarioService(
      InventarioRepository inventarios, MovimientoKardexRepository movimientos) {
    this.inventarios = inventarios;
    this.movimientos = movimientos;
  }

  public List<InventarioResponse> listar() {
    return inventarios.findAll(Sort.by("producto.id")).stream().map(Mapeador::inventario).toList();
  }

  public InventarioResponse obtener(Long id) {
    return Mapeador.inventario(
        inventarios
            .findByProductoId(id)
            .orElseThrow(() -> new NoEncontradoException("Producto no encontrado: " + id)));
  }

  public List<KardexResponse> kardex(Long id) {
    obtener(id);
    return movimientos.findByProductoIdOrderByFechaAscIdAsc(id).stream()
        .map(Mapeador::kardex)
        .toList();
  }
}
