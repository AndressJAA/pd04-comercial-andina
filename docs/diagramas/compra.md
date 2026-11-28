# Registro de compra
```mermaid
sequenceDiagram
 participant C as CompraController
 participant S as OperacionService
 participant I as InventarioRepository
 participant R as CompraRepository
 participant K as MovimientoKardexRepository
 C->>S: comprar(DTO validado)
 Note over S,K: Una transacci?n
 S->>I: bloquearPorProducto (ids ordenados)
 I-->>S: inventarios bloqueados
 Note over S: Validar referencias y fechas
 S->>R: saveAndFlush(documento)
 loop Por detalle
 S->>S: Sumar entrada y recalcular promedio
 S->>K: saveAndFlush(movimiento hist?rico)
 end
 Note over S,K: Commit conjunto; ante error rollback completo
 S-->>C: DTO de respuesta
```
