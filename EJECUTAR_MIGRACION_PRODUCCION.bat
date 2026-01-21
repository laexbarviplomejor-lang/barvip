@echo off
chcp 65001 > nul
color 0A
cls
echo.
echo =============================================================
echo.
echo    MIGRACION SISTEMA VENTAS BARVIP - PRODUCCION
echo.
echo =============================================================
echo.
echo IMPORTANTE: Este script va a modificar tu base de datos
echo.
echo    Se van a crear:
echo    - 7 tablas nuevas
echo    - 3 terminales configuradas
echo    - Sistema de limites de alcohol
echo    - Sistema movil para tablets
echo    - Inventario centralizado
echo.
echo =============================================================
echo.
pause

echo.
echo [PASO 1/4] Verificando conexion a PostgreSQL...
echo.

psql -U postgres -d barvip -c "SELECT version();" > nul 2>&1

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: No se puede conectar a PostgreSQL
    echo.
    echo Verifica:
    echo   1. PostgreSQL esta corriendo
    echo   2. Base de datos 'barvip' existe
    echo   3. Usuario 'postgres' tiene acceso
    echo.
    pause
    exit /b 1
)

echo OK Conexion exitosa a PostgreSQL
echo.

echo [PASO 2/4] Ejecutando migracion principal...
echo.

psql -U postgres -d barvip -f "sql\ventas_nueva_arquitectura.sql" > logs\migracion_output.log 2>&1

if %ERRORLEVEL% EQU 0 (
    echo OK Migracion principal completada
) else (
    echo ERROR en migracion principal
    echo Ver detalles en: logs\migracion_output.log
    type logs\migracion_output.log
    pause
    exit /b 1
)

echo.
echo [PASO 3/4] Configurando sistema movil...
echo.

psql -U postgres -d barvip -f "sql\ventas_sistema_movil.sql" >> logs\migracion_output.log 2>&1

if %ERRORLEVEL% EQU 0 (
    echo OK Sistema movil configurado
) else (
    echo ERROR en sistema movil
    echo Ver detalles en: logs\migracion_output.log
    type logs\migracion_output.log
    pause
    exit /b 1
)

echo.
echo [PASO 4/4] Verificando instalacion...
echo.

echo =============================================================
echo   TERMINALES CONFIGURADOS:
echo =============================================================
psql -U postgres -d barvip -c "SELECT codigo, nombre, ubicacion, permite_alcohol, limite_alcohol_por_cliente FROM terminal_config ORDER BY codigo;" -x

echo.
echo =============================================================
echo   DESTINOS DE PREPARACION:
echo =============================================================
psql -U postgres -d barvip -c "SELECT codigo, nombre, impresora_nombre FROM destinos_preparacion ORDER BY orden_impresion;" -x

echo.
echo =============================================================
echo   IMPRESORAS CONFIGURADAS:
echo =============================================================
psql -U postgres -d barvip -c "SELECT nombre, tipo, destino_preparacion_codigo, activa FROM impresoras_config;" -x

echo.
echo =============================================================
echo   MIGRACION COMPLETADA EXITOSAMENTE
echo =============================================================
echo.
echo   Proximo paso: Compilar el proyecto
echo   Comando: mvn clean compile
echo.
echo   Log completo en: logs\migracion_output.log
echo.

pause