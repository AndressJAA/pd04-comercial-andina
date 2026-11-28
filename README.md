# Comercial Andina S.A.C. ? PD04

Backend REST de compras, ventas, inventario y Kardex valorizado en PEN.

Universidad Privada San Juan Bautista (UPSJB), Facultad de Ingenier?as. Curso Arquitectura de Software, VIII ciclo. Pr?ctica Dirigida N.? 04. Estudiante: Jacobo Almeyda Andr?s Alberto. Periodo: 2026-II.

## Requisitos y ejecuci?n

- JDK 17. Versi?n usada en la verificaci?n: Temurin 17.0.21.
- Spring Boot 3.5.16, Maven 3.9.11 y Maven Wrapper 3.3.4 incluidos/configurados. [Compatibilidad oficial de Spring Boot 3.5 con Java 17](https://docs.spring.io/spring-boot/3.5/system-requirements.html).
- Internet para la primera descarga de Maven y dependencias. No requiere Maven global.
- Ejecutar desde la ra?z del proyecto: las rutas de H2 y del repositorio Maven son relativas.

PowerShell (Windows):

```powershell
Set-Location 'C:\Users\ASUS\Desktop\PD04-Comercial-Andina'
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\maven.ps1 clean verify
java -jar .\target\comercial-andina-1.0.0.jar
```

Aplicaci?n: `http://localhost:8080`. Detener con `Ctrl+C`. La ra?z muestra la interfaz empresarial.

Alternativa de desarrollo:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\maven.ps1 spring-boot:run
```

El script `scripts/maven.ps1` ejecuta el Maven Wrapper oficial y configura cach? y temporales dentro del proyecto. Equivalente directo:

```powershell
New-Item -ItemType Directory -Force .\.tools\tmp | Out-Null
$env:MAVEN_USER_HOME = "$PWD\.m2"
$env:TEMP = "$PWD\.tools\tmp"
$env:TMP = $env:TEMP
.\mvnw.cmd clean verify
```

Linux/macOS, con Java 17:

```sh
chmod +x mvnw
export MAVEN_USER_HOME="$PWD/.m2"
./mvnw clean verify
java -jar target/comercial-andina-1.0.0.jar
```

## Arquitectura y archivos

Paquete base: `pe.edu.upsjb.comercialandina`. Inyecci?n por constructor, sin Lombok.

| Capa / archivo | Responsabilidad |
| --- | --- |
| `controller/*Controller.java` | Rutas HTTP, validaci?n de solicitudes y respuestas 201 con Location |
| `dto/ApiDtos.java` | Records de entrada y salida; la API no expone entidades JPA |
| `service/CatalogoService.java` | Cat?logos e inventario inicial en cero |
| `service/OperacionService.java` | Confirmaci?n transaccional de compras y ventas; bloqueos; validaci?n agregada |
| `service/InventarioService.java` | Consulta de inventario y Kardex |
| `service/Decimales.java`, `Mapeador.java` | Aritm?tica decimal y conversi?n a DTO |
| `repository/*Repository.java` | Persistencia Spring Data JPA y consulta con bloqueo pesimista |
| `entity/*.java` | Modelo relacional, relaciones, precisi?n y restricciones |
| `exception/GlobalExceptionHandler.java` | Errores JSON y c?digos HTTP |
| `config/WebConfig.java` | Impide truncar identificadores decimales a enteros |
| `src/main/resources/application.properties` | H2 persistente y configuraci?n normal |
| `src/test/resources/application-test.properties` | H2 en memoria con nombre aleatorio |
| `src/test/java/.../ApiIntegracionTest.java` | Pruebas de API, integridad y concurrencia |
| `scripts/demo.ps1` | Ejercicio integrador reproducible por HTTP |
| `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/` | Compilaci?n reproducible con Java 17 |

No incluye frontend independiente, impuestos, eliminaci?n de operaciones ni borradores. El segundo bloque a?ade autenticaci?n de escritura en producci?n y preparaci?n de despliegue.

## Modelo relacional y persistencia

Nueve entidades: `Producto`, `Proveedor`, `Cliente`, `Compra`, `DetalleCompra`, `Venta`, `DetalleVenta`, `Inventario`, `MovimientoKardex`.

- Claves primarias `Long` autogeneradas. C?digo de producto y documento de cada cat?logo de terceros ?nicos. Los c?digos de producto se guardan en may?sculas y sin espacios exteriores.
- Producto 1:1 Inventario mediante FK ?nica; se crean ambos en una transacci?n.
- Proveedor 1:N Compra; Cliente 1:N Venta.
- Compra 1:N DetalleCompra y Venta 1:N DetalleVenta mediante cascada de persistencia.
- Cada detalle referencia un producto. Cada movimiento referencia producto y exactamente una compra o venta, seg?n su tipo, mediante FK y restricci?n CHECK.
- Restricciones CHECK para cantidades positivas, valores y stock no negativos y valor cero cuando el stock es cero.
- Cantidades: hasta 6 decimales; entradas de cantidad hasta 12 d?gitos enteros. Costos de compra: hasta 6 decimales y 12 d?gitos enteros. Precios comerciales: 2 decimales. Valores internos: `NUMERIC(38,12)`. El desborde de l?mites persistibles revierte la transacci?n y produce 409.
- ?ndice de Kardex por producto, fecha e id. Inventario incluye versi?n y se bloquea para cada operaci?n.

Ejecuci?n normal: `jdbc:h2:file:./data/comercial-andina;DB_CLOSE_ON_EXIT=FALSE;LOCK_TIMEOUT=10000`, usuario `sa`, contrase?a vac?a. Archivo: `data/comercial-andina.mv.db`. Hibernate `ddl-auto=update` crea y conserva el esquema en esta pr?ctica. Consola H2 deshabilitada. No ejecutar dos instancias contra el mismo archivo.

Pruebas: perfil `test`, `jdbc:h2:mem:andina-${random.uuid}`, `create-drop`. Cada contexto obtiene una base aislada; antes de cada prueba se limpian ?nicamente esas tablas en memoria. Las pruebas no tienen una transacci?n envolvente que oculte errores de commit o rollback. No alteran `data/`.

## API REST

`Content-Type: application/json`. Fechas ISO `yyyy-MM-dd`.

| M?todo | Ruta | Operaci?n |
| --- | --- | --- |
| POST | `/api/productos` | Registrar producto y stock cero |
| GET | `/api/productos` | Listar productos |
| GET | `/api/productos/{id}` | Consultar producto |
| POST | `/api/proveedores` | Registrar proveedor |
| GET | `/api/proveedores` | Listar proveedores |
| GET | `/api/proveedores/{id}` | Consultar proveedor |
| POST | `/api/clientes` | Registrar cliente |
| GET | `/api/clientes` | Listar clientes |
| GET | `/api/clientes/{id}` | Consultar cliente |
| POST | `/api/compras` | Confirmar compra de uno o m?s detalles |
| GET | `/api/compras` | Listar compras con detalles |
| GET | `/api/compras/{id}` | Consultar compra |
| POST | `/api/ventas` | Confirmar venta de uno o m?s detalles |
| GET | `/api/ventas` | Listar ventas con detalles |
| GET | `/api/ventas/{id}` | Consultar venta |
| GET | `/api/inventario` | Listar existencias y valorizaci?n |
| GET | `/api/inventario/{productoId}` | Consultar stock, promedio y valor |
| GET | `/api/kardex/{productoId}` | Consultar historial ordenado por fecha e id |

Producto:

```json
{"codigo":"P-001","descripcion":"Arroz","unidadMedida":"UND","precioVenta":20.00}
```

Proveedor o cliente (documento identificador; no se calcula d?gito verificador):

```json
{"documento":"20123456789","nombre":"Proveedor Andino"}
```

Compra (sustituir identificadores por los devueltos al crear cat?logos):

```json
{"fecha":"2026-11-28","proveedorId":1,"detalles":[{"productoId":1,"cantidad":100,"costoUnitario":10.00}]}
```

Venta (precio comercial expl?cito e independiente del costo):

```json
{"fecha":"2026-11-28","clienteId":1,"detalles":[{"productoId":1,"cantidad":80,"precioVenta":20.00}]}
```

Las listas admiten de 1 a 100 detalles; todos se validan, incluidos nulos y productos repetidos. Se conserva cada detalle y se genera un movimiento por detalle. Para vender se suma primero toda la cantidad solicitada por producto, evitando que los repetidos evadan el control de stock. El precio del cat?logo es referencial: la venta guarda su propio precio hist?rico.

C?digos: 200 consulta; 201 registro; 400 solicitud inv?lida; 404 referencia inexistente; 409 stock insuficiente, duplicado, fecha retroactiva, conflicto concurrente o restricci?n de persistencia. Un fallo inesperado produce 500 sin exponer informaci?n interna. Estructura de error: `timestamp`, `status`, `error`, `mensaje`, `ruta`, `detalles`.

## Transacciones, concurrencia y cronolog?a

Cada POST de operaci?n ejecuta documento, detalles, inventario y Kardex en una ?nica transacci?n `@Transactional`. `saveAndFlush` env?a cambios a H2 pero **no confirma** la transacci?n; un fallo posterior revierte incluso esos INSERT anteriores.

Antes de modificar, se adquiere `PESSIMISTIC_WRITE` sobre cada fila de inventario, de una en una, por identificador de producto ascendente y sin duplicados. Todos los flujos siguen ese orden. Los bloqueos permanecen hasta terminar la transacci?n. No se utiliza `synchronized` como sustituto de los bloqueos de base de datos.

Se rechazan fechas anteriores a la ?ltima fecha registrada para cada producto afectado: no se recalculan documentos hist?ricos. Para una misma fecha el id creciente del movimiento define el orden inequ?voco; tambi?n se conserva `registradoEn` en UTC. Los ids pueden tener saltos despu?s de una reversi?n; nunca se interpretan como contadores contiguos.

## Promedio y pol?tica decimal

Se usa exclusivamente `BigDecimal` en c?lculos monetarios. Escala interna de 12 decimales, redondeo `HALF_UP`.

```text
Entrada = cantidad * costoUnitario
Nuevo valor = valor anterior + entrada
Nuevo promedio = nuevo valor / nuevo stock, redondeado a 12 decimales
Salida te?rica = cantidad * promedio vigente, redondeada a 12 decimales
Nuevo valor = valor anterior - salida registrada
```

Las ventas no cambian el promedio si queda stock. El valor contable del inventario es el saldo de entradas menos salidas; **no se reconstruye multiplicando el stock por un promedio ya redondeado**. Cada movimiento copia exactamente ese valor posterior, evitando diferencias entre inventario y Kardex.

Al agotar existencias, la ?ltima salida consume exactamente el valor restante, el stock y el valor quedan en cero y el promedio se reinicia a cero. La diferencia entre salida registrada y te?rica se conserva en `ajusteRedondeo`, sin ocultarla. Como protecci?n ante residuos de precisi?n, una salida nunca consume m?s que el valor contable restante; cualquier diferencia tambi?n se registra en ese ajuste. Una nueva compra con stock cero comienza un nuevo promedio.

Los campos `total`, `importe`, `precioVenta`, `importeMonetario`, `valorTotalMonetario` y `valorSaldoMonetario` son presentaciones a 2 decimales. `totalInterno`, `importeInterno`, costos de valorizaci?n, `valorEntrada`, `valorSalida`, `valorTotal` y `valorSaldo` conservan 12. Los importes de presentaci?n nunca se reutilizan en c?lculos. El total presentado se redondea despu?s de sumar los importes internos, por lo que sumar detalles ya redondeados podr?a diferir en un c?ntimo.

## Ejercicio integrador y pruebas

Con la aplicaci?n iniciada, en otra terminal:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\demo.ps1
```

El script crea cat?logos con identificadores ?nicos en cada ejecuci?n y usa precios comerciales de S/ 20.00 y S/ 25.00. Conserva las respuestas en `target/demo-resultados.json`; no elimina datos. Puede indicarse `-BaseUrl http://localhost:18084`.

Resultados internos comprobados por la prueba A?F:

| Movimiento | Cantidad | Costo unitario valorizado | Importe valorizado interno | Stock posterior | Promedio posterior | Saldo mostrado PEN |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Compra 1 | 100 | 10.000000000000 | 1000.000000000000 | 100 | 10.000000000000 | 1000.00 |
| Compra 2 | 50 | 14.000000000000 | 700.000000000000 | 150 | 11.333333333333 | 1700.00 |
| Venta 1 | 80 | 11.333333333333 | 906.666666666640 | 70 | 11.333333333333 | 793.33 |
| Compra 3 | 30 | 15.000000000000 | 450.000000000000 | 100 | 12.433333333334 | 1243.33 |
| Venta 2 | 40 | 12.433333333334 | 497.333333333360 | 60 | 12.433333333334 | 746.00 |

Ventas comerciales: S/ 1600.00 y S/ 1000.00. Los costos de salida son independientes: S/ 906.67 y S/ 497.33.

Suite JUnit 5 + MockMvc: 12 pruebas, incluyendo A?F, validaci?n de cantidades y precisi?n, referencias inexistentes, duplicados, fechas retroactivas, productos repetidos, agotamiento y reingreso, fracciones, atomicidad multiproducto, fallos **reales** mediante restricciones SQL temporales en el segundo movimiento de compra y venta, ventas concurrentes y adquisici?n de bloqueos con detalles en orden inverso.

Resultados de la ejecuci?n: `target/surefire-reports/pe.edu.upsjb.comercialandina.ApiIntegracionTest.txt` y XML correspondiente. La ejecuci?n realizada obtuvo **12 pruebas, 0 fallos, 0 errores, 0 omitidas** y `BUILD SUCCESS`. Los errores SQL de restricciones `fallo_prueba` en el log son deliberados: verifican la reversi?n transaccional.

Tambi?n se ejecut? el JAR mediante HTTP en el puerto 18084, se registr? el ejercicio, se detuvo y se reinici? el proceso: **los cinco movimientos permanecieron id?nticos, con stock 60 y valor PEN 746.00**. Se utiliz? H2 en archivo `./.tools/persistencia/andina`, independiente de los datos normales. El script detiene ambos procesos al finalizar.

Para reproducir esta comprobaci?n despu?s de compilar:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\verificar-persistencia.ps1
```

Evidencias reales de esta ejecuci?n: `target/demo-resultados.json` (JSON recibido por HTTP, conservando sus decimales originales) y `target/persistencia-resultado.txt`. Los logs de arranque y reinicio est?n en `.tools/persistencia/`. El comando `clean` elimina los resultados de `target/`; pueden regenerarse con los comandos documentados.

No se detectaron problemas funcionales pendientes en las verificaciones ejecutadas. El servidor de prueba qued? detenido y la base normal `data/` se crea al iniciar la aplicaci?n por primera vez.

El repositorio Git es local; `.gitignore` excluye cach?s, temporales, base de datos, logs y compilados. No se ha generado el informe acad?mico final.

## Producci?n, Swagger y Render (segundo bloque)

Swagger: http://localhost:8080/swagger-ui/index.html. La ra?z muestra el sistema; Swagger permanece como documentaci?n secundaria.
Salud p?blica: /actuator/health, sin detalles internos.
Springdoc 2.8.x es compatible con Boot 3.5: https://springdoc.org/v2/faq.html.

Perfiles: local predeterminado (H2 archivo), test (H2 memoria), prod (PostgreSQL).
En prod, los GET son p?blicos y todas las escrituras requieren HTTP Basic.
Usar ?nicamente datos ficticios. Authorize en Swagger permite ingresar las credenciales.
Se desactiva CSRF para la API stateless; no hay sesiones ni formulario de login.
Usar exclusivamente HTTPS en Render. No guardar credenciales del docente en el repositorio.

Variables en Render:
- SPRING_PROFILES_ACTIVE=prod
- DB_URL=jdbc:postgresql://<host-neon>/<database>?sslmode=require
- DB_USERNAME=<usuario-neon>
- DB_PASSWORD=<secreto-neon>
- APP_ADMIN_USER=<usuario-administrador>
- APP_ADMIN_PASSWORD=<contrase?a-larga-?nica>
- PORT: proporcionado por Render; local usa 8080.

Crear un Web Service en Render conectado a la rama main del repositorio.
Seleccionar runtime Docker y Dockerfile en la ra?z. Configurar las variables
en el panel de secretos, Health Check Path /actuator/health y desplegar.
El Dockerfile compila con Java 17, ejecuta pruebas y normaliza mvnw a LF.
La imagen final utiliza un usuario sin privilegios. No contiene secretos de build.
Hibernate update est? habilitado por requisito; m?ximo 3 conexiones SSL a Neon.

Para comprobar el contenedor donde Docker est? instalado:
docker build -t comercial-andina .
docker run --rm -p 8080:8080 comercial-andina
Para producci?n inyectar las variables mediante el gestor de secretos del entorno.

Pendiente de validaci?n externa: conexi?n real a Neon, DDL PostgreSQL,
bloqueos concurrentes en PostgreSQL y despliegue Render. Docker no est?
instalado en este entorno, por lo que no se afirma haber compilado la imagen.
La seguridad se prueba con perfil prod y datasource H2 sustituido ?nicamente
en el test; esto no constituye una prueba PostgreSQL.

Evidencias: docs/evidencias/. Diagramas: docs/diagramas/.
Trazabilidad: docs/trazabilidad.md. Colecci?n: docs/postman/.
Reproducir HTTP aislado tras compilar: python scripts/evidencias.py.


Verificacion final del segundo bloque: 14 pruebas aprobadas y 22 solicitudes HTTP A-F comprobadas. Evidencias en docs/evidencias/.


## Interfaz empresarial
Abrir http://localhost:8080/ o el servicio Render publicado.
Recursos propios HTML/CSS/JavaScript modular en src/main/resources/static,
sin CDN ni proceso de compilacion frontend. Navegacion por fragmentos:
resumen, productos, proveedores, clientes, compras, ventas, inventario y Kardex.
Compras y ventas usan formularios completos con filas editables, stock visible,
totales estimados y confirmacion explicita. El servidor calcula los valores
definitivos. Kardex muestra exclusivamente saldos historicos del backend,
con exportacion CSV e impresion. No se insertan datos al cargar.

Seguridad: credenciales Basic exclusivamente en memoria; fetch usa
credentials:omit. Cerrar acceso o recargar elimina las credenciales de la UI.
GET /api/acceso verifica la autorizacion en prod. El filtro BrowserWriteFilter
rechaza escrituras con Origin externo o Sec-Fetch-Site distinto de same-origin/none.
No se habilita CORS; los clientes API no navegadores siguen siendo compatibles.
Los datos API se escapan al generar HTML; las exportaciones neutralizan
prefijos de formulas CSV. Mantener HTTPS en produccion.
Los importes calculados en JavaScript son vistas estimadas; ninguna regla
de valorizacion ni de stock depende de ellos.

Demostracion visual y remota: docs/demo-interfaz.md.
Validacion visual pendiente: el host de navegador y el canal nativo de
Computer Use no estuvieron disponibles; no se afirma una revision real
en 1920x1080, 1366x768, tablet ni movil. Existen reglas CSS para esos rangos.

## Datos ficticios verificados en produccion
Carga REST completada en Render/PostgreSQL Neon: 12 productos, 5 proveedores,
8 clientes, 15 compras y 10 ventas. El producto DEMO-PPM-001 (ID 1)
conserva exclusivamente los cinco movimientos obligatorios: stock 60,
promedio 12.433333333334, valor PEN 746.00. Venta de 61 rechazada con 409,
sin cambios en inventario, Kardex ni ventas. Salud UP y raiz HTTP 200.
Esta comprobacion de disponibilidad supera la espera agotada descrita
en la entrega anterior; no sustituye una auditoria visual en navegador.

Evidencias reales: docs/evidencias/produccion/resultados.md y archivos JSON.
Son distintas de las pruebas H2 de docs/evidencias/.
Verificacion de solo lectura: python scripts/verificar-produccion.py.
Carga reproducible: powershell -NoProfile -ExecutionPolicy Bypass -File scripts/poblar-produccion.ps1.
Solicita credenciales localmente, solo en memoria; no las publica.
No ejecutar dos cargas simultaneas. Reconcilia catalogos y operaciones por
contenido antes de escribir; detiene la secuencia PPM ante movimientos
inesperados y no reintenta automaticamente un POST con respuesta incierta.
No elimina datos ni utiliza SQL. No es necesario volver a poblar: ya esta listo
para capturas. No se modificaron frontend, backend ni reglas de negocio.
