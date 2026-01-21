@echo off
echo ============================================================
echo   AGREGAR COLUMNAS FALTANTES A MEMBRESIAS
echo ============================================================
echo.

psql -U postgres -d barvip -f agregar_columnas_membresias.sql

echo.
echo ============================================================
if %ERRORLEVEL% EQU 0 (
    echo EXITO: Columnas agregadas correctamente
) else (
    echo ERROR: No se pudieron agregar las columnas
)
echo ============================================================
echo.
pause
