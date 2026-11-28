# Resultados reales en produccion

Verificado UTC: 2026-11-28T22:32:53.370288+00:00

Origen: https://pd04-comercial-andina.onrender.com. PostgreSQL/Neon es la base declarada del despliegue; se verifico su comportamiento mediante REST, sin acceso SQL.
Esta evidencia es independiente de las pruebas anteriores en H2.

12 productos, 5 proveedores, 8 clientes, 15 compras y 10 ventas.
Producto evaluado: ID 1, DEMO-PPM-001. Exclusivamente cinco movimientos.

| Documento | Stock | Promedio | Importe valorizado | Saldo PEN |
|---|---:|---:|---:|---:|
| COMPRA-1 | 100.000000 | 10.000000000000 | 1000.00 | 1000.00 |
| COMPRA-2 | 150.000000 | 11.333333333333 | 700.00 | 1700.00 |
| VENTA-1 | 70.000000 | 11.333333333333 | 906.67 | 793.33 |
| COMPRA-3 | 100.000000 | 12.433333333334 | 450.00 | 1243.33 |
| VENTA-2 | 60.000000 | 12.433333333334 | 497.33 | 746.00 |

Venta de 61 unidades: HTTP 409. El proceso comparo inventario, Kardex y lista de ventas antes y despues; no hubo cambios. Consulta independiente final: stock 60, valor PEN 746.00, cinco movimientos.

Salud UP. La raiz respondio 200 y contiene la interfaz empresarial. Sin capturas simuladas. No se registraron datos en esta verificacion.
