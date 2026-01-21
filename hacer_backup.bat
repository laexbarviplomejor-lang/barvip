@echo off
chcp 65001 > nul
cls

echo ╔═══════════════════════════════════════════════════════╗
echo ║        💾 BACKUP MANUAL - BASE DE DATOS BARVIP       ║
echo ╚═══════════════════════════════════════════════════════╝
echo.

REM Crear carpeta de backups si no existe
if not exist "C:\BARVIP\backups" (
    mkdir "C:\BARVIP\backups"
    echo ✅ Carpeta de backups creada
)

REM Generar nombre con fecha y hora
set FECHA=%date:~6,4%-%date:~3,2%-%date:~0,2%
set HORA=%time:~0,2%%time:~3,2%
set HORA=%HORA: =0%

set BACKUP_FILE=C:\BARVIP\backups\barvip_backup_%FECHA%_%HORA%.backup

echo 📅 Fecha: %FECHA%
echo 🕐 Hora: %HORA:~0,2%:%HORA:~2,2%
echo 📁 Archivo: barvip_backup_%FECHA%_%HORA%.backup
echo.
echo 🔄 Iniciando backup...
echo.

REM Ejecutar backup
"C:\Program Files\PostgreSQL\15\bin\pg_dump.exe" -U postgres -d barvip -F c -b -v -f "%BACKUP_FILE%"

if %errorlevel% equ 0 (
    echo.
    echo ═══════════════════════════════════════════════════════
    echo ✅ BACKUP COMPLETADO EXITOSAMENTE
    echo ═══════════════════════════════════════════════════════
    echo.
    echo 📁 Ubicación: %BACKUP_FILE%
    echo.
    
    REM Mostrar tamaño del archivo
    for %%A in ("%BACKUP_FILE%") do (
        set SIZE=%%~zA
        set /A SIZE_MB=!SIZE! / 1048576
        echo 📊 Tamaño: !SIZE_MB! MB
    )
    
    echo.
    echo 💡 Backups disponibles:
    dir /B "C:\BARVIP\backups\*.backup"
    
) else (
    echo.
    echo ═══════════════════════════════════════════════════════
    echo ❌ ERROR EN EL BACKUP
    echo ═══════════════════════════════════════════════════════
    echo.
    echo Verifica:
    echo • PostgreSQL está corriendo
    echo • Usuario 'postgres' tiene permisos
    echo • Contraseña es correcta
)

echo.
pause
