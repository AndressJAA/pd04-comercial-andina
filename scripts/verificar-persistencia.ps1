param([int]$Puerto = 18084)
$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)
New-Item -ItemType Directory -Force '.tools/persistencia', '.tools/tmp' | Out-Null
$baseUrl = "http://localhost:$Puerto"
$java = (Get-Command java).Source
$proceso = $null
function Iniciar-Servidor([string]$Sufijo) {
    Start-Process -FilePath $java -ArgumentList @(
        '-Djava.io.tmpdir=./.tools/tmp', '-jar', 'target/comercial-andina-1.0.0.jar',
        "--server.port=$Puerto", '--debug=false',
        '--spring.datasource.url=jdbc:h2:file:./.tools/persistencia/andina;DB_CLOSE_ON_EXIT=FALSE;LOCK_TIMEOUT=10000'
    ) -WorkingDirectory $PWD.Path -WindowStyle Hidden -PassThru -RedirectStandardOutput ".tools/persistencia/$Sufijo-out.log" -RedirectStandardError ".tools/persistencia/$Sufijo-err.log"
}
function Esperar-Servidor($Proceso) {
    for ($intento=0; $intento -lt 120; $intento++) {
        if ($Proceso.HasExited) { throw 'El proceso Java termino antes de iniciar; revisar .tools/persistencia/' }
        try { Invoke-RestMethod "$baseUrl/api/productos" -TimeoutSec 2 | Out-Null; return } catch { Start-Sleep -Milliseconds 500 }
    }
    throw 'Tiempo de espera excedido al iniciar el servidor'
}
try {
    # Fail instead of interacting with a server that belongs to someone else.
    $ocupado = $false
    try { Invoke-WebRequest -UseBasicParsing "$baseUrl/api/productos" -TimeoutSec 1 | Out-Null; $ocupado = $true } catch { }
    if ($ocupado) { throw "El puerto $Puerto ya esta ocupado" }
    $proceso = Iniciar-Servidor 'primero'
    Esperar-Servidor $proceso
    & "$PSScriptRoot/demo.ps1" -BaseUrl $baseUrl
    $resultado = Get-Content 'target/demo-resultados.json' -Raw | ConvertFrom-Json
    $id = $resultado.productoId
    $antes = (Invoke-WebRequest -UseBasicParsing "$baseUrl/api/kardex/$id").Content
    Stop-Process -Id $proceso.Id
    $proceso.WaitForExit()
    $proceso = Iniciar-Servidor 'reinicio'
    Esperar-Servidor $proceso
    $despues = (Invoke-WebRequest -UseBasicParsing "$baseUrl/api/kardex/$id").Content
    $inventario = Invoke-RestMethod "$baseUrl/api/inventario/$id"
    if ($antes -cne $despues -or $inventario.stock -ne 60 -or $inventario.valorTotalMonetario -ne 746) { throw 'Persistencia inconsistente despues del reinicio' }
    "PERSISTENCIA OK: producto $id, 5 movimientos identicos tras reinicio, stock 60, valor PEN 746.00" | Tee-Object -FilePath 'target/persistencia-resultado.txt'
} finally {
    if ($null -ne $proceso -and -not $proceso.HasExited) { Stop-Process -Id $proceso.Id; $proceso.WaitForExit() }
}
