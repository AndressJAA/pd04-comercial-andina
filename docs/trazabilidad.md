# Trazabilidad

RN-01 a RN-10: primeras diez reglas originales. Los m?todos de prueba pertenecen a ApiIntegracionTest.

| Requisito | Clase y responsabilidad | Prueba |
|---|---|---|
| RF-01 | CatalogoService.crearProducto/productos/producto | ejercicioIntegrador_A_F |
| RF-02 | CatalogoService.crearProveedor/crearCliente | ejercicioIntegrador_A_F |
| RF-03 | OperacionService.comprar, Compra, DetalleCompra | compraConProductoInexistenteEsAtomica |
| RF-04 | OperacionService.comprar, Inventario.actualizar | ejercicioIntegrador_A_F |
| RF-05 | OperacionService.vender, Venta, DetalleVenta | ejercicioIntegrador_A_F |
| RF-06 | ApiDtos, OperacionService.vender | cantidadesInvalidasDetallesNulosYPrecisionRechazados; ventaMultiproductoInsuficienteEsAtomica |
| RF-07 | OperacionService.vender, MovimientoKardex | ejercicioIntegrador_A_F |
| RF-08 | InventarioService.obtener/listar | ejercicioIntegrador_A_F |
| RF-09 | DetalleVenta.precioVenta/costoUnitarioSalida | ejercicioIntegrador_A_F |
| RF-10 | MovimientoKardex, InventarioService.kardex | inexistentesDuplicadosYFechasRetroactivas |
| RF-11 | Mapeador.kardex, ApiDtos.KardexResponse | ejercicioIntegrador_A_F |
| RF-12 | Decimales.promedio, OperacionService | agotamientoAbsorbeResiduoYReingresoIniciaNuevoPromedio |
| RF-13 | OperacionService, InventarioService | ejercicioIntegrador_A_F |
| RF-14 | OperacionService @Transactional | falloRealPersistiendoSegundoMovimientoRevierteCompraCompleta; falloRealPersistiendoSegundoMovimientoRevierteVentaCompleta |
| RN-01 | CatalogoService.crearProducto, Inventario constructor | ejercicioIntegrador_A_F |
| RN-02 | OperacionService.comprar; no endpoint de ajuste | ejercicioIntegrador_A_F |
| RN-03 | ApiDtos @DecimalMin, CHECK entidades | cantidadesInvalidasDetallesNulosYPrecisionRechazados |
| RN-04 | OperacionService.vender, CHECK Inventario | ventasConcurrentesNoSobrevenden |
| RN-05 | OperacionService.comprar; promedio conservado en vender | ejercicioIntegrador_A_F |
| RN-06 | OperacionService.vender | ejercicioIntegrador_A_F |
| RN-07 | DetalleVenta, Mapeador.venta | ejercicioIntegrador_A_F |
| RN-08 | MovimientoKardex.id/fecha, repository orden fecha/id | inexistentesDuplicadosYFechasRetroactivas; ejercicioIntegrador_A_F |
| RN-09 | OperacionService @Transactional | falloRealPersistiendoSegundoMovimientoRevierteCompraCompleta; falloRealPersistiendoSegundoMovimientoRevierteVentaCompleta |
| RN-10 | Mapeador moneda PEN, sin tributos | ejercicioIntegrador_A_F |
| R?brica: compilable | pom.xml, Maven Wrapper | clean verify |
| R?brica: capas y modelo relacional | controller/service/repository/entity/dto/exception/config | diagramas y pruebas H2 |
| R?brica: cat?logos y API | Controllers, CatalogoService | ejercicioIntegrador_A_F |
| R?brica: transacciones, stock y Kardex | OperacionService, InventarioService | atomicidad, concurrencia, A?F |
| R?brica: promedio correcto | Decimales, OperacionService | ejercicioIntegrador_A_F, agotamiento |
| R?brica: sustentaci?n | README, c?digo Java expl?cito sin Lombok | revisi?n del c?digo; no evaluaci?n docente simulada |
