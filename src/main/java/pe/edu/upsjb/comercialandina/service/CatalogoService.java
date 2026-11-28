package pe.edu.upsjb.comercialandina.service;

import java.util.*;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upsjb.comercialandina.dto.ApiDtos.*;
import pe.edu.upsjb.comercialandina.entity.*;
import pe.edu.upsjb.comercialandina.exception.NoEncontradoException;
import pe.edu.upsjb.comercialandina.repository.*;

@Service
@Transactional(readOnly = true)
public class CatalogoService {
  private final ProductoRepository productos;
  private final ProveedorRepository proveedores;
  private final ClienteRepository clientes;
  private final InventarioRepository inventarios;

  public CatalogoService(
      ProductoRepository productos,
      ProveedorRepository proveedores,
      ClienteRepository clientes,
      InventarioRepository inventarios) {
    this.productos = productos;
    this.proveedores = proveedores;
    this.clientes = clientes;
    this.inventarios = inventarios;
  }

  @Transactional
  public ProductoResponse crearProducto(ProductoRequest r) {
    Producto p =
        productos.save(
            new Producto(
                r.codigo().trim().toUpperCase(Locale.ROOT),
                r.descripcion().trim(),
                r.unidadMedida().trim(),
                r.precioVenta()));
    inventarios.saveAndFlush(new Inventario(p));
    return Mapeador.producto(p);
  }

  public List<ProductoResponse> productos() {
    return productos.findAll(Sort.by("id")).stream().map(Mapeador::producto).toList();
  }

  public ProductoResponse producto(Long id) {
    return Mapeador.producto(
        productos
            .findById(id)
            .orElseThrow(() -> new NoEncontradoException("Producto no encontrado: " + id)));
  }

  @Transactional
  public TerceroResponse crearProveedor(TerceroRequest r) {
    return Mapeador.proveedor(
        proveedores.saveAndFlush(new Proveedor(r.documento().trim(), r.nombre().trim())));
  }

  public List<TerceroResponse> proveedores() {
    return proveedores.findAll(Sort.by("id")).stream().map(Mapeador::proveedor).toList();
  }

  public TerceroResponse proveedor(Long id) {
    return Mapeador.proveedor(
        proveedores
            .findById(id)
            .orElseThrow(() -> new NoEncontradoException("Proveedor no encontrado: " + id)));
  }

  @Transactional
  public TerceroResponse crearCliente(TerceroRequest r) {
    return Mapeador.cliente(
        clientes.saveAndFlush(new Cliente(r.documento().trim(), r.nombre().trim())));
  }

  public List<TerceroResponse> clientes() {
    return clientes.findAll(Sort.by("id")).stream().map(Mapeador::cliente).toList();
  }

  public TerceroResponse cliente(Long id) {
    return Mapeador.cliente(
        clientes
            .findById(id)
            .orElseThrow(() -> new NoEncontradoException("Cliente no encontrado: " + id)));
  }
}
