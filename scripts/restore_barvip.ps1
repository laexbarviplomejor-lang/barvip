# ============================================
# SCRIPT DE RECUPERACIÓN - BARVIP PRODUCCIÓN
# ============================================
# USO SOLO EN CASO DE EMERGENCIA
# ============================================

param(
    [string]$backupFile,
    [switch]$listBackups,
    [switch]$dryRun
)

# Configuración
$backupDir = "C:\BARVIP\backups"
$dbName = "barvip"
$dbUser = "postgres"
$dbPassword = "Malt327"

if ($listBackups) {
    Write-Host "📋 BACKUPS DISPONIBLES:"
    Write-Host "=" * 50
    Get-ChildItem -Path $backupDir -Filter "barvip_backup_*" -File | 
        Sort-Object LastWriteTime -Descending | 
        ForEach-Object {
            $sizeMB = [math]::Round($_.Length / 1MB, 2)
            $ageDays = [math]::Round(((Get-Date) - $_.LastWriteTime).TotalDays, 1)
            Write-Host "  $($_.Name)"
            Write-Host "    Tamaño: ${sizeMB}MB | Edad: ${ageDays} días | Creado: $($_.LastWriteTime.ToString('yyyy-MM-dd HH:mm'))"
            Write-Host ""
        }
    exit 0
}

if (-not $backupFile) {
    # Mostrar los 3 backups más recientes
    Write-Host "❌ Debe especificar un archivo de backup. Backups disponibles:" -ForegroundColor Red
    Get-ChildItem -Path $backupDir -Filter "barvip_backup_*" -File | 
        Sort-Object LastWriteTime -Descending | 
        Select-Object -First 3 Name, LastWriteTime, @{Name="SizeMB";Expression={[math]::Round($_.Length/1MB,2)}} | 
        Format-Table -AutoSize
    
    Write-Host ""
    Write-Host "📝 EJEMPLO DE USO:"
    Write-Host "  .\restore_barvip.ps1 -backupFile 'barvip_backup_2024-01-08_0200.sql.gz'"
    Write-Host "  .\restore_barvip.ps1 -listBackups"
    Write-Host "  .\restore_barvip.ps1 -backupFile 'archivo.backup' -dryRun"
    exit 1
}

$fullBackupPath = if (Test-Path $backupFile) {
    $backupFile
} else {
    Join-Path $backupDir $backupFile
}

if (-not (Test-Path $fullBackupPath)) {
    Write-Host "❌ Archivo de backup no encontrado: $fullBackupPath" -ForegroundColor Red
    exit 1
}

Write-Host "============================================"
Write-Host "RECUPERACIÓN DE BASE DE DATOS BARVIP"
Write-Host "============================================"
Write-Host "Backup: $(Split-Path $fullBackupPath -Leaf)"
Write-Host "Base de datos: $dbName"
Write-Host "Fecha: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
Write-Host "============================================"

if ($dryRun) {
    Write-Host "🔍 MODO SIMULACIÓN (no se realizarán cambios)" -ForegroundColor Yellow
    
    # Verificar backup
    $env:PGPASSWORD = $dbPassword
    Write-Host "Verificando integridad del backup..."
    & "C:\Program Files\PostgreSQL\*\bin\pg_restore.exe" -l $fullBackupPath 2>&1 | 
        Select-Object -First 20
    
    Remove-Item Env:\PGPASSWORD
    Write-Host "✅ Simulación completada. Backup verificado."
    exit 0
}

Write-Host "⚠️  ADVERTENCIA: Esta operación SOBREESCRIBIRÁ la base de datos actual." -ForegroundColor Red
Write-Host "   Se perderán todos los datos posteriores al backup." -ForegroundColor Red
Write-Host ""
$confirmation = Read-Host "¿Está seguro? Escriba 'SI' para continuar"

if ($confirmation -ne "SI") {
    Write-Host "❌ Recuperación cancelada." -ForegroundColor Yellow
    exit 0
}

# Configurar variable de entorno
$env:PGPASSWORD = $dbPassword

try {
    # 1. Verificar conexión actual
    Write-Host "🔍 Verificando conexión a PostgreSQL..."
    & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h localhost -p 5432 -U $dbUser -d postgres -c "SELECT 1" 2>&1 | Out-Null
    
    if ($LASTEXITCODE -ne 0) {
        throw "No se puede conectar a PostgreSQL"
    }
    
    # 2. Listar contenido del backup
    Write-Host "📋 Contenido del backup:"
    & "C:\Program Files\PostgreSQL\*\bin\pg_restore.exe" -l $fullBackupPath 2>&1 | 
        Select-Object -First 10
    
    # 3. Detener conexiones activas a la base de datos
    Write-Host "🛑 Deteniendo conexiones activas..."
    & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h localhost -p 5432 -U $dbUser -d postgres -c "
        SELECT pg_terminate_backend(pid) 
        FROM pg_stat_activity 
        WHERE datname = '$dbName' AND pid <> pg_backend_pid();
    " 2>&1 | Out-Null
    
    # 4. Eliminar y recrear la base de datos
    Write-Host "🗑️  Eliminando base de datos existente..."
    & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h localhost -p 5432 -U $dbUser -d postgres -c "
        DROP DATABASE IF EXISTS $dbName;
        CREATE DATABASE $dbName;
    " 2>&1 | Out-Null
    
    # 5. Restaurar backup
    Write-Host "🔄 Restaurando backup..."
    & "C:\Program Files\PostgreSQL\*\bin\pg_restore.exe" -h localhost -p 5432 -U $dbUser -d $dbName `
        -v -j 4 "$fullBackupPath" 2>&1 | Tee-Object -FilePath "$backupDir\restore_$(Get-Date -Format 'yyyy-MM-dd_HHmm').log"
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ RECUPERACIÓN EXITOSA!" -ForegroundColor Green
        Write-Host "   Base de datos '$dbName' restaurada desde: $(Split-Path $fullBackupPath -Leaf)"
        
        # 6. Verificar restauración
        Write-Host "🔍 Verificando restauración..."
        & "C:\Program Files\PostgreSQL\*\bin\psql.exe" -h localhost -p 5432 -U $dbUser -d $dbName -c "
            SELECT 'Tablas: ' || COUNT(*) FROM information_schema.tables WHERE table_schema = 'public';
            SELECT 'Usuarios: ' || COUNT(*) FROM usuarios;
            SELECT 'Productos: ' || COUNT(*) FROM productos;
        " 2>&1
        
        # Registrar en log de auditoría
        "$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') - RESTAURACIÓN: $fullBackupPath" | 
            Out-File -FilePath "$backupDir\restore_audit.log" -Append
        
    } else {
        throw "Error en pg_restore (código: $LASTEXITCODE)"
    }
    
} catch {
    Write-Host "❌ ERROR EN RECUPERACIÓN: $_" -ForegroundColor Red
    $error | Out-File "$backupDir\restore_error_$(Get-Date -Format 'yyyy-MM-dd_HHmm').log"
    exit 1
    
} finally {
    Remove-Item Env:\PGPASSWORD -ErrorAction SilentlyContinue
}

Write-Host "============================================"
Write-Host "RECUPERACIÓN COMPLETADA - $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
Write-Host "============================================"
