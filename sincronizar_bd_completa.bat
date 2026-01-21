@echo off
echo ============================================================
echo   SINCRONIZAR BASE DE DATOS COMPLETA
echo ============================================================
echo.
echo Este script agregara TODAS las columnas faltantes
echo en todas las tablas del sistema.
echo.
pause

psql -U postgres -d barvip -f sincronizar_bd_completa.sql

echo.
echo ============================================================
if %ERRORLEVEL% EQU 0 (
    echo EXITO: Base de datos sincronizada completamente
) else (
    echo ERROR: Hubo un problema en la sincronizacion
)
echo ============================================================
echo.
pause
