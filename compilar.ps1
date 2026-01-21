# =====================================================
# Script de Compilación BARVIP
# PowerShell Native - Compatible con Windows
# =====================================================

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  BARVIP - Sistema de Compilacion" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Verificar PostgreSQL
Write-Host "[1/4] Verificando PostgreSQL..." -ForegroundColor Yellow
$pgService = Get-Service -Name "postgresql*" -ErrorAction SilentlyContinue

if ($pgService) {
    if ($pgService.Status -eq 'Running') {
        Write-Host "  OK PostgreSQL esta corriendo" -ForegroundColor Green
    } else {
        Write-Host "  ! PostgreSQL no esta corriendo. Intentando iniciar..." -ForegroundColor Yellow
        Start-Service $pgService.Name
        Write-Host "  OK PostgreSQL iniciado" -ForegroundColor Green
    }
} else {
    Write-Host "  ! PostgreSQL no encontrado" -ForegroundColor Yellow
}

Write-Host ""

# Limpiar compilaciones anteriores
Write-Host "[2/4] Limpiando compilaciones anteriores..." -ForegroundColor Yellow
mvn clean
if ($LASTEXITCODE -eq 0) {
    Write-Host "  OK Limpieza completada" -ForegroundColor Green
} else {
    Write-Host "  X Error en limpieza" -ForegroundColor Red
    exit 1
}

Write-Host ""

# Compilar proyecto
Write-Host "[3/4] Compilando proyecto..." -ForegroundColor Yellow
mvn compile
if ($LASTEXITCODE -eq 0) {
    Write-Host "  OK Compilacion exitosa" -ForegroundColor Green
} else {
    Write-Host "  X Error de compilacion" -ForegroundColor Red
    Write-Host ""
    Write-Host "Revisa los errores arriba" -ForegroundColor Yellow
    Read-Host "Presiona Enter para salir"
    exit 1
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  OK COMPILACION EXITOSA" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Preguntar si ejecutar
$ejecutar = Read-Host "Deseas ejecutar la aplicacion? (S/N)"

if ($ejecutar -eq "S" -or $ejecutar -eq "s") {
    Write-Host ""
    Write-Host "[4/4] Iniciando aplicacion..." -ForegroundColor Yellow
    Write-Host ""
    mvn javafx:run
} else {
    Write-Host ""
    Write-Host "Para ejecutar manualmente: mvn javafx:run" -ForegroundColor Cyan
}

Write-Host ""
Read-Host "Presiona Enter para salir"
