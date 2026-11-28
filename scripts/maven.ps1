# Keeps Maven distribution, repository and temporary downloads inside this project.
$ErrorActionPreference = "Stop"
Set-Location (Split-Path $PSScriptRoot -Parent)
New-Item -ItemType Directory -Force '.tools/tmp' | Out-Null
$env:MAVEN_USER_HOME = "$PWD/.m2"
$env:TEMP = "$PWD/.tools/tmp"
$env:TMP = $env:TEMP
& "$PWD/mvnw.cmd" @args
exit $LASTEXITCODE
