# Exporta la especificación OpenAPI a docs/openapi.json (con la aplicación corriendo).
# Uso: powershell -ExecutionPolicy Bypass -File scripts\exportar-openapi.ps1
param([string]$BaseUrl = "http://localhost:8080")
$destino = Join-Path $PSScriptRoot "..\docs\openapi.json"
Invoke-WebRequest -Uri "$BaseUrl/v3/api-docs" -OutFile $destino -UseBasicParsing
Write-Host "OpenAPI exportado en $destino"
