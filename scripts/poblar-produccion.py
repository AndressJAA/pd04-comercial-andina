"""Only fictional data through REST. Credentials arrive on stdin, never in files."""
import sys,json,urllib.request,urllib.error,base64
from pathlib import Path
from decimal import Decimal
from datetime import datetime,timezone
base="https://pd04-comercial-andina.onrender.com"
out=Path(__file__).resolve().parents[1]/"docs/evidencias/produccion"
out.mkdir(parents=True,exist_ok=True)
credentials=json.loads(sys.stdin.readline())
auth="Basic "+base64.b64encode((credentials["user"]+":"+credentials["password"]).encode()).decode()
credentials.clear()
log=out/("http-"+datetime.now(timezone.utc).strftime("%Y%m%dT%H%M%SZ")+".jsonl")
def call(path,body=None,expected=None):
    method="POST" if body is not None else "GET"
    request=urllib.request.Request(base+path,data=json.dumps(body).encode() if body is not None else None,headers={"Authorization":auth,"Content-Type":"application/json"},method=method)
    try:
        with urllib.request.urlopen(request,timeout=90) as r: status=r.status;raw=r.read().decode()
    except urllib.error.HTTPError as e:status=e.code;raw=e.read().decode()
    with log.open("a",encoding="utf-8") as f:f.write(json.dumps(dict(timestamp=datetime.now(timezone.utc).isoformat(),method=method,path=path,request=body,status=status,responseJSON=raw),ensure_ascii=False)+"\n")
    if status!=(expected or (201 if body is not None else 200)):raise RuntimeError(f"HTTP {status}: {path}. No automatic retry.")
    return json.loads(raw,parse_float=Decimal)
def ensure(resource,key,value,body):
    existing=call("/api/"+resource)
    found=[x for x in existing if x[key]==value]
    if len(found)>1:raise RuntimeError("Duplicate catalog key")
    return found[0] if found else call("/api/"+resource,body)
def operation(kind,body):
    # Compare exact business payload with persisted documents before every POST.
    matches=[]
    for d in call("/api/"+kind):
        if d["fecha"]!=body["fecha"]:continue
        party="proveedorId" if kind=="compras" else "clienteId"
        if d[party]!=body[party]:continue
        clean=[{k:v[k] for k in body["detalles"][0]} for v in d["detalles"]]
        if clean==json.loads(json.dumps(body["detalles"]),parse_float=Decimal):matches.append(d)
    if len(matches)>1:raise RuntimeError("Multiple matching operations; manual review required")
    return matches[0] if matches else call("/api/"+kind,body)
def run():
    call("/api/acceso")
    names=["Arroz extra 5 kg","Aceite vegetal 1 litro","Azucar blanca 1 kg","Leche evaporada 400 g","Fideos 500 g","Agua mineral 625 ml","Gaseosa 1.5 litros","Detergente 800 g","Jabon de tocador 90 g","Papel higienico 4 unidades","Lavavajillas 500 g","Atun en conserva 170 g"]
    prices=[20,9,4.5,4.2,3.5,2,6.5,8.5,2.5,7.5,5,6.5]
    products=[]
    for i,name in enumerate(names):
        code="DEMO-PPM-001" if i==0 else f"DEMO-COM-{i:03}"
        products.append(ensure("productos","codigo",code,dict(codigo=code,descripcion=name,unidadMedida="UND",precioVenta=prices[i])))
    suppliers=[ensure("proveedores","documento",f"DEMO-PROV-{i+1:02}",dict(documento=f"DEMO-PROV-{i+1:02}",nombre="DEMO "+n)) for i,n in enumerate(["Alimentos Sierra Comercial","Distribuidora Bebidas Costa","Limpieza Andina Mayorista","Higiene Comercial Sur","Abarrotes Valle Central"])]
    clients=[ensure("clientes","documento",f"DEMO-CLI-{i+1:02}",dict(documento=f"DEMO-CLI-{i+1:02}",nombre="DEMO "+n)) for i,n in enumerate(["Bodega Los Olivos","Minimarket La Plaza","Comercial El Sol","Bodega Santa Rosa","Minimarket Horizonte","Restaurante El Valle","Tienda La Esquina","Comedor Las Palmeras"])]
    pid=products[0]["id"]
    expected=[("ENTRADA",100,10,100,"10","1000"),("ENTRADA",50,14,150,"11.333333333333","1700"),("SALIDA",80,20,70,"11.333333333333","793.333333333360"),("ENTRADA",30,15,100,"12.433333333334","1243.333333333360"),("SALIDA",40,25,60,"12.433333333334","746")]
    def validate(ms):
        if len(ms)>5:return False
        for m,e in zip(ms,expected):
            typ,q,price,stock,avg,value=e
            if m["tipo"]!=typ or m["stockPosterior"]!=stock or m["costoPromedioPosterior"]!=Decimal(avg) or m["valorSaldo"]!=Decimal(value):return False
            if m["cantidadEntrada" if typ=="ENTRADA" else "cantidadSalida"]!=q:return False
            if typ=="ENTRADA" and m["costoUnitario"]!=price:return False
            doc=call("/api/"+("compras" if typ=="ENTRADA" else "ventas")+"/"+str(m["operacionId"]))
            if len(doc["detalles"])!=1:return False
            if typ=="SALIDA" and doc["detalles"][0]["precioVenta"]!=price:return False
        return True
    movements=call(f"/api/kardex/{pid}")
    conflict=not validate(movements)
    if not conflict:
        for e in expected[len(movements):]:
            typ,q,price,*_=e;buy=typ=="ENTRADA"
            body=dict(fecha="2026-11-28",detalles=[dict(productoId=pid,cantidad=q,**{("costoUnitario" if buy else "precioVenta"):price})],**{("proveedorId" if buy else "clienteId"):(suppliers[0]["id"] if buy else clients[0]["id"])})
            operation("compras" if buy else "ventas",body)
            movements=call(f"/api/kardex/{pid}")
            assert validate(movements)
            call(f"/api/inventario/{pid}")
    # Twelve additional purchases, uniquely identifiable payloads; never touch PPM product.
    for i in range(12):
        ids=[1+i%11,1+(i+3)%11]
        details=[dict(productoId=products[j]["id"],cantidad=100+i,costoUnitario=round(prices[j]*0.65,2)) for j in ids]
        operation("compras",dict(fecha="2026-11-28",proveedorId=suppliers[i%5]["id"],detalles=details))
    for i in range(8):
        ids=[1+i%11,1+(i+3)%11]
        details=[dict(productoId=products[j]["id"],cantidad=10+i,precioVenta=prices[j]) for j in ids]
        operation("ventas",dict(fecha="2026-11-28",clienteId=clients[i%8]["id"],detalles=details))
    if not conflict:
        before=call(f"/api/inventario/{pid}");ledger=call(f"/api/kardex/{pid}");sales=call("/api/ventas")
        call("/api/ventas",dict(fecha="2026-11-28",clienteId=clients[0]["id"],detalles=[dict(productoId=pid,cantidad=61,precioVenta=25)]),409)
        assert before==call(f"/api/inventario/{pid}") and ledger==call(f"/api/kardex/{pid}") and sales==call("/api/ventas")
        assert before["stock"]==60 and before["valorTotal"]==746 and len(ledger)==5
    counts={r:len(call("/api/"+r)) for r in ["productos","proveedores","clientes","compras","ventas","inventario"]}
    for p in products:call("/api/kardex/"+str(p["id"]))
    health=call("/actuator/health")
    with urllib.request.urlopen(base,timeout=90) as r: assert r.status==200 and b"/js/app.js" in r.read()
    summary=dict(origen=base,entorno="Produccion Render; PostgreSQL/Neon segun configuracion de despliegue",productoId=pid,codigo="DEMO-PPM-001",cantidades=counts,conflictoPPM=conflict,salud=health,stockInsuficiente="409 sin cambios" if not conflict else "no ejecutado")
    (out/"resultado.json").write_text(json.dumps(summary,indent=2),encoding="utf-8")
    print(json.dumps(summary))
try:run()
except Exception as e:
    (out/"pendiente.txt").write_text(str(e),encoding="utf-8")
    print("Detenido:",str(e));sys.exit(1)
finally:auth=""
