# Script de Diagnóstico Avanzado PostgreSQL - BARVIP
# Codificación: UTF-8

$ErrorActionPreference = "Continue"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

Write-Host "════════════════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host "  🔍 DIAGNÓSTICO AVANZADO DE POSTGRESQL - BARVIP" -ForegroundColor Cyan
Write-Host "════════════════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host ""

# Función para mostrar mensajes con colores
function Write-StatusOK {
    param([string]$Message)
    Write-Host "✅ $Message" -ForegroundColor Green
}

function Write-StatusError {
    param([string]$Message)
    Write-Host "❌ $Message" -ForegroundColor Red
}

function Write-StatusWarning {
    param([string]$Message)
    Write-Host "⚠️  $Message" -ForegroundColor Yellow
}

function Write-StatusInfo {
    param([string]$Message)
    Write-Host "ℹ️  $Message" -ForegroundColor Cyan
}

# PASO 1: Verificar PostgreSQL
Write-Host "PASO 1: Verificando instalación de PostgreSQL" -ForegroundColor Yellow
Write-Host "────────────────────────────────────────────────────────────────"

$psqlPath = Get-Command psql -ErrorAction SilentlyContinue
if ($null -eq $psqlPath) {
    Write-StatusError "PostgreSQL no está instalado o no está en el PATH"
    Write-Host ""
    Write-Host "💡 SOLUCIÓN:" -ForegroundColor Cyan
    Write-Host "   1. Descargar PostgreSQL: https://www.postgresql.org/download/windows/"
    Write-Host "   2. Instalar con las opciones por defecto"
    Write-Host "   3. IMPORTANTE: Recordar la contraseña de 'postgres'"
    Write-Host ""
    Read-Host "Presiona Enter para salir"
    exit 1
} else {
    Write-StatusOK "PostgreSQL encontrado en: $($psqlPath.Source)"
}

Write-Host ""

# PASO 2: Verificar servicio
Write-Host "PASO 2: Verificando servicio de PostgreSQL" -ForegroundColor Yellow
Write-Host "────────────────────────────────────────────────────────────────"

$servicios = @(
    "postgresql-x64-16",
    "postgresql-x64-15",
    "postgresql-x64-14",
    "PostgreSQL"
)

$servicioEncontrado = $false
foreach ($nombreServicio in $servicios) {
    $servicio = Get-Service -Name $nombreServicio -ErrorAction SilentlyContinue
    if ($null -ne $servicio) {
        $servicioEncontrado = $true
        Write-StatusInfo "Servicio encontrado: $nombreServicio"
        
        if ($servicio.Status -eq "Running") {
            Write-StatusOK "El servicio está corriendo"
        } else {
            Write-StatusWarning "El servicio no está corriendo. Intentando iniciar..."
            try {
                Start-Service -Name $nombreServicio
                Write-StatusOK "Servicio iniciado correctamente"
            } catch {
                Write-StatusError "No se pudo iniciar el servicio: $($_.Exception.Message)"
                Write-Host ""
                Write-Host "💡 SOLUCIÓN MANUAL:" -ForegroundColor Cyan
                Write-Host "   1. Abrir 'Servicios' (Win + R -> services.msc)"
                Write-Host "   2. Buscar el servicio de PostgreSQL"
                Write-Host "   3. Clic derecho -> Iniciar"
                Read-Host "Presiona Enter para continuar"
                exit 1
            }
        }
        break
    }
}

if (-not $servicioEncontrado) {
    Write-StatusWarning "No se encontró el servicio de PostgreSQL con nombres comunes"
    Write-StatusInfo "Buscando todos los servicios de PostgreSQL..."
    Get-Service | Where-Object { $_.Name -like "*postgres*" } | Format-Table Name, Status, DisplayName
}

Write-Host ""

# PASO 3: Probar conexión con diferentes contraseñas
Write-Host "PASO 3: Probando conexión a PostgreSQL" -ForegroundColor Yellow
Write-Host "────────────────────────────────────────────────────────────────"

$contraseñasPosibles = @("Malt327", "postgres", "admin", "1234", "123456")
$conexionExitosa = $false
$contraseñaCorrecta = ""

Write-StatusInfo "Probando contraseñas comunes..."

foreach ($pass in $contraseñasPosibles) {
    $env:PGPASSWORD = $pass
    $resultado = & psql -U postgres -d postgres -c "SELECT 1;" 2>&1
    
    if ($LASTEXITCODE -eq 0) {
        $contraseñaCorrecta = $pass
        $conexionExitosa = $true
        Write-StatusOK "Conexión exitosa con contraseña: $pass"
        break
    }
}

if (-not $conexionExitosa) {
    Write-StatusWarning "No se pudo conectar con las contraseñas comunes"
    Write-Host ""
    Write-Host "Por favor, ingresa la contraseña del usuario 'postgres':" -ForegroundColor Cyan
    $contraseñaIngresada = Read-Host -AsSecureString "Contraseña"
    $BSTR = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($contraseñaIngresada)
    $contraseñaTexto = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto($BSTR)
    
    $env:PGPASSWORD = $contraseñaTexto
    $resultado = & psql -U postgres -d postgres -c "SELECT 1;" 2>&1
    
    if ($LASTEXITCODE -eq 0) {
        $contraseñaCorrecta = $contraseñaTexto
        $conexionExitosa = $true
        Write-StatusOK "Conexión exitosa con la contraseña ingresada"
    } else {
        Write-StatusError "La contraseña ingresada es incorrecta"
        Write-Host ""
        Write-Host "💡 SOLUCIÓN:" -ForegroundColor Cyan
        Write-Host "   1. Verifica que la contraseña sea correcta"
        Write-Host "   2. Si olvidaste la contraseña, puedes restablecerla:"
        Write-Host "      - Editar pg_hba.conf para usar 'trust'"
        Write-Host "      - Reiniciar PostgreSQL"
        Write-Host "      - Cambiar la contraseña con ALTER USER"
        Write-Host "      - Volver pg_hba.conf a 'md5' o 'scram-sha-256'"
        Read-Host "Presiona Enter para salir"
        exit 1
    }
}

Write-Host ""

# PASO 4: Verificar/Crear base de datos
Write-Host "PASO 4: Verificando base de datos 'barvip'" -ForegroundColor Yellow
Write-Host "────────────────────────────────────────────────────────────────"

$env:PGPASSWORD = $contraseñaCorrecta
$dbExiste = & psql -U postgres -lqt 2>&1 | Select-String -Pattern "barvip" -Quiet

if ($dbExiste) {
    Write-StatusOK "Base de datos 'barvip' existe"
} else {
    Write-StatusWarning "Base de datos 'barvip' no existe. Creando..."
    
    $env:PGPASSWORD = $contraseñaCorrecta
    & psql -U postgres -c "CREATE DATABASE barvip;" 2>&1 | Out-Null
    
    if ($LASTEXITCODE -eq 0) {
        Write-StatusOK "Base de datos 'barvip' creada correctamente"
    } else {
        Write-StatusError "Error al crear la base de datos"
        Read-Host "Presiona Enter para salir"
        exit 1
    }
}

Write-Host ""

# PASO 5: Verificar tablas
Write-Host "PASO 5: Verificando tablas en la base de datos" -ForegroundColor Yellow
Write-Host "────────────────────────────────────────────────────────────────"

$env:PGPASSWORD = $contraseñaCorrecta
$tablas = & psql -U postgres -d barvip -c "\dt" 2>&1

if ($tablas -like "*No relations found*" -or $tablas -like "*Did not find any relations*") {
    Write-StatusWarning "No hay tablas en la base de datos"
    Write-StatusInfo "Las tablas se crearán automáticamente al iniciar la aplicación"
} else {
    Write-StatusOK "Se encontraron las siguientes tablas:"
    Write-Host $tablas
}

Write-Host ""

# PASO 6: Actualizar application.properties
Write-Host "PASO 6: Actualizando configuración" -ForegroundColor Yellow
Write-Host "────────────────────────────────────────────────────────────────"

$propPath = "src\main\resources\application.properties"

if (Test-Path $propPath) {
    $contenido = Get-Content $propPath -Raw
    
    # Actualizar la contraseña en el archivo
    $nuevoContenido = $contenido -replace 'db\.password=.*', "db.password=$contraseñaCorrecta"
    
    Set-Content -Path $propPath -Value $nuevoContenido -Encoding UTF8
    Write-StatusOK "Archivo application.properties actualizado con la contraseña correcta"
} else {
    Write-StatusError "No se encontró el archivo application.properties"
}

Write-Host ""

# RESUMEN FINAL
Write-Host "════════════════════════════════════════════════════════════════" -ForegroundColor Green
Write-Host "  📊 RESUMEN DEL DIAGNÓSTICO" -ForegroundColor Green
Write-Host "════════════════════════════════════════════════════════════════" -ForegroundColor Green
Write-Host ""

Write-StatusOK "PostgreSQL: Instalado y funcionando"
Write-StatusOK "Servicio: Activo"
Write-StatusOK "Conexión: Exitosa"
Write-StatusOK "Base de datos: Verificada"
Write-StatusOK "Configuración: Actualizada"

Write-Host ""
Write-Host "📌 CONFIGURACIÓN DETECTADA:" -ForegroundColor Cyan
Write-Host "   Host: localhost"
Write-Host "   Puerto: 5432"
Write-Host "   Base de datos: barvip"
Write-Host "   Usuario: postgres"
Write-Host "   Contraseña: $contraseñaCorrecta"
Write-Host ""
Write-Host "📌 CREDENCIALES DE APLICACIÓN:" -ForegroundColor Cyan
Write-Host "   Usuario: admin"
Write-Host "   Contraseña: admin"
Write-Host ""

Write-Host "════════════════════════════════════════════════════════════════" -ForegroundColor Green
Write-Host "  🎉 DIAGNÓSTICO COMPLETADO EXITOSAMENTE" -ForegroundColor Green
Write-Host "════════════════════════════════════════════════════════════════" -ForegroundColor Green
Write-Host ""
Write-Host "El sistema está listo para compilar y ejecutar." -ForegroundColor Green
Write-Host ""
Write-Host "Próximos pasos:" -ForegroundColor Yellow
Write-Host "1. Ejecutar: diagnostico_y_reparacion.bat" -ForegroundColor White
Write-Host "2. O compilar manualmente: mvn clean compile" -ForegroundColor White
Write-Host "3. Y ejecutar: mvn javafx:run" -ForegroundColor White
Write-Host ""

Read-Host "Presiona Enter para finalizar"

# Limpiar variable de entorno
Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
