"""Read-only verification of the already completed production load."""
from pathlib import Path
import urllib.request,json
from decimal import Decimal
from datetime import datetime,timezone
out=Path(__file__).resolve().parents[1]/"docs/evidencias/produccion"
assert (out/"resultado.json").exists(),"Carga aun pendiente: no iniciar otra carga."
base="https://pd04-comercial-andina.onrender.com"
def get(path,name):
    with urllib.request.urlopen(base+path,timeout=90) as r:
        raw=r.read().decode();assert r.status==200
    (out/name).write_text(raw,encoding="utf-8")
    return json.loads(raw,parse_float=Decimal)
catalogs={r:get("/api/"+r,r+".json") for r in ["productos","proveedores","clientes","compras","ventas","inventario"]}
assert {k:len(v) for k,v in catalogs.items()}==dict(productos=12,proveedores=5,clientes=8,compras=15,ventas=10,inventario=12)
p=next(p for p in catalogs["productos"] if p["codigo"]=="DEMO-PPM-001")
inv=get("/api/inventario/"+str(p["id"]),"inventario-ppm.json")
ledger=get("/api/kardex/"+str(p["id"]),"kardex-ppm.json")
assert len(ledger)==5 and inv["stock"]==60 and inv["valorTotal"]==746
expected=[(100,"10","1000","1000"),(150,"11.333333333333","1700","700"),(70,"11.333333333333","793.333333333360","906.666666666640"),(100,"12.433333333334","1243.333333333360","450"),(60,"12.433333333334","746","497.333333333360")]
for m,(q,avg,value,amount) in zip(ledger,expected):
 assert m["stockPosterior"]==q and m["costoPromedioPosterior"]==Decimal(avg) and m["valorSaldo"]==Decimal(value)
 assert m["valorEntrada" if m["tipo"]=="ENTRADA" else "valorSalida"]==Decimal(amount)
assert inv["valorTotal"]==ledger[-1]["valorSaldo"]
records=[json.loads(l) for f in out.glob("http-*.jsonl") for l in f.read_text().splitlines()]
rejected=[r for r in records if r["method"]=="POST" and r["path"]=="/api/ventas" and r["status"]==409]
assert rejected and rejected[-1]["request"]["detalles"][0]["cantidad"]==61
(out/"venta-rechazada.json").write_text(json.dumps(rejected[-1],indent=2),encoding="utf-8")
health=get("/actuator/health","salud.json");assert health["status"]=="UP"
with urllib.request.urlopen(base,timeout=90) as r:
 assert r.status==200 and b"/js/app.js" in r.read()
lines=["# Resultados reales en produccion","", "Verificado UTC: "+datetime.now(timezone.utc).isoformat(),"",
"Origen: "+base+". PostgreSQL/Neon es la base declarada del despliegue; se verifico su comportamiento mediante REST, sin acceso SQL.",
"Esta evidencia es independiente de las pruebas anteriores en H2.","",
"12 productos, 5 proveedores, 8 clientes, 15 compras y 10 ventas.",
f"Producto evaluado: ID {p['id']}, DEMO-PPM-001. Exclusivamente cinco movimientos.","",
"| Documento | Stock | Promedio | Importe valorizado | Saldo PEN |","|---|---:|---:|---:|---:|"]
for m in ledger:lines.append(f"| {m['documentoOrigen']} | {m['stockPosterior']} | {m['costoPromedioPosterior']} | {m['importeMonetario']} | {m['valorSaldoMonetario']} |")
lines+=["","Venta de 61 unidades: HTTP 409. El proceso comparo inventario, Kardex y lista de ventas antes y despues; no hubo cambios. Consulta independiente final: stock 60, valor PEN 746.00, cinco movimientos.",
"","Salud UP. La raiz respondio 200 y contiene la interfaz empresarial. Sin capturas simuladas. No se registraron datos en esta verificacion."]
(out/"resultados.md").write_text("\n".join(lines)+"\n",encoding="utf-8")
print("VERIFICACION OK: 12 productos, 5 proveedores, 8 clientes, 15 compras, 10 ventas; PPM 60 / 746; rechazo 409; salud UP; interfaz 200")
