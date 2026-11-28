# Modelo relacional real
```mermaid
erDiagram
 Producto ||--|| Inventario : mantiene
 Producto ||--o{ DetalleCompra : comprado
 Producto ||--o{ DetalleVenta : vendido
 Producto ||--o{ MovimientoKardex : registra
 Proveedor ||--o{ Compra : suministra
 Cliente ||--o{ Venta : adquiere
 Compra ||--|{ DetalleCompra : contiene
 Venta ||--|{ DetalleVenta : contiene
 Compra |o--o{ MovimientoKardex : origina_entrada
 Venta |o--o{ MovimientoKardex : origina_salida
 Cliente {
  Long id PK
  String documento
  String nombre
 }
 Compra {
  Long id PK
  LocalDate fecha
  Proveedor proveedor
  BigDecimal total
 }
 DetalleCompra {
  Long id PK
  Compra compra
  Producto producto
  BigDecimal cantidad
  BigDecimal costoUnitario
  BigDecimal importe
 }
 DetalleVenta {
  Long id PK
  Venta venta
  Producto producto
  BigDecimal cantidad
  BigDecimal precioVenta
  BigDecimal importe
  BigDecimal costoUnitarioSalida
  BigDecimal valorSalida
 }
 Inventario {
  Long id PK
  Producto producto
  BigDecimal stock
  BigDecimal costoPromedio
  BigDecimal valorTotal
  LocalDate ultimaFecha
  long version
 }
 MovimientoKardex {
  Long id PK
  Producto producto
  LocalDate fecha
  Instant registradoEn
  TipoMovimiento tipo
  Compra compra
  Venta venta
  BigDecimal cantidad
  BigDecimal costoUnitario
  BigDecimal importe
  BigDecimal ajusteRedondeo
  BigDecimal stockPosterior
  BigDecimal costoPromedioPosterior
  BigDecimal valorSaldo
 }
 Producto {
  Long id PK
  String codigo
  String descripcion
  String unidadMedida
  BigDecimal precioVenta
 }
 Proveedor {
  Long id PK
  String documento
  String nombre
 }
 Venta {
  Long id PK
  LocalDate fecha
  Cliente cliente
  BigDecimal total
 }
```
Cada entidad tiene PK id. Inventario.producto_id es ?nico. MovimientoKardex exige exactamente una FK de origen (compra o venta). Consultar entity/ para tipos y restricciones.
