package pe.edu.upsjb.comercialandina.service;

import static pe.edu.upsjb.comercialandina.service.Decimales.*;

import java.math.BigDecimal;
import pe.edu.upsjb.comercialandina.dto.ApiDtos.*;
import pe.edu.upsjb.comercialandina.entity.*;

final class Mapeador {
  private Mapeador() {}

  static ProductoResponse producto(Producto p) {
    return new ProductoResponse(
        p.getId(),
        p.getCodigo(),
        p.getDescripcion(),
        p.getUnidadMedida(),
        moneda(p.getPrecioVenta()));
  }

  static TerceroResponse proveedor(Proveedor p) {
    return new TerceroResponse(p.getId(), p.getDocumento(), p.getNombre());
  }

  static TerceroResponse cliente(Cliente p) {
    return new TerceroResponse(p.getId(), p.getDocumento(), p.getNombre());
  }

  static CompraResponse compra(Compra c) {
    return new CompraResponse(
        c.getId(),
        c.getFecha(),
        c.getProveedor().getId(),
        "PEN",
        moneda(c.getTotal()),
        interno(c.getTotal()),
        c.getDetalles().stream()
            .map(
                d ->
                    new CompraDetalleResponse(
                        d.getId(),
                        d.getProducto().getId(),
                        d.getCantidad(),
                        interno(d.getCostoUnitario()),
                        moneda(d.getImporte()),
                        interno(d.getImporte())))
            .toList());
  }

  static VentaResponse venta(Venta v) {
    return new VentaResponse(
        v.getId(),
        v.getFecha(),
        v.getCliente().getId(),
        "PEN",
        moneda(v.getTotal()),
        interno(v.getTotal()),
        v.getDetalles().stream()
            .map(
                d ->
                    new VentaDetalleResponse(
                        d.getId(),
                        d.getProducto().getId(),
                        d.getCantidad(),
                        moneda(d.getPrecioVenta()),
                        moneda(d.getImporte()),
                        interno(d.getImporte()),
                        interno(d.getCostoUnitarioSalida()),
                        interno(d.getValorSalida())))
            .toList());
  }

  static InventarioResponse inventario(Inventario i) {
    return new InventarioResponse(
        i.getProducto().getId(),
        i.getProducto().getCodigo(),
        i.getProducto().getDescripcion(),
        "PEN",
        i.getStock(),
        interno(i.getCostoPromedio()),
        interno(i.getValorTotal()),
        moneda(i.getValorTotal()));
  }

  static KardexResponse kardex(MovimientoKardex m) {
    boolean entrada = m.getTipo() == TipoMovimiento.ENTRADA;
    Long origen = entrada ? m.getCompra().getId() : m.getVenta().getId();
    return new KardexResponse(
        m.getId(),
        m.getFecha(),
        m.getRegistradoEn(),
        m.getTipo().name(),
        (entrada ? "COMPRA-" : "VENTA-") + origen,
        origen,
        m.getProducto().getId(),
        "PEN",
        entrada ? m.getCantidad() : BigDecimal.ZERO,
        entrada ? interno(m.getImporte()) : interno(BigDecimal.ZERO),
        entrada ? BigDecimal.ZERO : m.getCantidad(),
        entrada ? interno(BigDecimal.ZERO) : interno(m.getImporte()),
        interno(m.getCostoUnitario()),
        moneda(m.getImporte()),
        interno(m.getAjusteRedondeo()),
        m.getStockPosterior(),
        interno(m.getCostoPromedioPosterior()),
        interno(m.getValorSaldo()),
        moneda(m.getValorSaldo()));
  }
}
