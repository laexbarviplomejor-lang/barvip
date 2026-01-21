@echo off
echo ============================================================
echo   IMPLEMENTAR MODULO VENTAS NUEVO - DESDE CERO
echo ============================================================
echo.
echo Este script implementara un modulo de Ventas completamente
echo nuevo, funcional y sincronizado con la base de datos.
echo.
pause

echo.
echo PASO 1: Copiando FXML nuevo...
copy /Y "C:\BARVIP\src\main\resources\fxml\ventas_NUEVO.fxml" "C:\BARVIP\src\main\resources\fxml\ventas.fxml"

echo.
echo PASO 2: Eliminando archivos compilados antiguos...
del /F /Q "C:\BARVIP\target\classes\fxml\ventas.fxml" 2>nul
del /F /Q "C:\BARVIP\target\classes\com\barvip\controller\venta\VentasController*.class" 2>nul

echo.
echo PASO 3: Recompilando con clean...
call mvn clean compile -DskipTests

echo.
echo ============================================================
if %ERRORLEVEL% EQU 0 (
    echo EXITO: Modulo de Ventas nuevo implementado
    echo.
    echo Ahora ejecuta: mvn javafx:run
    echo.
    echo CARACTERISTICAS:
    echo - Busqueda por codigo de barras
    echo - Busqueda por nombre de producto
    echo - Carrito de compras funcional
    echo - Seleccion de mesas y membresias
    echo - Creacion de ordenes completas
    echo - Calculos automaticos de totales
) else (
    echo ERROR: No se pudo compilar
)
echo ============================================================
echo.
pause
