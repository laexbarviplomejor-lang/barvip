# ============================================
# INSTALADOR SIMPLIFICADO - BARVIP
# ============================================

param(
    [Parameter(Mandatory=$true)]
    [string]$DbPassword,
    
    [string]$DbName = "barvip",
    [string]$DbUser = "postgres",
    [string]$DbHost = "localhost",
    [int]$DbPort = 5432,
    
    [string]$JwtSecret = "BarVIP_Secret_Key_2024_Production_Real",
    [switch]$Force
)

# Configurar
$ErrorActionPreference = "Stop"
$startTime = Get-Date
$backupDir = "C:\BARVIP\backups"
$sqlDir = "C:\BARVIP\sql"
$logsDir = "C:\BARVIP\logs"

# Crear directorios
New-Item -ItemType Directory -Path $backupDir, $sqlDir, $logsDir -Force | Out-Null

# Función simple para logging
function Log-Info {
    param([string]$Message)
    $timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
    Write-Host "[INFO] $timestamp - $Message"
}

function Log-Error {
    param([string]$Message)
    $timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
    Write-Host "[ERROR] $timestamp - $Message" -ForegroundColor Red
}

function Log-Success {
    param([string]$Message)
    $timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
    Write-Host "[SUCCESS] $timestamp - $Message" -ForegroundColor Green
}

# ============================================
# INICIO INSTALACIÓN
# ============================================

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "INSTALADOR BARVIP - VERSION SIMPLIFICADA" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# 1. Verificar PostgreSQL
Log-Info "Verificando conexion a PostgreSQL..."
try {
    $env:PGPASSWORD = $DbPassword
    $psqlPath = Get-ChildItem "C:\Program Files\PostgreSQL\*\bin\psql.exe" | Select-Object -First 1 -ExpandProperty FullName
    
    if (-not $psqlPath) {
        throw "PostgreSQL no encontrado. Verifique instalacion."
    }
    
    $test = & $psqlPath -h $DbHost -p $DbPort -U $DbUser -d postgres -c "SELECT version();" 2>&1
    if ($LASTEXITCODE -eq 0) {
        Log-Success "PostgreSQL conectado: $($test[0])"
    } else {
        throw "Error conectando: $test"
    }
} catch {
    Log-Error "PostgreSQL no disponible: $_"
    exit 1
} finally {
    Remove-Item Env:\PGPASSWORD -ErrorAction SilentlyContinue
}

# 2. Crear base de datos
Log-Info "Creando base de datos '$DbName'..."
try {
    $env:PGPASSWORD = $DbPassword
    
    # Verificar si existe
    $exists = & $psqlPath -h $DbHost -p $DbPort -U $DbUser -d postgres -t -c "SELECT 1 FROM pg_database WHERE datname = '$DbName';" 2>&1
    
    if ([string]::IsNullOrWhiteSpace($exists.Trim())) {
        # Crear nueva
        & $psqlPath -h $DbHost -p $DbPort -U $DbUser -d postgres -c "CREATE DATABASE $DbName;" 2>&1 | Out-Null
        if ($LASTEXITCODE -eq 0) {
            Log-Success "Base de datos '$DbName' creada"
        } else {
            throw "Error creando base de datos"
        }
    } elseif ($Force) {
        Log-Info "Base de datos ya existe. Forzando recreacion..."
        # Terminar conexiones
        & $psqlPath -h $DbHost -p $DbPort -U $DbUser -d postgres -c "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname = '$DbName';" 2>&1 | Out-Null
        # Eliminar y recrear
        & $psqlPath -h $DbHost -p $DbPort -U $DbUser -d postgres -c "DROP DATABASE IF EXISTS $DbName;" 2>&1 | Out-Null
        & $psqlPath -h $DbHost -p $DbPort -U $DbUser -d postgres -c "CREATE DATABASE $DbName;" 2>&1 | Out-Null
        Log-Success "Base de datos '$DbName' recreada"
    } else {
        Log-Info "Base de datos '$DbName' ya existe (usa -Force para recrear)"
    }
} catch {
    Log-Error "Error con base de datos: $_"
    exit 1
} finally {
    Remove-Item Env:\PGPASSWORD -ErrorAction SilentlyContinue
}

# 3. Ejecutar script SQL
Log-Info "Ejecutando esquema SQL..."
$schemaFile = "$sqlDir\esquema_simplificado.sql"
if (Test-Path $schemaFile) {
    try {
        $env:PGPASSWORD = $DbPassword
        & $psqlPath -h $DbHost -p $DbPort -U $DbUser -d $DbName -f $schemaFile 2>&1 | Out-Null
        
        if ($LASTEXITCODE -eq 0) {
            Log-Success "Esquema SQL ejecutado exitosamente"
        } else {
            throw "Error ejecutando script SQL"
        }
    } catch {
        Log-Error "Error ejecutando SQL: $_"
        exit 1
    } finally {
        Remove-Item Env:\PGPASSWORD -ErrorAction SilentlyContinue
    }
} else {
    Log-Error "Archivo SQL no encontrado: $schemaFile"
    exit 1
}

# 4. Configurar variables de entorno
Log-Info "Configurando variables de entorno..."
try {
    # Variables del sistema
    [Environment]::SetEnvironmentVariable("DB_PASSWORD", $DbPassword, "Machine")
    [Environment]::SetEnvironmentVariable("DB_URL", "jdbc:postgresql://${DbHost}:${DbPort}/${DbName}", "Machine")
    [Environment]::SetEnvironmentVariable("DB_USERNAME", $DbUser, "Machine")
    [Environment]::SetEnvironmentVariable("JWT_SECRET", $JwtSecret, "Machine")
    
    Log-Success "Variables de entorno configuradas"
    Log-Info "  DB_URL: jdbc:postgresql://${DbHost}:${DbPort}/${DbName}"
    Log-Info "  DB_USERNAME: $DbUser"
    Log-Info "  DB_PASSWORD: [PROTEGIDO]"
    Log-Info "  JWT_SECRET: [PROTEGIDO]"
} catch {
    Log-Error "Error configurando variables: $_"
}

# 5. Verificar instalación
Log-Info "Verificando instalacion..."
try {
    $env:PGPASSWORD = $DbPassword
    
    $tables = & $psqlPath -h $DbHost -p $DbPort -U $DbUser -d $DbName -t -c "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public';" 2>&1
    $users = & $psqlPath -h $DbHost -p $DbPort -U $DbUser -d $DbName -t -c "SELECT COUNT(*) FROM usuarios;" 2>&1
    $products = & $psqlPath -h $DbHost -p $DbPort -U $DbUser -d $DbName -t -c "SELECT COUNT(*) FROM productos;" 2>&1
    
    Remove-Item Env:\PGPASSWORD
    
    Write-Host ""
    Write-Host "============================================" -ForegroundColor Green
    Write-Host "RESULTADOS INSTALACION:" -ForegroundColor Green
    Write-Host "============================================" -ForegroundColor Green
    Write-Host "Tablas creadas: $($tables.Trim())" -ForegroundColor White
    Write-Host "Usuarios creados: $($users.Trim())" -ForegroundColor White
    Write-Host "Productos creados: $($products.Trim())" -ForegroundColor White
    Write-Host ""
    Write-Host "Usuario administrador:" -ForegroundColor Yellow
    Write-Host "  Username: admin" -ForegroundColor White
    Write-Host "  Password: admin123" -ForegroundColor White
    Write-Host "  Email: admin@barvip.com" -ForegroundColor White
    Write-Host ""
    Write-Host "============================================" -ForegroundColor Green
    Write-Host "INSTALACION COMPLETADA EXITOSAMENTE" -ForegroundColor Green
    Write-Host "============================================" -ForegroundColor Green
    
} catch {
    Log-Error "Error en verificacion final: $_"
}

# 6. Crear resumen
$summary = @"
# RESUMEN INSTALACION BARVIP
Fecha: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')

## CONFIGURACION
- Base de datos: $DbName
- Host: ${DbHost}:${DbPort}
- Usuario: $DbUser

## RESULTADOS
- Tablas: $($tables.Trim())
- Usuarios: $($users.Trim())
- Productos: $($products.Trim())

## CREDENCIALES INICIALES
- Admin: admin / admin123

## PROXIMOS PASOS
1. Cerrar y reabrir PowerShell
2. Compilar: mvn clean compile
3. Ejecutar: mvn javafx:run
"@

$summary | Out-File -FilePath "C:\BARVIP\RESUMEN_INSTALACION.txt" -Encoding UTF8
Log-Info "Resumen guardado en: C:\BARVIP\RESUMEN_INSTALACION.txt"

$endTime = Get-Date
$duration = $endTime - $startTime
Log-Info "Instalacion completada en $($duration.TotalMinutes.ToString('0.00')) minutos"

Write-Host ""
Write-Host "🎉 INSTALACION COMPLETADA! Cierre y reabra PowerShell." -ForegroundColor Cyan

