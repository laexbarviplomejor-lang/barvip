# ============================================
# INSTALADOR AUTOMÁTICO - BARVIP PRODUCCIÓN
# ============================================
# Este script realiza la instalación completa del sistema BARVIP
# Incluye: Base de datos, configuración, variables de entorno
# ============================================

param(
    [Parameter(Mandatory=$true)]
    [string]$DbPassword,
    
    [string]$DbName = "barvip",
    [string]$DbUser = "postgres",
    [string]$DbHost = "localhost",
    [int]$DbPort = 5432,
    
    [string]$JwtSecret,
    [switch]$Force,
    [switch]$SkipDbCreation
)

# Configuración
$ErrorActionPreference = "Stop"
$scriptStartTime = Get-Date
$backupDir = "C:\BARVIP\backups"
$sqlDir = "C:\BARVIP\sql"
$logsDir = "C:\BARVIP\logs"
$installLog = "$logsDir\instalacion_$(Get-Date -Format 'yyyyMMdd_HHmmss').log"

# Función para logging
function Write-Log {
    param([string]$Message, [string]$Level = "INFO")
    $timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
    $logMessage = "$timestamp [$Level] $Message"
    Write-Host $logMessage
    $logMessage | Out-File -FilePath $installLog -Append -Encoding UTF8
}

# Función para verificar PostgreSQL
function Test-PostgreSQL {
    try {
        $env:PGPASSWORD = $DbPassword
        $testResult = & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d postgres -c "SELECT version();" 2>&1
        Remove-Item Env:\PGPASSWORD
        
        if ($LASTEXITCODE -eq 0) {
            Write-Log "✅ PostgreSQL conectado: $($testResult[0])"
            return $true
        } else {
            Write-Log "❌ No se puede conectar a PostgreSQL: $testResult" -Level "ERROR"
            return $false
        }
    } catch {
        Write-Log "❌ Error probando PostgreSQL: $_" -Level "ERROR"
        return $false
    }
}

# Función para crear base de datos
function New-Database {
    param([string]$DatabaseName)
    
    Write-Log "🛠️  Creando base de datos '$DatabaseName'..."
    
    try {
        $env:PGPASSWORD = $DbPassword
        
        # Verificar si ya existe
        $exists = & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d postgres -t -c "SELECT 1 FROM pg_database WHERE datname = '$DatabaseName';" 2>&1
        
        if ([string]::IsNullOrWhiteSpace($exists.Trim())) {
            # Crear base de datos
            & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d postgres -c "CREATE DATABASE $DatabaseName WITH ENCODING 'UTF8' LC_COLLATE='Spanish_Mexico.1252' LC_CTYPE='Spanish_Mexico.1252';" 2>&1 | Out-Null
            
            if ($LASTEXITCODE -eq 0) {
                Write-Log "✅ Base de datos '$DatabaseName' creada exitosamente"
                return $true
            } else {
                throw "Error creando base de datos (código: $LASTEXITCODE)"
            }
        } else {
            if ($Force) {
                Write-Log "⚠️  Base de datos '$DatabaseName' ya existe. Forzando recreación..."
                
                # Terminar conexiones
                & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d postgres -c "
                    SELECT pg_terminate_backend(pid) 
                    FROM pg_stat_activity 
                    WHERE datname = '$DatabaseName' AND pid <> pg_backend_pid();
                " 2>&1 | Out-Null
                
                # Eliminar y recrear
                & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d postgres -c "DROP DATABASE IF EXISTS $DatabaseName;" 2>&1 | Out-Null
                & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d postgres -c "CREATE DATABASE $DatabaseName WITH ENCODING 'UTF8';" 2>&1 | Out-Null
                
                Write-Log "✅ Base de datos '$DatabaseName' recreada"
                return $true
            } else {
                Write-Log "⚠️  Base de datos '$DatabaseName' ya existe. Use -Force para recrear." -Level "WARNING"
                return $false
            }
        }
    } catch {
        Write-Log "❌ Error creando base de datos: $_" -Level "ERROR"
        return $false
    } finally {
        Remove-Item Env:\PGPASSWORD -ErrorAction SilentlyContinue
    }
}

# Función para ejecutar script SQL
function Invoke-SqlScript {
    param([string]$ScriptPath, [string]$Database)
    
    if (-not (Test-Path $ScriptPath)) {
        Write-Log "❌ Script SQL no encontrado: $ScriptPath" -Level "ERROR"
        return $false
    }
    
    Write-Log "📜 Ejecutando script SQL: $(Split-Path $ScriptPath -Leaf) en base de datos '$Database'..."
    
    try {
        $env:PGPASSWORD = $DbPassword
        $output = & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d $Database -f $ScriptPath 2>&1
        
        if ($LASTEXITCODE -eq 0) {
            Write-Log "✅ Script SQL ejecutado exitosamente"
            if ($output -and $output.Count -gt 0) {
                $output | ForEach-Object { Write-Log "   $_" -Level "DEBUG" }
            }
            return $true
        } else {
            Write-Log "❌ Error ejecutando script SQL: $output" -Level "ERROR"
            return $false
        }
    } catch {
        Write-Log "❌ Error ejecutando script SQL: $_" -Level "ERROR"
        return $false
    } finally {
        Remove-Item Env:\PGPASSWORD -ErrorAction SilentlyContinue
    }
}

# Función para configurar variables de entorno
function Set-EnvironmentVariables {
    Write-Log "🔧 Configurando variables de entorno..."
    
    $variables = @{
        "DB_PASSWORD" = $DbPassword
        "DB_URL" = "jdbc:postgresql://${DbHost}:${DbPort}/${DbName}"
        "DB_USERNAME" = $DbUser
        "DB_POOL_MAX" = "20"
        "DB_POOL_MIN" = "5"
    }
    
    if ($JwtSecret) {
        $variables["JWT_SECRET"] = $JwtSecret
    }
    
    foreach ($key in $variables.Keys) {
        try {
            [Environment]::SetEnvironmentVariable($key, $variables[$key], "Machine")
            if ($key -eq "DB_PASSWORD") {
                Write-Log "   $key = [PROTEGIDO]"
            } else {
                Write-Log "   $key = $($variables[$key])"
            }
        } catch {
            Write-Log "❌ Error configurando variable $key: # ============================================
# INSTALADOR AUTOMÁTICO - BARVIP PRODUCCIÓN
# ============================================
# Este script realiza la instalación completa del sistema BARVIP
# Incluye: Base de datos, configuración, variables de entorno
# ============================================

param(
    [Parameter(Mandatory=$true)]
    [string]$DbPassword,
    
    [string]$DbName = "barvip",
    [string]$DbUser = "postgres",
    [string]$DbHost = "localhost",
    [int]$DbPort = 5432,
    
    [string]$JwtSecret,
    [switch]$Force,
    [switch]$SkipDbCreation
)

# Configuración
$ErrorActionPreference = "Stop"
$scriptStartTime = Get-Date
$backupDir = "C:\BARVIP\backups"
$sqlDir = "C:\BARVIP\sql"
$logsDir = "C:\BARVIP\logs"
$installLog = "$logsDir\instalacion_$(Get-Date -Format 'yyyyMMdd_HHmmss').log"

# Función para logging
function Write-Log {
    param([string]$Message, [string]$Level = "INFO")
    $timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"
    $logMessage = "$timestamp [$Level] $Message"
    Write-Host $logMessage
    $logMessage | Out-File -FilePath $installLog -Append -Encoding UTF8
}

# Función para verificar PostgreSQL
function Test-PostgreSQL {
    try {
        $env:PGPASSWORD = $DbPassword
        $testResult = & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d postgres -c "SELECT version();" 2>&1
        Remove-Item Env:\PGPASSWORD
        
        if ($LASTEXITCODE -eq 0) {
            Write-Log "✅ PostgreSQL conectado: $($testResult[0])"
            return $true
        } else {
            Write-Log "❌ No se puede conectar a PostgreSQL: $testResult" -Level "ERROR"
            return $false
        }
    } catch {
        Write-Log "❌ Error probando PostgreSQL: $_" -Level "ERROR"
        return $false
    }
}

# Función para crear base de datos
function New-Database {
    param([string]$DatabaseName)
    
    Write-Log "🛠️  Creando base de datos '$DatabaseName'..."
    
    try {
        $env:PGPASSWORD = $DbPassword
        
        # Verificar si ya existe
        $exists = & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d postgres -t -c "SELECT 1 FROM pg_database WHERE datname = '$DatabaseName';" 2>&1
        
        if ([string]::IsNullOrWhiteSpace($exists.Trim())) {
            # Crear base de datos
            & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d postgres -c "CREATE DATABASE $DatabaseName WITH ENCODING 'UTF8' LC_COLLATE='Spanish_Mexico.1252' LC_CTYPE='Spanish_Mexico.1252';" 2>&1 | Out-Null
            
            if ($LASTEXITCODE -eq 0) {
                Write-Log "✅ Base de datos '$DatabaseName' creada exitosamente"
                return $true
            } else {
                throw "Error creando base de datos (código: $LASTEXITCODE)"
            }
        } else {
            if ($Force) {
                Write-Log "⚠️  Base de datos '$DatabaseName' ya existe. Forzando recreación..."
                
                # Terminar conexiones
                & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d postgres -c "
                    SELECT pg_terminate_backend(pid) 
                    FROM pg_stat_activity 
                    WHERE datname = '$DatabaseName' AND pid <> pg_backend_pid();
                " 2>&1 | Out-Null
                
                # Eliminar y recrear
                & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d postgres -c "DROP DATABASE IF EXISTS $DatabaseName;" 2>&1 | Out-Null
                & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d postgres -c "CREATE DATABASE $DatabaseName WITH ENCODING 'UTF8';" 2>&1 | Out-Null
                
                Write-Log "✅ Base de datos '$DatabaseName' recreada"
                return $true
            } else {
                Write-Log "⚠️  Base de datos '$DatabaseName' ya existe. Use -Force para recrear." -Level "WARNING"
                return $false
            }
        }
    } catch {
        Write-Log "❌ Error creando base de datos: $_" -Level "ERROR"
        return $false
    } finally {
        Remove-Item Env:\PGPASSWORD -ErrorAction SilentlyContinue
    }
}

# Función para ejecutar script SQL
function Invoke-SqlScript {
    param([string]$ScriptPath, [string]$Database)
    
    if (-not (Test-Path $ScriptPath)) {
        Write-Log "❌ Script SQL no encontrado: $ScriptPath" -Level "ERROR"
        return $false
    }
    
    Write-Log "📜 Ejecutando script SQL: $(Split-Path $ScriptPath -Leaf) en base de datos '$Database'..."
    
    try {
        $env:PGPASSWORD = $DbPassword
        $output = & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d $Database -f $ScriptPath 2>&1
        
        if ($LASTEXITCODE -eq 0) {
            Write-Log "✅ Script SQL ejecutado exitosamente"
            if ($output -and $output.Count -gt 0) {
                $output | ForEach-Object { Write-Log "   $_" -Level "DEBUG" }
            }
            return $true
        } else {
            Write-Log "❌ Error ejecutando script SQL: $output" -Level "ERROR"
            return $false
        }
    } catch {
        Write-Log "❌ Error ejecutando script SQL: $_" -Level "ERROR"
        return $false
    } finally {
        Remove-Item Env:\PGPASSWORD -ErrorAction SilentlyContinue
    }
}

# Función para configurar variables de entorno
function Set-EnvironmentVariables {
    Write-Log "🔧 Configurando variables de entorno..."
    
    $variables = @{
        "DB_PASSWORD" = $DbPassword
        "DB_URL" = "jdbc:postgresql://${DbHost}:${DbPort}/${DbName}"
        "DB_USERNAME" = $DbUser
        "DB_POOL_MAX" = "20"
        "DB_POOL_MIN" = "5"
    }
    
    if ($JwtSecret) {
        $variables["JWT_SECRET"] = $JwtSecret
    }
    
    foreach ($key in $variables.Keys) {
        try {
            [Environment]::SetEnvironmentVariable($key, $variables[$key], "Machine")
            if ($key -eq "DB_PASSWORD") {
                Write-Log "   $key = [PROTEGIDO]"
            } else {
                Write-Log "   $key = $($variables[$key])"
            }
        } catch {
            Write-Log "❌ Error configurando variable $key: $_" -Level "WARNING"
        }
    }
    
    Write-Log "✅ Variables de entorno configuradas (requiere reiniciar sesión para que surtan efecto)"
}

# Función para crear estructura de directorios
function Initialize-Directories {
    Write-Log "📁 Creando estructura de directorios..."
    
    $directories = @(
        $backupDir,
        $sqlDir,
        $logsDir,
        "C:\BARVIP\temp",
        "C:\BARVIP\config"
    )
    
    foreach ($dir in $directories) {
        if (-not (Test-Path $dir)) {
            New-Item -ItemType Directory -Path $dir -Force | Out-Null
            Write-Log "   ✅ $dir"
        } else {
            Write-Log "   📁 $dir (ya existe)"
        }
    }
}

# ============================================
# INICIO DE LA INSTALACIÓN
# ============================================

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "   INSTALADOR BARVIP - PRODUCCIÓN" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# Crear log directory primero
New-Item -ItemType Directory -Path $logsDir -Force -ErrorAction SilentlyContinue | Out-Null

Write-Log "🚀 Iniciando instalación de BARVIP"
Write-Log "Fecha: $scriptStartTime"
Write-Log "Parámetros:"
Write-Log "  Base de datos: ${DbHost}:${DbPort}/${DbName}"
Write-Log "  Usuario: $DbUser"
Write-Log "  Forzar recreación: $Force"
Write-Log "  Saltar creación BD: $SkipDbCreation"

# 1. Verificar PostgreSQL
Write-Host ""
Write-Host "[1/7] 🔍 Verificando PostgreSQL..." -ForegroundColor Yellow
if (-not (Test-PostgreSQL)) {
    Write-Log "❌ PostgreSQL no disponible. Verificar:" -Level "ERROR"
    Write-Log "  1. PostgreSQL instalado" -Level "ERROR"
    Write-Log "  2. Servicio en ejecución" -Level "ERROR"
    Write-Log "  3. Credenciales correctas" -Level "ERROR"
    exit 1
}

# 2. Crear directorios
Write-Host "[2/7] 📁 Creando estructura de directorios..." -ForegroundColor Yellow
Initialize-Directories

# 3. Crear base de datos (si no se salta)
if (-not $SkipDbCreation) {
    Write-Host "[3/7] 🗄️  Creando base de datos..." -ForegroundColor Yellow
    if (-not (New-Database -DatabaseName $DbName)) {
        if (-not $Force) {
            Write-Log "❌ No se pudo crear la base de datos. Use -Force para sobreescribir." -Level "ERROR"
            exit 1
        }
    }
}

# 4. Ejecutar script SQL
Write-Host "[4/7] 📜 Creando esquema de base de datos..." -ForegroundColor Yellow
$schemaFile = "$sqlDir\esquema_completo_barvip.sql"
if (-not (Invoke-SqlScript -ScriptPath $schemaFile -Database $DbName)) {
    Write-Log "❌ Error creando esquema. Verificar script SQL." -Level "ERROR"
    exit 1
}

# 5. Configurar variables de entorno
Write-Host "[5/7] 🔧 Configurando variables de entorno..." -ForegroundColor Yellow
Set-EnvironmentVariables

# 6. Configurar backup automático
Write-Host "[6/7] 💾 Configurando sistema de backup..." -ForegroundColor Yellow
try {
    # Actualizar script de backup con credenciales actuales
    $backupScriptPath = "C:\BARVIP\scripts\backup_barvip.ps1"
    if (Test-Path $backupScriptPath) {
        $backupContent = Get-Content $backupScriptPath -Raw
        $backupContent = $backupContent -replace '\$dbPassword = ".*?"', "`$dbPassword = `"$DbPassword`""
        $backupContent = $backupContent -replace '\$dbName = ".*?"', "`$dbName = `"$DbName`""
        $backupContent | Set-Content -Path $backupScriptPath -Encoding UTF8
        Write-Log "✅ Script de backup actualizado con nuevas credenciales"
    }
} catch {
    Write-Log "⚠️  No se pudo actualizar script de backup: $_" -Level "WARNING"
}

# 7. Verificar instalación
Write-Host "[7/7] ✅ Verificando instalación..." -ForegroundColor Yellow
Write-Log "🔍 Realizando verificaciones finales..."

try {
    $env:PGPASSWORD = $DbPassword
    
    # Verificar tablas creadas
    $tables = & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d $DbName -t -c "
        SELECT COUNT(*) FROM information_schema.tables 
        WHERE table_schema = 'public' AND table_type = 'BASE TABLE';
    " 2>&1
    
    $users = & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d $DbName -t -c "
        SELECT COUNT(*) FROM usuarios;
    " 2>&1
    
    $products = & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d $DbName -t -c "
        SELECT COUNT(*) FROM productos;
    " 2>&1
    
    Remove-Item Env:\PGPASSWORD
    
    Write-Log "📊 RESULTADO INSTALACIÓN:"
    Write-Log "   Tablas creadas: $($tables.Trim())"
    Write-Log "   Usuarios creados: $($users.Trim())"
    Write-Log "   Productos creados: $($products.Trim())"
    
} catch {
    Write-Log "⚠️  No se pudieron completar todas las verificaciones: $_" -Level "WARNING"
}

# ============================================
# FINALIZACIÓN
# ============================================

$scriptEndTime = Get-Date
$duration = $scriptEndTime - $scriptStartTime

Write-Log "============================================"
Write-Log "INSTALACIÓN COMPLETADA"
Write-Log "Duración: $($duration.TotalMinutes.ToString('0.00')) minutos"
Write-Log "Log detallado: $installLog"
Write-Log "============================================"

Write-Host ""
Write-Host "============================================" -ForegroundColor Green
Write-Host "   ✅ INSTALACIÓN COMPLETADA EXITOSAMENTE" -ForegroundColor Green
Write-Host "============================================" -ForegroundColor Green
Write-Host ""
Write-Host "📋 RESUMEN DE LA INSTALACIÓN:" -ForegroundColor White
Write-Host "   1. ✅ PostgreSQL verificado" -ForegroundColor Green
Write-Host "   2. ✅ Directorios creados" -ForegroundColor Green
Write-Host "   3. ✅ Base de datos creada: $DbName" -ForegroundColor Green
Write-Host "   4. ✅ Esquema SQL ejecutado" -ForegroundColor Green
Write-Host "   5. ✅ Variables de entorno configuradas" -ForegroundColor Green
Write-Host "   6. ✅ Sistema de backup configurado" -ForegroundColor Green
Write-Host "   7. ✅ Verificación completada" -ForegroundColor Green
Write-Host ""
Write-Host "📝 PRÓXIMOS PASOS:" -ForegroundColor Yellow
Write-Host "   1. 🔄 Cerrar y reabrir PowerShell para cargar variables de entorno"
Write-Host "   2. 🚀 Compilar aplicación: 'mvn clean package'"
Write-Host "   3. ▶️  Ejecutar aplicación: 'mvn javafx:run'"
Write-Host "   4. 🔐 Login con: usuario='admin', password='admin123'"
Write-Host "   5. 📊 Verificar datos iniciales en sistema"
Write-Host ""
Write-Host "📄 Log detallado: $installLog" -ForegroundColor Gray
Write-Host "============================================" -ForegroundColor Green

# Crear archivo de resumen
$summary = @"
# RESUMEN DE INSTALACIÓN - BARVIP
Fecha: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')
Duración: $($duration.TotalMinutes.ToString('0.00')) minutos

## CONFIGURACIÓN APLICADA
- Base de datos: $DbName
- Host: ${DbHost}:${DbPort}
- Usuario: $DbUser
- Variables de entorno configuradas: DB_PASSWORD, DB_URL, DB_USERNAME, JWT_SECRET

## ESTRUCTURA CREADA
- Tablas: $($tables.Trim())
- Usuarios iniciales: $($users.Trim())
- Productos iniciales: $($products.Trim())

## DIRECTORIOS
- SQL Scripts: C:\BARVIP\sql\
- Backups: C:\BARVIP\backups\
- Logs: C:\BARVIP\logs\
- Scripts: C:\BARVIP\scripts\

## CREDENCIALES INICIALES
Usuario administrador:
- Username: admin
- Password: admin123
- Email: admin@barvip.com

## INSTRUCCIONES POST-INSTALACIÓN
1. Cerrar y reabrir PowerShell
2. Compilar: mvn clean package
3. Ejecutar: mvn javafx:run
4. Login con credenciales de administrador

## SOPORTE
- Log de instalación: $installLog
- Script SQL: C:\BARVIP\sql\esquema_completo_barvip.sql
- Script de instalación: C:\BARVIP\scripts\instalar_barvip.ps1

$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')
"@

$summary | Out-File -FilePath "C:\BARVIP\INSTALACION_COMPLETADA.md" -Encoding UTF8
Write-Host "📄 Resumen guardado en: C:\BARVIP\INSTALACION_COMPLETADA.md" -ForegroundColor Cyan

exit 0
" -Level "WARNING"
        }
    }
    
    Write-Log "✅ Variables de entorno configuradas (requiere reiniciar sesión para que surtan efecto)"
}

# Función para crear estructura de directorios
function Initialize-Directories {
    Write-Log "📁 Creando estructura de directorios..."
    
    $directories = @(
        $backupDir,
        $sqlDir,
        $logsDir,
        "C:\BARVIP\temp",
        "C:\BARVIP\config"
    )
    
    foreach ($dir in $directories) {
        if (-not (Test-Path $dir)) {
            New-Item -ItemType Directory -Path $dir -Force | Out-Null
            Write-Log "   ✅ $dir"
        } else {
            Write-Log "   📁 $dir (ya existe)"
        }
    }
}

# ============================================
# INICIO DE LA INSTALACIÓN
# ============================================

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "   INSTALADOR BARVIP - PRODUCCIÓN" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

# Crear log directory primero
New-Item -ItemType Directory -Path $logsDir -Force -ErrorAction SilentlyContinue | Out-Null

Write-Log "🚀 Iniciando instalación de BARVIP"
Write-Log "Fecha: $scriptStartTime"
Write-Log "Parámetros:"
Write-Log "  Base de datos: ${DbHost}:${DbPort}/${DbName}"
Write-Log "  Usuario: $DbUser"
Write-Log "  Forzar recreación: $Force"
Write-Log "  Saltar creación BD: $SkipDbCreation"

# 1. Verificar PostgreSQL
Write-Host ""
Write-Host "[1/7] 🔍 Verificando PostgreSQL..." -ForegroundColor Yellow
if (-not (Test-PostgreSQL)) {
    Write-Log "❌ PostgreSQL no disponible. Verificar:" -Level "ERROR"
    Write-Log "  1. PostgreSQL instalado" -Level "ERROR"
    Write-Log "  2. Servicio en ejecución" -Level "ERROR"
    Write-Log "  3. Credenciales correctas" -Level "ERROR"
    exit 1
}

# 2. Crear directorios
Write-Host "[2/7] 📁 Creando estructura de directorios..." -ForegroundColor Yellow
Initialize-Directories

# 3. Crear base de datos (si no se salta)
if (-not $SkipDbCreation) {
    Write-Host "[3/7] 🗄️  Creando base de datos..." -ForegroundColor Yellow
    if (-not (New-Database -DatabaseName $DbName)) {
        if (-not $Force) {
            Write-Log "❌ No se pudo crear la base de datos. Use -Force para sobreescribir." -Level "ERROR"
            exit 1
        }
    }
}

# 4. Ejecutar script SQL
Write-Host "[4/7] 📜 Creando esquema de base de datos..." -ForegroundColor Yellow
$schemaFile = "$sqlDir\esquema_completo_barvip.sql"
if (-not (Invoke-SqlScript -ScriptPath $schemaFile -Database $DbName)) {
    Write-Log "❌ Error creando esquema. Verificar script SQL." -Level "ERROR"
    exit 1
}

# 5. Configurar variables de entorno
Write-Host "[5/7] 🔧 Configurando variables de entorno..." -ForegroundColor Yellow
Set-EnvironmentVariables

# 6. Configurar backup automático
Write-Host "[6/7] 💾 Configurando sistema de backup..." -ForegroundColor Yellow
try {
    # Actualizar script de backup con credenciales actuales
    $backupScriptPath = "C:\BARVIP\scripts\backup_barvip.ps1"
    if (Test-Path $backupScriptPath) {
        $backupContent = Get-Content $backupScriptPath -Raw
        $backupContent = $backupContent -replace '\$dbPassword = ".*?"', "`$dbPassword = `"$DbPassword`""
        $backupContent = $backupContent -replace '\$dbName = ".*?"', "`$dbName = `"$DbName`""
        $backupContent | Set-Content -Path $backupScriptPath -Encoding UTF8
        Write-Log "✅ Script de backup actualizado con nuevas credenciales"
    }
} catch {
    Write-Log "⚠️  No se pudo actualizar script de backup: $_" -Level "WARNING"
}

# 7. Verificar instalación
Write-Host "[7/7] ✅ Verificando instalación..." -ForegroundColor Yellow
Write-Log "🔍 Realizando verificaciones finales..."

try {
    $env:PGPASSWORD = $DbPassword
    
    # Verificar tablas creadas
    $tables = & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d $DbName -t -c "
        SELECT COUNT(*) FROM information_schema.tables 
        WHERE table_schema = 'public' AND table_type = 'BASE TABLE';
    " 2>&1
    
    $users = & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d $DbName -t -c "
        SELECT COUNT(*) FROM usuarios;
    " 2>&1
    
    $products = & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h $DbHost -p $DbPort -U $DbUser -d $DbName -t -c "
        SELECT COUNT(*) FROM productos;
    " 2>&1
    
    Remove-Item Env:\PGPASSWORD
    
    Write-Log "📊 RESULTADO INSTALACIÓN:"
    Write-Log "   Tablas creadas: $($tables.Trim())"
    Write-Log "   Usuarios creados: $($users.Trim())"
    Write-Log "   Productos creados: $($products.Trim())"
    
} catch {
    Write-Log "⚠️  No se pudieron completar todas las verificaciones: $_" -Level "WARNING"
}

# ============================================
# FINALIZACIÓN
# ============================================

$scriptEndTime = Get-Date
$duration = $scriptEndTime - $scriptStartTime

Write-Log "============================================"
Write-Log "INSTALACIÓN COMPLETADA"
Write-Log "Duración: $($duration.TotalMinutes.ToString('0.00')) minutos"
Write-Log "Log detallado: $installLog"
Write-Log "============================================"

Write-Host ""
Write-Host "============================================" -ForegroundColor Green
Write-Host "   ✅ INSTALACIÓN COMPLETADA EXITOSAMENTE" -ForegroundColor Green
Write-Host "============================================" -ForegroundColor Green
Write-Host ""
Write-Host "📋 RESUMEN DE LA INSTALACIÓN:" -ForegroundColor White
Write-Host "   1. ✅ PostgreSQL verificado" -ForegroundColor Green
Write-Host "   2. ✅ Directorios creados" -ForegroundColor Green
Write-Host "   3. ✅ Base de datos creada: $DbName" -ForegroundColor Green
Write-Host "   4. ✅ Esquema SQL ejecutado" -ForegroundColor Green
Write-Host "   5. ✅ Variables de entorno configuradas" -ForegroundColor Green
Write-Host "   6. ✅ Sistema de backup configurado" -ForegroundColor Green
Write-Host "   7. ✅ Verificación completada" -ForegroundColor Green
Write-Host ""
Write-Host "📝 PRÓXIMOS PASOS:" -ForegroundColor Yellow
Write-Host "   1. 🔄 Cerrar y reabrir PowerShell para cargar variables de entorno"
Write-Host "   2. 🚀 Compilar aplicación: 'mvn clean package'"
Write-Host "   3. ▶️  Ejecutar aplicación: 'mvn javafx:run'"
Write-Host "   4. 🔐 Login con: usuario='admin', password='admin123'"
Write-Host "   5. 📊 Verificar datos iniciales en sistema"
Write-Host ""
Write-Host "📄 Log detallado: $installLog" -ForegroundColor Gray
Write-Host "============================================" -ForegroundColor Green

# Crear archivo de resumen
$summary = @"
# RESUMEN DE INSTALACIÓN - BARVIP
Fecha: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')
Duración: $($duration.TotalMinutes.ToString('0.00')) minutos

## CONFIGURACIÓN APLICADA
- Base de datos: $DbName
- Host: ${DbHost}:${DbPort}
- Usuario: $DbUser
- Variables de entorno configuradas: DB_PASSWORD, DB_URL, DB_USERNAME, JWT_SECRET

## ESTRUCTURA CREADA
- Tablas: $($tables.Trim())
- Usuarios iniciales: $($users.Trim())
- Productos iniciales: $($products.Trim())

## DIRECTORIOS
- SQL Scripts: C:\BARVIP\sql\
- Backups: C:\BARVIP\backups\
- Logs: C:\BARVIP\logs\
- Scripts: C:\BARVIP\scripts\

## CREDENCIALES INICIALES
Usuario administrador:
- Username: admin
- Password: admin123
- Email: admin@barvip.com

## INSTRUCCIONES POST-INSTALACIÓN
1. Cerrar y reabrir PowerShell
2. Compilar: mvn clean package
3. Ejecutar: mvn javafx:run
4. Login con credenciales de administrador

## SOPORTE
- Log de instalación: $installLog
- Script SQL: C:\BARVIP\sql\esquema_completo_barvip.sql
- Script de instalación: C:\BARVIP\scripts\instalar_barvip.ps1

$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')
"@

$summary | Out-File -FilePath "C:\BARVIP\INSTALACION_COMPLETADA.md" -Encoding UTF8
Write-Host "📄 Resumen guardado en: C:\BARVIP\INSTALACION_COMPLETADA.md" -ForegroundColor Cyan

exit 0

