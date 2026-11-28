# Registro de venta
```mermaid
sequenceDiagram
 participant C as VentaController
 participant S as OperacionService
 participant I as InventarioRepository
 participant R as VentaRepository
 participant K as MovimientoKardexRepository
 C->>S: vender(DTO validado)
 Note over S,K: Una transacci?n
 S->>I: bloquearPorProducto (ids ordenados)
 I-->>S: inventarios bloqueados
 Note over S: Validar referencias y fechas y stock agregado
 S->>R: saveAndFlush(documento)
 loop Por detalle
 S->>S: Restar stock y valorizar al promedio vigente
 S->>K: saveAndFlush(movimiento hist?rico)
 end
 Note over S,K: Commit conjunto; ante error rollback completo
 S-->>C: DTO de respuesta
```
