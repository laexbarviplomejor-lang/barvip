@echo off
chcp 65001 > nul
cls

echo ╔═══════════════════════════════════════════════════════╗
echo ║          🔄 RESTAURAR BACKUP - BARVIP                 ║
echo ╚═══════════════════════════════════════════════════════╝
echo.
echo ⚠️  ADVERTENCIA: Esto sobrescribirá la base de datos actual
echo.
echo Backups disponibles:
echo ═══════════════════════════════════════════════════════
dir /B "C:\BARVIP\backups\*.backup" 2>nul
echo ═══════════════════════════════════════════════════════
echo.

if not exist "C:\BARVIP\backups\*.backup" (
    echo ❌ No se encontraron backups
    echo 💡 Ejecuta primero: hacer_backup.bat
    pause
    exit /b 1
)

echo.
set /p "BACKUP_FILE=📁 Ingresa el nombre del archivo a restaurar: "

if not exist "C:\BARVIP\backups\%BACKUP_FILE%" (
    echo ❌ Archivo no encontrado: %BACKUP_FILE%
    pause
    exit /b 1
)

echo.
echo ⚠️  ÚLTIMA ADVERTENCIA ⚠️
echo Se restaurará: %BACKUP_FILE%
echo Se perderán los datos actuales
echo.
set /p "CONFIRMAR=¿Estás seguro? (SI/NO): "

if not "%CONFIRMAR%"=="SI" (
    echo ❌ Operación cancelada
    pause
    exit /b 0
)

echo.
echo 🔄 Restaurando backup...
echo.

REM Paso 1: Cerrar conexiones activas
echo [1/4] Cerrando conexiones activas...
psql -U postgres -c "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname = 'barvip' AND pid <> pg_backend_pid();" 2>nul

REM Paso 2: Eliminar base de datos existente
echo [2/4] Eliminando base de datos actual...
psql -U postgres -c "DROP DATABASE IF EXISTS barvip;"

REM Paso 3: Crear nueva base de datos
echo [3/4] Creando nueva base de datos...
psql -U postgres -c "CREATE DATABASE barvip;"

REM Paso 4: Restaurar backup
echo [4/4] Restaurando datos...
"C:\Program Files\PostgreSQL\15\bin\pg_restore.exe" -U postgres -d barvip -v "C:\BARVIP\backups\%BACKUP_FILE%"

if %errorlevel% equ 0 (
    echo.
    echo ═══════════════════════════════════════════════════════
    echo ✅ RESTAURACIÓN COMPLETADA EXITOSAMENTE
    echo ═══════════════════════════════════════════════════════
    echo.
    echo 📊 Verificando datos restaurados...
    psql -U postgres -d barvip -c "\dt"
    echo.
    echo 💡 Base de datos restaurada desde: %BACKUP_FILE%
    echo.
) else (
    echo.
    echo ═══════════════════════════════════════════════════════
    echo ❌ ERROR EN LA RESTAURACIÓN
    echo ═══════════════════════════════════════════════════════
    echo.
    echo Contacta al administrador del sistema
)

pause
