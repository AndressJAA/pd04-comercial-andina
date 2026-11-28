package pe.edu.upsjb.comercialandina.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;

/** API contracts: entities never leave the service layer. Monetary display uses two decimals. */
public final class ApiDtos {
  private ApiDtos() {}

  public record ProductoRequest(
      @NotBlank @Size(max = 40) String codigo,
      @NotBlank @Size(max = 200) String descripcion,
      @NotBlank @Size(max = 30) String unidadMedida,
      @NotNull @DecimalMin("0.00") @Digits(integer = 12, fraction = 2) BigDecimal precioVenta) {}

  public record TerceroRequest(
      @NotBlank @Size(max = 20) String documento, @NotBlank @Size(max = 200) String nombre) {}

  public record CompraDetalleRequest(
      @NotNull @Positive Long productoId,
      @NotNull @DecimalMin(value = "0", inclusive = false) @Digits(integer = 12, fraction = 6)
          BigDecimal cantidad,
      @NotNull @DecimalMin(value = "0", inclusive = false) @Digits(integer = 12, fraction = 6)
          BigDecimal costoUnitario) {}

  public record VentaDetalleRequest(
      @NotNull @Positive Long productoId,
      @NotNull @DecimalMin(value = "0", inclusive = false) @Digits(integer = 12, fraction = 6)
          BigDecimal cantidad,
      @NotNull @DecimalMin("0") @Digits(integer = 12, fraction = 2) BigDecimal precioVenta) {}

  public record CompraRequest(
      @NotNull LocalDate fecha,
      @NotNull @Positive Long proveedorId,
      @NotEmpty @Size(max = 100) List<@NotNull @Valid CompraDetalleRequest> detalles) {}

  public record VentaRequest(
      @NotNull LocalDate fecha,
      @NotNull @Positive Long clienteId,
      @NotEmpty @Size(max = 100) List<@NotNull @Valid VentaDetalleRequest> detalles) {}

  public record ProductoResponse(
      Long id, String codigo, String descripcion, String unidadMedida, BigDecimal precioVenta) {}

  public record TerceroResponse(Long id, String documento, String nombre) {}

  public record CompraDetalleResponse(
      Long id,
      Long productoId,
      BigDecimal cantidad,
      BigDecimal costoUnitario,
      BigDecimal importe,
      BigDecimal importeInterno) {}

  public record VentaDetalleResponse(
      Long id,
      Long productoId,
      BigDecimal cantidad,
      BigDecimal precioVenta,
      BigDecimal importe,
      BigDecimal importeInterno,
      BigDecimal costoUnitarioSalida,
      BigDecimal valorSalida) {}

  public record CompraResponse(
      Long id,
      LocalDate fecha,
      Long proveedorId,
      String moneda,
      BigDecimal total,
      BigDecimal totalInterno,
      List<CompraDetalleResponse> detalles) {}

  public record VentaResponse(
      Long id,
      LocalDate fecha,
      Long clienteId,
      String moneda,
      BigDecimal total,
      BigDecimal totalInterno,
      List<VentaDetalleResponse> detalles) {}

  public record InventarioResponse(
      Long productoId,
      String codigo,
      String descripcion,
      String moneda,
      BigDecimal stock,
      BigDecimal costoPromedio,
      BigDecimal valorTotal,
      BigDecimal valorTotalMonetario) {}

  public record KardexResponse(
      Long id,
      LocalDate fecha,
      Instant registradoEn,
      String tipo,
      String documentoOrigen,
      Long operacionId,
      Long productoId,
      String moneda,
      BigDecimal cantidadEntrada,
      BigDecimal valorEntrada,
      BigDecimal cantidadSalida,
      BigDecimal valorSalida,
      BigDecimal costoUnitario,
      BigDecimal importeMonetario,
      BigDecimal ajusteRedondeo,
      BigDecimal stockPosterior,
      BigDecimal costoPromedioPosterior,
      BigDecimal valorSaldo,
      BigDecimal valorSaldoMonetario) {}
}
