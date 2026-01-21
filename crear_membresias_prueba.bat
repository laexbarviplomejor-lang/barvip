@echo off
echo ============================================================
echo   CREAR MEMBRESIAS DE PRUEBA - BARVIP
echo ============================================================
echo.

psql -U postgres -d barvip -f crear_membresias_prueba.sql

echo.
echo ============================================================
if %ERRORLEVEL% EQU 0 (
    echo EXITO: Membresias creadas correctamente
    echo.
    echo Ahora puedes usar el modulo de Ventas con estas membresias
) else (
    echo ERROR: No se pudieron crear las membresias
)
echo ============================================================
echo.
pause
