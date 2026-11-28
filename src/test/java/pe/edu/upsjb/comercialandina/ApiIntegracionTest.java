package pe.edu.upsjb.comercialandina;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upsjb.comercialandina.dto.ApiDtos.*;
import pe.edu.upsjb.comercialandina.exception.ConflictoException;
import pe.edu.upsjb.comercialandina.service.OperacionService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegracionTest {
  @Autowired MockMvc mvc;
  @Autowired ObjectMapper mapper;
  @Autowired JdbcTemplate jdbc;
  @Autowired OperacionService operaciones;
  long proveedor, cliente;
  final String fecha = "2026-11-28";

  @BeforeEach
  void preparar() throws Exception {
    // No surrounding test transaction: every HTTP request really commits or rolls back.
    for (String table :
        List.of(
            "movimiento_kardex",
            "detalle_venta",
            "detalle_compra",
            "venta",
            "compra",
            "inventario",
            "producto",
            "cliente",
            "proveedor")) jdbc.update("delete from " + table);
    proveedor =
        postJson(
                "/api/proveedores",
                "{\"documento\":\"20123456789\",\"nombre\":\"Proveedor Andino\"}",
                201)
            .get("id")
            .asLong();
    cliente =
        postJson("/api/clientes", "{\"documento\":\"12345678\",\"nombre\":\"Cliente Lima\"}", 201)
            .get("id")
            .asLong();
  }

  JsonNode parse(String json) throws Exception {
    return mapper.reader().with(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS).readTree(json);
  }

  JsonNode postJson(String url, String json, int statusCode) throws Exception {
    var result =
        mvc.perform(post(url).contentType("application/json").content(json))
            .andExpect(status().is(statusCode));
    if (statusCode == 201) result.andExpect(header().exists("Location"));
    return parse(result.andReturn().getResponse().getContentAsString());
  }

  JsonNode getJson(String url) throws Exception {
    return parse(
        mvc.perform(get(url))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString());
  }

  long producto(String codigo) throws Exception {
    return postJson(
            "/api/productos",
            "{\"codigo\":\""
                + codigo
                + "\",\"descripcion\":\"Arroz\",\"unidadMedida\":\"UND\",\"precioVenta\":20.00}",
            201)
        .get("id")
        .asLong();
  }

  String detalle(long id, String cantidad, String campo, String precio) {
    return "{\"productoId\":"
        + id
        + ",\"cantidad\":"
        + cantidad
        + ",\""
        + campo
        + "\":"
        + precio
        + "}";
  }

  String compraBody(String... detalles) {
    return "{\"fecha\":\""
        + fecha
        + "\",\"proveedorId\":"
        + proveedor
        + ",\"detalles\":["
        + String.join(",", detalles)
        + "]}";
  }

  String ventaBody(String... detalles) {
    return "{\"fecha\":\""
        + fecha
        + "\",\"clienteId\":"
        + cliente
        + ",\"detalles\":["
        + String.join(",", detalles)
        + "]}";
  }

  JsonNode comprar(long id, String cantidad, String costo) throws Exception {
    return postJson("/api/compras", compraBody(detalle(id, cantidad, "costoUnitario", costo)), 201);
  }

  JsonNode vender(long id, String cantidad, String precio) throws Exception {
    return postJson("/api/ventas", ventaBody(detalle(id, cantidad, "precioVenta", precio)), 201);
  }

  void decimal(JsonNode node, String campo, String esperado) {
    assertThat(node.get(campo).decimalValue()).as(campo).isEqualByComparingTo(esperado);
  }

  long count(String tabla) {
    return jdbc.queryForObject("select count(*) from " + tabla, Long.class);
  }

  @Test
  void ejercicioIntegrador_A_F() throws Exception {
    // A: catalogs and initial inventory.
    long p = producto("P-001");
    assertThat(getJson("/api/productos/" + p).get("codigo").asText()).isEqualTo("P-001");
    assertThat(getJson("/api/proveedores/" + proveedor).get("nombre").asText())
        .isEqualTo("Proveedor Andino");
    assertThat(getJson("/api/clientes/" + cliente).get("nombre").asText())
        .isEqualTo("Cliente Lima");
    decimal(getJson("/api/inventario/" + p), "stock", "0");
    assertThat(getJson("/api/kardex/" + p)).isEmpty();
    // B: first two entries.
    JsonNode c1 = comprar(p, "100", "10.00");
    comprar(p, "50", "14.00");
    decimal(getJson("/api/inventario/" + p), "costoPromedio", "11.333333333333");
    // C: commercial price is independent of valuation cost.
    JsonNode v1 = vender(p, "80", "20.00");
    decimal(v1, "total", "1600.00");
    decimal(v1.get("detalles").get(0), "costoUnitarioSalida", "11.333333333333");
    decimal(v1.get("detalles").get(0), "valorSalida", "906.666666666640");
    // D: complete chronological historical ledger.
    comprar(p, "30", "15.00");
    vender(p, "40", "25.00");
    JsonNode k = getJson("/api/kardex/" + p);
    assertThat(k.size()).isEqualTo(5);
    String[] stock = {"100", "150", "70", "100", "60"};
    String[] promedio = {
      "10", "11.333333333333", "11.333333333333", "12.433333333334", "12.433333333334"
    };
    String[] saldo = {"1000", "1700", "793.333333333360", "1243.333333333360", "746.000000000000"};
    String[] importe = {"1000", "700", "906.666666666640", "450", "497.333333333360"};
    long anterior = 0;
    for (int i = 0; i < 5; i++) {
      JsonNode m = k.get(i);
      decimal(m, "stockPosterior", stock[i]);
      decimal(m, "costoPromedioPosterior", promedio[i]);
      decimal(m, "valorSaldo", saldo[i]);
      boolean entrada = i == 0 || i == 1 || i == 3;
      assertThat(m.get("tipo").asText()).isEqualTo(entrada ? "ENTRADA" : "SALIDA");
      decimal(m, entrada ? "valorEntrada" : "valorSalida", importe[i]);
      assertThat(m.get("id").asLong()).isGreaterThan(anterior);
      anterior = m.get("id").asLong();
      assertThat(m.get("documentoOrigen").asText()).startsWith(entrada ? "COMPRA-" : "VENTA-");
    }
    // E: insufficient stock causes no partial writes.
    JsonNode antes = getJson("/api/inventario/" + p);
    postJson("/api/ventas", ventaBody(detalle(p, "61", "precioVenta", "20")), 409);
    assertThat(getJson("/api/inventario/" + p)).isEqualTo(antes);
    assertThat(getJson("/api/kardex/" + p)).isEqualTo(k);
    assertThat(count("venta")).isEqualTo(2);
    // F: current inventory exactly matches last historical balance.
    JsonNode inv = getJson("/api/inventario/" + p);
    decimal(inv, "stock", "60");
    decimal(inv, "valorTotal", "746");
    decimal(inv, "valorTotalMonetario", "746.00");
    assertThat(inv.get("valorTotal")).isEqualTo(k.get(4).get("valorSaldo"));
    assertThat(inv.get("costoPromedio")).isEqualTo(k.get(4).get("costoPromedioPosterior"));
    assertThat(getJson("/api/compras/" + c1.get("id").asLong()).get("detalles").size())
        .isEqualTo(1);
    assertThat(getJson("/api/ventas/" + v1.get("id").asLong()).get("detalles").size()).isEqualTo(1);
    for (String path :
        List.of("productos", "clientes", "proveedores", "compras", "ventas", "inventario"))
      assertThat(getJson("/api/" + path).size()).isGreaterThan(0);
  }

  @Test
  void ventaMultiproductoInsuficienteEsAtomica() throws Exception {
    long p1 = producto("P1"), p2 = producto("P2");
    comprar(p1, "10", "5");
    comprar(p2, "2", "8");
    JsonNode antes = getJson("/api/inventario");
    postJson(
        "/api/ventas",
        ventaBody(detalle(p1, "5", "precioVenta", "10"), detalle(p2, "3", "precioVenta", "15")),
        409);
    assertThat(getJson("/api/inventario")).isEqualTo(antes);
    assertThat(count("venta")).isZero();
    assertThat(count("detalle_venta")).isZero();
    assertThat(count("movimiento_kardex")).isEqualTo(2);
  }

  @Test
  void compraConProductoInexistenteEsAtomica() throws Exception {
    long p = producto("P1");
    postJson(
        "/api/compras",
        compraBody(
            detalle(p, "5", "costoUnitario", "10"), detalle(999999, "3", "costoUnitario", "15")),
        404);
    decimal(getJson("/api/inventario/" + p), "stock", "0");
    assertThat(count("compra")).isZero();
    assertThat(count("detalle_compra")).isZero();
    assertThat(count("movimiento_kardex")).isZero();
  }

  @Test
  void falloRealPersistiendoSegundoMovimientoRevierteCompraCompleta() throws Exception {
    long p1 = producto("P1"), p2 = producto("P2");
    // A real database constraint forces the second INSERT to fail, after the first was flushed.
    jdbc.execute(
        "alter table movimiento_kardex add constraint fallo_prueba check (producto_id <> "
            + p2
            + ")");
    try {
      postJson(
          "/api/compras",
          compraBody(
              detalle(p1, "5", "costoUnitario", "10"), detalle(p2, "3", "costoUnitario", "15")),
          409);
      assertThat(count("compra")).isZero();
      assertThat(count("detalle_compra")).isZero();
      assertThat(count("movimiento_kardex")).isZero();
      decimal(getJson("/api/inventario/" + p1), "stock", "0");
      decimal(getJson("/api/inventario/" + p2), "valorTotal", "0");
    } finally {
      jdbc.execute("alter table movimiento_kardex drop constraint fallo_prueba");
    }
  }

  @Test
  void falloRealPersistiendoSegundoMovimientoRevierteVentaCompleta() throws Exception {
    long p1 = producto("P1"), p2 = producto("P2");
    comprar(p1, "10", "5");
    comprar(p2, "10", "8");
    JsonNode antes = getJson("/api/inventario");
    jdbc.execute(
        "alter table movimiento_kardex add constraint fallo_prueba check (tipo <> 'SALIDA' or"
            + " producto_id <> "
            + p2
            + ")");
    try {
      postJson(
          "/api/ventas",
          ventaBody(detalle(p1, "5", "precioVenta", "10"), detalle(p2, "3", "precioVenta", "15")),
          409);
      assertThat(getJson("/api/inventario")).isEqualTo(antes);
      assertThat(count("venta")).isZero();
      assertThat(count("detalle_venta")).isZero();
      assertThat(count("movimiento_kardex")).isEqualTo(2);
    } finally {
      jdbc.execute("alter table movimiento_kardex drop constraint fallo_prueba");
    }
  }

  @Test
  void repetidosValidanCantidadAgregadaYConservanDetalles() throws Exception {
    long p = producto("P");
    postJson(
        "/api/compras",
        compraBody(detalle(p, "6", "costoUnitario", "10"), detalle(p, "4", "costoUnitario", "15")),
        201);
    decimal(getJson("/api/inventario/" + p), "costoPromedio", "12");
    postJson(
        "/api/ventas",
        ventaBody(detalle(p, "6", "precioVenta", "20"), detalle(p, "5", "precioVenta", "25")),
        409);
    assertThat(count("venta")).isZero();
    JsonNode v =
        postJson(
            "/api/ventas",
            ventaBody(detalle(p, "6", "precioVenta", "20"), detalle(p, "4", "precioVenta", "25")),
            201);
    assertThat(v.get("detalles").size()).isEqualTo(2);
    decimal(v, "total", "220");
    JsonNode inv = getJson("/api/inventario/" + p);
    decimal(inv, "stock", "0");
    decimal(inv, "valorTotal", "0");
    decimal(inv, "costoPromedio", "0");
  }

  @Test
  void agotamientoAbsorbeResiduoYReingresoIniciaNuevoPromedio() throws Exception {
    long p = producto("P");
    comprar(p, "100", "10");
    comprar(p, "50", "14");
    vender(p, "80", "20");
    vender(p, "70", "20");
    JsonNode k = getJson("/api/kardex/" + p);
    decimal(k.get(3), "ajusteRedondeo", "0.000000000050");
    decimal(k.get(3), "valorSaldo", "0");
    comprar(p, "2", "7");
    decimal(getJson("/api/inventario/" + p), "costoPromedio", "7");
  }

  @Test
  void cantidadesInvalidasDetallesNulosYPrecisionRechazados() throws Exception {
    long p = producto("P");
    for (String cantidad : List.of("0", "-1", "0.0000001", "1000000000000")) {
      postJson("/api/compras", compraBody(detalle(p, cantidad, "costoUnitario", "10")), 400);
      postJson("/api/ventas", ventaBody(detalle(p, cantidad, "precioVenta", "20")), 400);
    }
    postJson("/api/compras", compraBody(), 400);
    postJson("/api/ventas", ventaBody("null"), 400);
    postJson("/api/compras", compraBody(detalle(p, "1", "costoUnitario", "-1")), 400);
    postJson("/api/ventas", ventaBody(detalle(p, "1", "precioVenta", "2.001")), 400);
    postJson("/api/ventas", "{", 400);
    postJson(
        "/api/productos",
        mapper.writeValueAsString(
            Map.of("codigo", " ", "descripcion", "x", "unidadMedida", "u", "precioVenta", 2)),
        400);
    assertThat(count("movimiento_kardex")).isZero();
  }

  @Test
  void inexistentesDuplicadosYFechasRetroactivas() throws Exception {
    long p = producto("P");
    postJson(
        "/api/productos",
        "{\"codigo\":\"p\",\"descripcion\":\"x\",\"unidadMedida\":\"u\",\"precioVenta\":2}",
        409);
    for (String path :
        List.of(
            "productos", "proveedores", "clientes", "compras", "ventas", "inventario", "kardex"))
      mvc.perform(get("/api/" + path + "/999999")).andExpect(status().isNotFound());
    postJson(
        "/api/compras",
        compraBody(detalle(p, "1", "costoUnitario", "10"))
            .replace("\"proveedorId\":" + proveedor, "\"proveedorId\":999999"),
        404);
    postJson(
        "/api/ventas",
        ventaBody(detalle(p, "1", "precioVenta", "10"))
            .replace("\"clienteId\":" + cliente, "\"clienteId\":999999"),
        404);
    postJson("/api/ventas", ventaBody(detalle(999999, "1", "precioVenta", "10")), 404);
    comprar(p, "1", "10");
    postJson(
        "/api/compras",
        compraBody(detalle(p, "1", "costoUnitario", "10")).replace(fecha, "2026-11-27"),
        409);
    postJson(
        "/api/ventas",
        ventaBody(detalle(p, "1", "precioVenta", "10")).replace(fecha, "2026-11-27"),
        409);
    assertThat(count("movimiento_kardex")).isEqualTo(1);
  }

  @Test
  void cantidadesFraccionariasYRedondeoMonetario() throws Exception {
    long p = producto("P");
    JsonNode c = comprar(p, "0.5", "2.01");
    decimal(c, "totalInterno", "1.005");
    decimal(c, "total", "1.01");
    vender(p, "0.25", "3");
    decimal(getJson("/api/inventario/" + p), "stock", "0.25");
    decimal(getJson("/api/inventario/" + p), "valorTotal", "0.5025");
  }

  @Test
  void ventasConcurrentesNoSobrevenden() throws Exception {
    long p = producto("P");
    comprar(p, "100", "10");
    ExecutorService pool = Executors.newFixedThreadPool(2);
    CountDownLatch start = new CountDownLatch(1);
    Callable<Boolean> venta =
        () -> {
          start.await();
          try {
            operaciones.vender(
                new VentaRequest(
                    LocalDate.parse(fecha),
                    cliente,
                    List.of(
                        new VentaDetalleRequest(p, new BigDecimal("80"), new BigDecimal("20")))));
            return true;
          } catch (ConflictoException e) {
            return false;
          }
        };
    try {
      Future<Boolean> a = pool.submit(venta), b = pool.submit(venta);
      start.countDown();
      assertThat(List.of(a.get(20, TimeUnit.SECONDS), b.get(20, TimeUnit.SECONDS)))
          .containsExactlyInAnyOrder(true, false);
      decimal(getJson("/api/inventario/" + p), "stock", "20");
      assertThat(count("venta")).isEqualTo(1);
      assertThat(count("movimiento_kardex")).isEqualTo(2);
    } finally {
      pool.shutdownNow();
    }
  }

  @Test
  void bloqueosMultiproductoTienenOrdenDeterminista() throws Exception {
    long p1 = producto("P1"), p2 = producto("P2");
    var d1 = new CompraDetalleRequest(p1, BigDecimal.ONE, BigDecimal.TEN);
    var d2 = new CompraDetalleRequest(p2, BigDecimal.ONE, BigDecimal.TEN);
    ExecutorService pool = Executors.newFixedThreadPool(2);
    CountDownLatch start = new CountDownLatch(1);
    try {
      Future<?> a =
          pool.submit(
              () -> {
                start.await();
                return operaciones.comprar(
                    new CompraRequest(LocalDate.parse(fecha), proveedor, List.of(d1, d2)));
              });
      Future<?> b =
          pool.submit(
              () -> {
                start.await();
                return operaciones.comprar(
                    new CompraRequest(LocalDate.parse(fecha), proveedor, List.of(d2, d1)));
              });
      start.countDown();
      a.get(20, TimeUnit.SECONDS);
      b.get(20, TimeUnit.SECONDS);
      decimal(getJson("/api/inventario/" + p1), "stock", "2");
      decimal(getJson("/api/inventario/" + p2), "stock", "2");
      assertThat(count("movimiento_kardex")).isEqualTo(4);
    } finally {
      pool.shutdownNow();
    }
  }
}
