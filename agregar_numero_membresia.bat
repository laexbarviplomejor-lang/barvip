@echo off
echo ============================================================
echo   AGREGAR COLUMNA NUMERO_MEMBRESIA
echo ============================================================
echo.

psql -U postgres -d barvip -f agregar_numero_membresia.sql

echo.
echo ============================================================
if %ERRORLEVEL% EQU 0 (
    echo EXITO: Columna agregada correctamente
) else (
    echo ERROR: No se pudo agregar la columna
)
echo ============================================================
echo.
pause
