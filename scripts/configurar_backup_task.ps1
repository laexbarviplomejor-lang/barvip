# ============================================
# CONFIGURACIÓN TAREA PROGRAMADA - BACKUP BARVIP
# ============================================

# Parámetros
$taskName = "BARVIP_Backup_Diario"
$scriptPath = "C:\BARVIP\scripts\backup_barvip.ps1"
$triggerTime = "02:00"  # 2:00 AM
$user = "SYSTEM"  # Ejecutar como sistema (recomendado para servicios)

# Crear trigger diario
$trigger = New-ScheduledTaskTrigger -Daily -At $triggerTime

# Configurar acción (ejecutar PowerShell como administrador)
$action = New-ScheduledTaskAction `
    -Execute "powershell.exe" `
    -Argument "-ExecutionPolicy Bypass -File `"$scriptPath`"" `
    -WorkingDirectory "C:\BARVIP\scripts"

# Configurar configuración
$settings = New-ScheduledTaskSettingsSet `
    -AllowStartIfOnBatteries `
    -DontStopIfGoingOnBatteries `
    -StartWhenAvailable `
    -RunOnlyIfNetworkAvailable `
    -WakeToRun `
    -RestartCount 3 `
    -RestartInterval (New-TimeSpan -Minutes 5)

# Registrar tarea
try {
    Register-ScheduledTask `
        -TaskName $taskName `
        -Trigger $trigger `
        -Action $action `
        -Settings $settings `
        -User $user `
        -RunLevel Highest `
        -Force
    
    Write-Host "✅ Tarea programada creada exitosamente: $taskName"
    Write-Host "   Hora: $triggerTime diariamente"
    Write-Host "   Script: $scriptPath"
    
    # Verificar tarea
    $task = Get-ScheduledTask -TaskName $taskName
    Write-Host "   Estado: $($task.State)"
    Write-Host "   Próxima ejecución: $($task.NextRunTime)"
    
} catch {
    Write-Host "❌ Error creando tarea programada: $_" -ForegroundColor Red
    Write-Host "💡 Para crear manualmente:"
    Write-Host "   1. Abrir 'Programador de tareas'"
    Write-Host "   2. Crear tarea básica"
    Write-Host "   3. Nombre: BARVIP_Backup_Diario"
    Write-Host "   4. Trigger: Diario, 2:00 AM"
    Write-Host "   5. Acción: Iniciar programa"
    Write-Host "        Programa: powershell.exe"
    Write-Host "        Argumentos: -ExecutionPolicy Bypass -File `"C:\BARVIP\scripts\backup_barvip.ps1`""
}
