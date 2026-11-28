# Demostracion visual reproducible

Abrir / en local o https://pd04-comercial-andina.onrender.com.
En produccion usar Acceso administrativo con las variables APP_ADMIN_USER
y APP_ADMIN_PASSWORD configuradas en Render. No compartir credenciales
en capturas o documentos. Local permite registros sin autenticacion.

1. Crear un producto con codigo unico, unidad UND y precio comercial 20.
2. Registrar proveedor y cliente ficticios con documentos unicos.
3. En Compras, crear 100 unidades a 10 y despues 50 unidades a 14.
4. En Ventas, registrar 80 unidades con precio comercial 20.
5. Registrar compra de 30 a 15 y venta de 40 con precio comercial 25.
6. En Inventario y Kardex seleccionar ese producto. Comprobar stock 60,
   promedio 12.433333333334 y saldo PEN 746.00.
7. Intentar una venta de 61: conservar el formulario, observar el conflicto,
   consultar el historial y verificar que siguen existiendo solo dos ventas.
8. Exportar el Kardex CSV o imprimir su vista limpia.
9. Cerrar acceso: la autorizacion del frontend se elimina de memoria.

No repetir operaciones ya confirmadas. Ante error de conexion o espera,
consultar el historial antes de reenviar. No hay reintentos automaticos.
Recargar la pagina no crea datos ni conserva credenciales.

Alternativa automatizada (PowerShell, solicita credenciales en un dialogo):
powershell -NoProfile -ExecutionPolicy Bypass -File scripts/demo.ps1 -BaseUrl https://pd04-comercial-andina.onrender.com -Autenticar

Cada ejecucion crea un nuevo conjunto ficticio, nunca borra datos.
Ejecutar una sola vez por demostracion; conservar el productoId resultante.
El script no almacena ni imprime credenciales, solo respuestas comerciales.
