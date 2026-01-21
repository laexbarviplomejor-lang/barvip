# ============================================
# SCRIPT DE BACKUP - BARVIP PRODUCCIÓN
# ============================================
# Ejecutar diariamente a las 2:00 AM
# Retención: 30 días
# ============================================

# Configuración
$backupDir = "C:\BARVIP\backups"
$dbName = "barvip"
$dbUser = "postgres"
$dbPassword = "Malt327"
$retentionDays = 30

# Crear directorio de backups si no existe
if (-not (Test-Path $backupDir)) {
    New-Item -ItemType Directory -Path $backupDir -Force
    Write-Host "✅ Directorio de backups creado: $backupDir"
}

# Configurar fecha para nombre de archivo
$timestamp = Get-Date -Format "yyyy-MM-dd_HHmm"
$backupFile = "$backupDir\barvip_backup_$timestamp.sql"
$logFile = "$backupDir\barvip_backup_$timestamp.log"

Write-Host "============================================"
Write-Host "INICIANDO BACKUP BARVIP - $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
Write-Host "============================================"

# Configurar variable de entorno para password (evitar exposición en línea de comandos)
$env:PGPASSWORD = $dbPassword

try {
    # 1. Backup completo de la base de datos
    Write-Host "📦 Realizando backup de base de datos..."
    & "C:\Program Files\PostgreSQL\*\bin\pg_dump.exe" -h localhost -p 5432 -U $dbUser -d $dbName `
        -F c -b -v -f $backupFile 2>&1 | Tee-Object -FilePath $logFile
    
    if ($LASTEXITCODE -eq 0) {
        $backupSize = (Get-Item $backupFile).Length / 1MB
        Write-Host "✅ BACKUP EXITOSO: $backupFile ($([math]::Round($backupSize,2)) MB)"
        
        # 2. Comprimir backup para ahorrar espacio
        Write-Host "🗜️  Comprimiendo backup..."
        $compressedFile = "$backupFile.gz"
        & "C:\Program Files\7-Zip\7z.exe" a -tgzip $compressedFile $backupFile | Out-Null
        
        if (Test-Path $compressedFile) {
            Remove-Item $backupFile -Force
            $compressedSize = (Get-Item $compressedFile).Length / 1MB
            Write-Host "✅ Backup comprimido: $compressedFile ($([math]::Round($compressedSize,2)) MB)"
            $backupFile = $compressedFile
        }
        
        # 3. Verificar integridad del backup
        Write-Host "🔍 Verificando integridad del backup..."
        & "C:\Program Files\PostgreSQL\*\bin\pg_restore.exe" -l $backupFile 2>&1 | Out-Null
        
        if ($LASTEXITCODE -eq 0) {
            Write-Host "✅ Backup verificado (estructura válida)"
        } else {
            Write-Host "⚠️  Advertencia: Backup generado pero verificación falló"
        }
    } else {
        throw "Error en pg_dump (código: $LASTEXITCODE)"
    }
    
} catch {
    Write-Host "❌ ERROR EN BACKUP: $_" -ForegroundColor Red
    $error | Out-File "$backupDir\error_$timestamp.log"
    exit 1
    
} finally {
    # Limpiar variable de entorno
    Remove-Item Env:\PGPASSWORD -ErrorAction SilentlyContinue
}

# 4. Limpieza de backups antiguos
Write-Host "🗑️  Eliminando backups antiguos (> $retentionDays días)..."
$cutoffDate = (Get-Date).AddDays(-$retentionDays)
Get-ChildItem -Path $backupDir -Filter "barvip_backup_*" -File | 
    Where-Object { $_.LastWriteTime -lt $cutoffDate } | 
    ForEach-Object {
        Write-Host "   Eliminando: $($_.Name) ($($_.LastWriteTime.ToString('yyyy-MM-dd')))"
        Remove-Item $_.FullName -Force
    }

# 5. Reporte final
$totalBackups = (Get-ChildItem -Path $backupDir -Filter "barvip_backup_*" -File).Count
$totalSizeMB = [math]::Round(((Get-ChildItem -Path $backupDir -Filter "barvip_backup_*" -File | 
    Measure-Object Length -Sum).Sum / 1MB), 2)

Write-Host "============================================"
Write-Host "BACKUP COMPLETADO - $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
Write-Host "Total backups almacenados: $totalBackups"
Write-Host "Espacio total utilizado: $totalSizeMB MB"
Write-Host "Próxima limpieza: $(Get-Date).AddDays(1).ToString('yyyy-MM-dd 02:00')"
Write-Host "============================================"

# 6. Registrar en log de aplicación
$appLog = "C:\BARVIP\logs\backup_audit.log"
"$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss') - Backup exitoso. Archivo: $backupFile, Tamaño: ${totalSizeMB}MB" | 
    Out-File -FilePath $appLog -Append

exit 0
