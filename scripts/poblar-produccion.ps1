$ErrorActionPreference = 'Stop'
$OutputEncoding = [System.Text.UTF8Encoding]::new()
Set-Location (Split-Path $PSScriptRoot -Parent)
$cred = Get-Credential -Message 'Render Comercial Andina: credenciales administrativas (solo memoria)'
if ($null -eq $cred) { exit 1 }
try {
    @{user=$cred.UserName;password=$cred.GetNetworkCredential().Password} | ConvertTo-Json -Compress | python scripts/poblar-produccion.py
    if ($LASTEXITCODE -ne 0) { Write-Host 'Proceso detenido. Revisar docs/evidencias/produccion/pendiente.txt' }
} finally { $cred=$null }
Read-Host 'Pulse Enter para cerrar'
