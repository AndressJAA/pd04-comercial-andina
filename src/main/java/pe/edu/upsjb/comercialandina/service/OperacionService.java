package pe.edu.upsjb.comercialandina.service;

import static pe.edu.upsjb.comercialandina.service.Decimales.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import pe.edu.upsjb.comercialandina.dto.ApiDtos.*;
import pe.edu.upsjb.comercialandina.entity.*;
import pe.edu.upsjb.comercialandina.exception.*;
import pe.edu.upsjb.comercialandina.repository.*;

@Service
@Validated
@Transactional(readOnly = true)
public class OperacionService {
  private final CompraRepository compras;
  private final VentaRepository ventas;
  private final ProveedorRepository proveedores;
  private final ClienteRepository clientes;
  private final InventarioRepository inventarios;
  private final MovimientoKardexRepository movimientos;

  public OperacionService(
      CompraRepository compras,
      VentaRepository ventas,
      ProveedorRepository proveedores,
      ClienteRepository clientes,
      InventarioRepository inventarios,
      MovimientoKardexRepository movimientos) {
    this.compras = compras;
    this.ventas = ventas;
    this.proveedores = proveedores;
    this.clientes = clientes;
    this.inventarios = inventarios;
    this.movimientos = movimientos;
  }

  /** Lock one row at a time, always in ascending product order, including repeated products. */
  private Map<Long, Inventario> bloquear(Collection<Long> ids, LocalDate fecha) {
    Map<Long, Inventario> resultado = new TreeMap<>();
    for (Long id : new TreeSet<>(ids)) {
      Inventario inv =
          inventarios
              .bloquearPorProducto(id)
              .orElseThrow(() -> new NoEncontradoException("Producto no encontrado: " + id));
      if (inv.getUltimaFecha() != null && fecha.isBefore(inv.getUltimaFecha()))
        throw new ConflictoException(
            "La fecha no puede ser anterior al ultimo movimiento del producto " + id);
      resultado.put(id, inv);
    }
    return resultado;
  }

  @Transactional
  public CompraResponse comprar(@Valid CompraRequest r) {
    Proveedor proveedor =
        proveedores
            .findById(r.proveedorId())
            .orElseThrow(
                () -> new NoEncontradoException("Proveedor no encontrado: " + r.proveedorId()));
    Map<Long, Inventario> stocks =
        bloquear(r.detalles().stream().map(CompraDetalleRequest::productoId).toList(), r.fecha());
    Compra compra = new Compra(r.fecha(), proveedor);
    for (CompraDetalleRequest d : r.detalles()) {
      Inventario inv = stocks.get(d.productoId());
      compra.agregar(
          new DetalleCompra(
              compra,
              inv.getProducto(),
              d.cantidad(),
              d.costoUnitario(),
              interno(d.cantidad().multiply(d.costoUnitario()))));
    }
    compras.saveAndFlush(compra);
    for (DetalleCompra d : compra.getDetalles()) {
      Inventario inv = stocks.get(d.getProducto().getId());
      BigDecimal stock = inv.getStock().add(d.getCantidad());
      BigDecimal valor = interno(inv.getValorTotal().add(d.getImporte()));
      inv.actualizar(stock, promedio(valor, stock), valor, r.fecha());
      movimientos.saveAndFlush(
          new MovimientoKardex(
              inv,
              r.fecha(),
              TipoMovimiento.ENTRADA,
              compra,
              null,
              d.getCantidad(),
              d.getCostoUnitario(),
              d.getImporte(),
              BigDecimal.ZERO));
    }
    return Mapeador.compra(compra);
  }

  @Transactional
  public VentaResponse vender(@Valid VentaRequest r) {
    Cliente cliente =
        clientes
            .findById(r.clienteId())
            .orElseThrow(
                () -> new NoEncontradoException("Cliente no encontrado: " + r.clienteId()));
    Map<Long, Inventario> stocks =
        bloquear(r.detalles().stream().map(VentaDetalleRequest::productoId).toList(), r.fecha());
    Map<Long, BigDecimal> cantidades = new TreeMap<>();
    r.detalles().forEach(d -> cantidades.merge(d.productoId(), d.cantidad(), BigDecimal::add));
    cantidades.forEach(
        (id, cantidad) -> {
          if (stocks.get(id).getStock().compareTo(cantidad) < 0)
            throw new ConflictoException(
                "Stock insuficiente para producto "
                    + id
                    + ". Disponible: "
                    + stocks.get(id).getStock()
                    + ", solicitado: "
                    + cantidad);
        });
    Venta venta = new Venta(r.fecha(), cliente);
    // The document and every movement share this transaction. Nothing is committed early.
    ventas.saveAndFlush(venta);
    for (VentaDetalleRequest d : r.detalles()) {
      Inventario inv = stocks.get(d.productoId());
      BigDecimal costo = inv.getCostoPromedio();
      BigDecimal stock = inv.getStock().subtract(d.cantidad());
      BigDecimal salidaTeorica = interno(d.cantidad().multiply(costo));
      // Ledger value is authoritative. Exhaustion absorbs the sub-cent rounding residual.
      BigDecimal salida =
          stock.signum() == 0 ? inv.getValorTotal() : salidaTeorica.min(inv.getValorTotal());
      BigDecimal ajuste = interno(salida.subtract(salidaTeorica));
      BigDecimal valor = interno(inv.getValorTotal().subtract(salida));
      inv.actualizar(
          stock, stock.signum() == 0 ? interno(BigDecimal.ZERO) : costo, valor, r.fecha());
      venta.agregar(
          new DetalleVenta(
              venta,
              inv.getProducto(),
              d.cantidad(),
              d.precioVenta(),
              interno(d.cantidad().multiply(d.precioVenta())),
              costo,
              salida));
      movimientos.saveAndFlush(
          new MovimientoKardex(
              inv,
              r.fecha(),
              TipoMovimiento.SALIDA,
              null,
              venta,
              d.cantidad(),
              costo,
              salida,
              ajuste));
    }
    ventas.saveAndFlush(venta);
    return Mapeador.venta(venta);
  }

  public List<CompraResponse> compras() {
    return compras.findAll(Sort.by("id")).stream().map(Mapeador::compra).toList();
  }

  public CompraResponse compra(Long id) {
    return Mapeador.compra(
        compras
            .findById(id)
            .orElseThrow(() -> new NoEncontradoException("Compra no encontrada: " + id)));
  }

  public List<VentaResponse> ventas() {
    return ventas.findAll(Sort.by("id")).stream().map(Mapeador::venta).toList();
  }

  public VentaResponse venta(Long id) {
    return Mapeador.venta(
        ventas
            .findById(id)
            .orElseThrow(() -> new NoEncontradoException("Venta no encontrada: " + id)));
  }
}
