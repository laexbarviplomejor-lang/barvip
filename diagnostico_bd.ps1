# Script de Diagnóstico de Base de Datos PostgreSQL para BARVIP
# ============================================================

Write-Host "`n=== DIAGNÓSTICO DE BASE DE DATOS POSTGRESQL ===" -ForegroundColor Cyan
Write-Host "Fecha: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')`n" -ForegroundColor Gray

# Verificar si PostgreSQL está instalado
Write-Host "1. Verificando instalación de PostgreSQL..." -ForegroundColor Yellow
$pgPath = "C:\Program Files\PostgreSQL"
$psqlPath = Get-ChildItem -Path $pgPath -Filter "psql.exe" -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1

if ($psqlPath) {
    Write-Host "   ✓ PostgreSQL encontrado en: $($psqlPath.DirectoryName)" -ForegroundColor Green
    $env:PATH += ";$($psqlPath.DirectoryName)"
} else {
    Write-Host "   ✗ PostgreSQL no encontrado en ubicación estándar" -ForegroundColor Red
    Write-Host "   Buscando en otras ubicaciones..." -ForegroundColor Yellow
    
    # Buscar en otras ubicaciones comunes
    $possiblePaths = @(
        "C:\Program Files\PostgreSQL",
        "C:\Program Files (x86)\PostgreSQL",
        "$env:LOCALAPPDATA\Programs\PostgreSQL"
    )
    
    foreach ($path in $possiblePaths) {
        if (Test-Path $path) {
            $psqlPath = Get-ChildItem -Path $path -Filter "psql.exe" -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1
            if ($psqlPath) {
                Write-Host "   ✓ PostgreSQL encontrado en: $($psqlPath.DirectoryName)" -ForegroundColor Green
                $env:PATH += ";$($psqlPath.DirectoryName)"
                break
            }
        }
    }
}

# Verificar servicio PostgreSQL
Write-Host "`n2. Verificando servicio PostgreSQL..." -ForegroundColor Yellow
$pgService = Get-Service -Name "postgresql*" -ErrorAction SilentlyContinue | Select-Object -First 1

if ($pgService) {
    Write-Host "   Servicio: $($pgService.Name)" -ForegroundColor Cyan
    Write-Host "   Estado: $($pgService.Status)" -ForegroundColor $(if ($pgService.Status -eq 'Running') { 'Green' } else { 'Red' })
    
    if ($pgService.Status -ne 'Running') {
        Write-Host "   ⚠ Intentando iniciar el servicio..." -ForegroundColor Yellow
        try {
            Start-Service -Name $pgService.Name
            Write-Host "   ✓ Servicio iniciado exitosamente" -ForegroundColor Green
        } catch {
            Write-Host "   ✗ Error al iniciar servicio: $_" -ForegroundColor Red
        }
    }
} else {
    Write-Host "   ✗ Servicio PostgreSQL no encontrado" -ForegroundColor Red
}

# Verificar puerto 5432
Write-Host "`n3. Verificando puerto 5432..." -ForegroundColor Yellow
$port5432 = Get-NetTCPConnection -LocalPort 5432 -ErrorAction SilentlyContinue

if ($port5432) {
    Write-Host "   ✓ Puerto 5432 está en uso (PostgreSQL escuchando)" -ForegroundColor Green
} else {
    Write-Host "   ✗ Puerto 5432 no está en uso" -ForegroundColor Red
}

# Verificar conexión a la base de datos
Write-Host "`n4. Verificando conexión a base de datos..." -ForegroundColor Yellow
Write-Host "   Intentando conectar a: localhost:5432/barvip" -ForegroundColor Cyan

# Solicitar contraseña
Write-Host "`n   Por favor ingresa la contraseña de PostgreSQL:" -ForegroundColor Yellow
$password = Read-Host "   Password para usuario 'postgres'" -AsSecureString
$passwordPlain = [Runtime.InteropServices.Marshal]::PtrToStringAuto(
    [Runtime.InteropServices.Marshal]::SecureStringToBSTR($password)
)

# Verificar conexión
$env:PGPASSWORD = $passwordPlain
$testConnection = & psql -h localhost -U postgres -d postgres -c "SELECT version();" 2>&1

if ($LASTEXITCODE -eq 0) {
    Write-Host "   ✓ Conexión exitosa a PostgreSQL" -ForegroundColor Green
    Write-Host "   $testConnection" -ForegroundColor Gray
    
    # Verificar si existe la base de datos barvip
    Write-Host "`n5. Verificando base de datos 'barvip'..." -ForegroundColor Yellow
    $dbExists = & psql -h localhost -U postgres -d postgres -t -c "SELECT 1 FROM pg_database WHERE datname='barvip';" 2>&1
    
    if ($dbExists -match "1") {
        Write-Host "   ✓ Base de datos 'barvip' existe" -ForegroundColor Green
        
        # Contar tablas
        $tableCount = & psql -h localhost -U postgres -d barvip -t -c "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='public';" 2>&1
        Write-Host "   Tablas en la base de datos: $tableCount" -ForegroundColor Cyan
        
        # Listar tablas
        Write-Host "`n   Tablas existentes:" -ForegroundColor Cyan
        & psql -h localhost -U postgres -d barvip -c "\dt" 2>&1
        
    } else {
        Write-Host "   ✗ Base de datos 'barvip' no existe" -ForegroundColor Red
        Write-Host "   ¿Deseas crear la base de datos ahora? (S/N): " -NoNewline -ForegroundColor Yellow
        $create = Read-Host
        
        if ($create -eq "S" -or $create -eq "s") {
            Write-Host "   Creando base de datos 'barvip'..." -ForegroundColor Yellow
            & psql -h localhost -U postgres -d postgres -c "CREATE DATABASE barvip;" 2>&1
            
            if ($LASTEXITCODE -eq 0) {
                Write-Host "   ✓ Base de datos 'barvip' creada exitosamente" -ForegroundColor Green
            } else {
                Write-Host "   ✗ Error al crear la base de datos" -ForegroundColor Red
            }
        }
    }
    
} else {
    Write-Host "   ✗ Error al conectar: $testConnection" -ForegroundColor Red
    Write-Host "`n   POSIBLES SOLUCIONES:" -ForegroundColor Yellow
    Write-Host "   1. Verifica que la contraseña sea correcta" -ForegroundColor White
    Write-Host "   2. Verifica que el servicio PostgreSQL esté corriendo" -ForegroundColor White
    Write-Host "   3. Verifica el archivo pg_hba.conf (método de autenticación)" -ForegroundColor White
}

# Actualizar application.properties con la contraseña correcta
Write-Host "`n6. ¿Deseas actualizar application.properties con esta contraseña? (S/N): " -NoNewline -ForegroundColor Yellow
$update = Read-Host

if ($update -eq "S" -or $update -eq "s") {
    $propsFile = "C:\BARVIP\src\main\resources\application.properties"
    if (Test-Path $propsFile) {
        $content = Get-Content $propsFile -Raw
        $content = $content -replace "db.password=.*", "db.password=$passwordPlain"
        Set-Content -Path $propsFile -Value $content -Encoding UTF8
        
        Write-Host "   ✓ application.properties actualizado" -ForegroundColor Green
        Write-Host "   Nueva contraseña configurada: $passwordPlain" -ForegroundColor Cyan
    }
}

# Limpiar variable de entorno
Remove-Item Env:\PGPASSWORD -ErrorAction SilentlyContinue

Write-Host "`n=== DIAGNÓSTICO COMPLETO ===" -ForegroundColor Cyan
Write-Host "`nSiguientes pasos:" -ForegroundColor Yellow
Write-Host "1. Si la conexión fue exitosa, compila el proyecto: mvn clean compile" -ForegroundColor White
Write-Host "2. Ejecuta la aplicación: mvn javafx:run" -ForegroundColor White
Write-Host "3. Revisa los logs en: C:\BARVIP\logs\barvip.log" -ForegroundColor White

Write-Host "`nPresiona Enter para salir..." -ForegroundColor Gray
Read-Host
