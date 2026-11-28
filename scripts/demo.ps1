param([string]$BaseUrl = "http://localhost:8080", [switch]$Autenticar)
$ErrorActionPreference = "Stop"
$headers = @{}
if ($Autenticar) {
    $credential = Get-Credential -Message "Acceso administrativo Comercial Andina"
    $pair = $credential.UserName + ":" + $credential.GetNetworkCredential().Password
    $headers.Authorization = "Basic " + [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($pair))
    $pair = $null
}
Set-Location (Split-Path $PSScriptRoot -Parent)
function Post-Json([string]$Path, $Body) {
    $json = $Body | ConvertTo-Json -Depth 10 -Compress
    $response = Invoke-WebRequest -Headers $headers -UseBasicParsing -Method Post -Uri "$BaseUrl/api/$Path" -ContentType "application/json; charset=utf-8" -Body ([System.Text.Encoding]::UTF8.GetBytes($json))
    if ($null -ne $script:operacionesRaw) { $script:operacionesRaw.Add($response.Content) }
    $response.Content | ConvertFrom-Json
}
# A new set of catalogs for each run; no existing records are deleted.
$suffix = [Guid]::NewGuid().ToString('N').Substring(0, 12)
$producto = Post-Json 'productos' @{ codigo="DEMO-$suffix"; descripcion='Producto ejercicio PD04'; unidadMedida='UND'; precioVenta=20 }
$proveedor = Post-Json 'proveedores' @{ documento="PR-$suffix"; nombre='Proveedor ejercicio' }
$cliente = Post-Json 'clientes' @{ documento="CL-$suffix"; nombre='Cliente ejercicio' }
$fecha = '2026-11-28'
function Compra([decimal]$Cantidad, [decimal]$Costo) {
    Post-Json 'compras' @{ fecha=$fecha; proveedorId=$proveedor.id; detalles=@(@{ productoId=$producto.id; cantidad=$Cantidad; costoUnitario=$Costo }) }
}
function Venta([decimal]$Cantidad, [decimal]$Precio) {
    Post-Json 'ventas' @{ fecha=$fecha; clienteId=$cliente.id; detalles=@(@{ productoId=$producto.id; cantidad=$Cantidad; precioVenta=$Precio }) }
}
$script:operacionesRaw = [System.Collections.Generic.List[string]]::new()
$operaciones = @( (Compra 100 10); (Compra 50 14); (Venta 80 20); (Compra 30 15); (Venta 40 25) )
$inventarioRaw = (Invoke-WebRequest -UseBasicParsing "$BaseUrl/api/inventario/$($producto.id)").Content
$kardexRaw = (Invoke-WebRequest -UseBasicParsing "$BaseUrl/api/kardex/$($producto.id)").Content
$inventario = $inventarioRaw | ConvertFrom-Json
$kardex = $kardexRaw | ConvertFrom-Json
if ($inventario.stock -ne 60 -or $inventario.valorTotalMonetario -ne 746 -or $kardex.Count -ne 5) { throw 'El ejercicio no produjo el saldo esperado' }
# Preserve original JSON decimals exactly in the saved evidence.
$resultado = '{"productoId":' + $producto.id + ',"operaciones":[' + ($script:operacionesRaw -join ',') + '],"inventario":' + $inventarioRaw + ',"kardex":' + $kardexRaw + '}'
New-Item -ItemType Directory -Force 'target' | Out-Null
$resultado | Set-Content -Encoding UTF8 'target/demo-resultados.json'
$kardex | Select-Object id,tipo,cantidadEntrada,cantidadSalida,costoUnitario,stockPosterior,costoPromedioPosterior,valorSaldoMonetario | Format-Table -AutoSize
Write-Host "Producto $($producto.id): stock 60; valor PEN 746.00. Respuestas en target/demo-resultados.json"

$headers.Clear()
$credential = $null
