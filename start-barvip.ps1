# ===================================================
# Script de Inicio Profesional - Bar VIP System
# ===================================================
Write-Host "=== Bar VIP Management System ===" -ForegroundColor Cyan
Write-Host "Version 1.0.0 - Production Mode
" -ForegroundColor Cyan

# Cargar variables de entorno
$env:DB_URL = [System.Environment]::GetEnvironmentVariable('DB_URL', 'User')
$env:DB_USERNAME = [System.Environment]::GetEnvironmentVariable('DB_USERNAME', 'User')
$env:DB_PASSWORD = [System.Environment]::GetEnvironmentVariable('DB_PASSWORD', 'User')
$env:JWT_SECRET = [System.Environment]::GetEnvironmentVariable('JWT_SECRET', 'User')

# Verificar configuración
if (-not $env:DB_URL) {
    Write-Host "ERROR: Variables de entorno no configuradas" -ForegroundColor Red
    Write-Host "Ejecute el script de configuración primero" -ForegroundColor Yellow
    exit 1
}

Write-Host "Configuración:" -ForegroundColor Yellow
Write-Host "  Database: $env:DB_URL" -ForegroundColor Gray
Write-Host "  Usuario: $env:DB_USERNAME" -ForegroundColor Gray
Write-Host "  SSL Mode: Required
" -ForegroundColor Gray

# Compilar
Write-Host "Compilando proyecto..." -ForegroundColor Yellow
mvn clean compile

if ($LASTEXITCODE -eq 0) {
    Write-Host "Compilación exitosa
" -ForegroundColor Green
    Write-Host "Iniciando aplicación..." -ForegroundColor Yellow
    mvn javafx:run
} else {
    Write-Host "Error en compilación" -ForegroundColor Red
    exit 1
}
