@echo off
cls
echo.
echo ===============================================
echo   APLICAR CORRECCIONES A BASE DE DATOS
echo ===============================================
echo.
echo Aplicando correcciones...
echo.

psql -U postgres -d barvip -f "sql\ventas_correcciones.sql"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo OK - Correcciones aplicadas exitosamente
    echo.
) else (
    echo.
    echo ERROR - No se pudieron aplicar correcciones
    echo.
    pause
    exit /b 1
)

echo.
echo ===============================================
echo   VERIFICANDO TERMINALES
echo ===============================================
echo.

psql -U postgres -d barvip -c "SELECT codigo, nombre, permite_alcohol, limite_alcohol_por_cliente FROM terminal_config ORDER BY codigo;"

echo.
echo ===============================================
echo   SISTEMA LISTO
echo ===============================================
echo.
echo Ahora ejecuta: COMPILAR_Y_PROBAR.bat
echo.

pause
