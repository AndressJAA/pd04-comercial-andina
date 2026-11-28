"""Ejecutar desde la raiz, despues de clean verify. Solo datos ficticios en H2 aislada."""
import json, subprocess, time, urllib.request, urllib.error
from pathlib import Path
from decimal import Decimal
out=Path("docs/evidencias");out.mkdir(parents=True,exist_ok=True)
base="http://localhost:18085"
records=[]
def call(label,method,path,body=None,expected=200):
    data=None if body is None else json.dumps(body).encode()
    req=urllib.request.Request(base+path,data=data,method=method,headers={"Content-Type":"application/json"})
    try:
        with urllib.request.urlopen(req) as r: status=r.status; raw=r.read().decode()
    except urllib.error.HTTPError as e: status=e.code;raw=e.read().decode()
    records.append(dict(prueba=label,metodo=method,ruta=path,solicitud=body,codigoHTTP=status,respuestaJSON=raw,respuesta=json.loads(raw)))
    assert status==expected,(status,raw)
    return json.loads(raw,parse_float=Decimal)
log=open(out/"servidor.log","w",encoding="utf-8")
process=subprocess.Popen(["java","-jar","target/comercial-andina-1.0.0.jar","--server.port=18085","--debug=false","--spring.datasource.url=jdbc:h2:mem:evidencias;DB_CLOSE_DELAY=-1","--spring.jpa.hibernate.ddl-auto=create-drop"],stdout=log,stderr=subprocess.STDOUT)
try:
    for attempt in range(120):
        try:
            urllib.request.urlopen(base+"/actuator/health").close();break
        except Exception: time.sleep(1)
    # Verify actual JAR root and static assets over HTTP, not a browser rendering.
    static=[]
    for resource in ["/","/index.html","/css/app.css","/js/app.js","/js/api.js","/js/ui.js","/js/catalogs.js","/js/operations.js","/js/warehouse.js","/js/dashboard.js","/swagger-ui/index.html"]:
        with urllib.request.urlopen(base+resource) as response:
            content=response.read()
            assert response.status==200 and content
            if resource=="/": assert b'Comercial Andina' in content and b'/js/app.js' in content
            static.append(dict(ruta=resource,status=response.status,bytes=len(content)))
    (out/"recursos-frontend.json").write_text(json.dumps(static,indent=2),encoding="utf-8")
    p=call("A","POST","/api/productos",dict(codigo="EVID-001",descripcion="Producto ficticio",unidadMedida="UND",precioVenta=20),201)["id"]
    proveedor=call("A","POST","/api/proveedores",dict(documento="DEMO-PROV",nombre="Proveedor ficticio"),201)["id"]
    cliente=call("A","POST","/api/clientes",dict(documento="DEMO-CLI",nombre="Cliente ficticio"),201)["id"]
    for resource,id in [("productos",p),("proveedores",proveedor),("clientes",cliente)]:call("A","GET",f"/api/{resource}/{id}")
    def compra(label,cantidad,costo):
        return call(label,"POST","/api/compras",dict(fecha="2026-11-28",proveedorId=proveedor,detalles=[dict(productoId=p,cantidad=cantidad,costoUnitario=costo)]),201)
    def venta(label,cantidad,precio,status=201):
        return call(label,"POST","/api/ventas",dict(fecha="2026-11-28",clienteId=cliente,detalles=[dict(productoId=p,cantidad=cantidad,precioVenta=precio)]),status)
    compra("B",100,10);compra("B",50,14)
    inv=call("B","GET",f"/api/inventario/{p}");assert inv["costoPromedio"]==Decimal("11.333333333333")
    venta("C",80,20);call("C","GET",f"/api/kardex/{p}")
    compra("D",30,15);venta("D",40,25)
    antes=call("E-antes","GET",f"/api/inventario/{p}")
    kantes=call("E-antes","GET",f"/api/kardex/{p}")
    vantes=call("E-antes","GET","/api/ventas")
    venta("E",61,20,409)
    assert antes==call("E-despues","GET",f"/api/inventario/{p}")
    assert kantes==call("E-despues","GET",f"/api/kardex/{p}")
    assert vantes==call("E-despues","GET","/api/ventas")
    inv=call("F","GET",f"/api/inventario/{p}")
    k=call("F","GET",f"/api/kardex/{p}")
    assert inv["valorTotal"]==k[-1]["valorSaldo"]==746
    assert inv["stock"]==k[-1]["stockPosterior"]==60

    lines=["# Resultados HTTP reales","","A-F aprobadas. E: HTTP 409 sin cambios parciales. F: saldo exacto.","","| Movimiento | Stock | Promedio | Saldo PEN |","|---|---:|---:|---:|"]
    for m in k: lines.append(f'| {m["tipo"]} | {m["stockPosterior"]} | {m["costoPromedioPosterior"]} | {m["valorSaldoMonetario"]} |')
    (out/"resultados.md").write_text(chr(10).join(lines),encoding="utf-8")
    print("Evidencias A-F aprobadas:",len(records),"solicitudes")
finally:
    (out/"http.json").write_text(json.dumps(records,ensure_ascii=False,indent=2),encoding="utf-8")
    process.terminate();process.wait(timeout=20);log.close()
